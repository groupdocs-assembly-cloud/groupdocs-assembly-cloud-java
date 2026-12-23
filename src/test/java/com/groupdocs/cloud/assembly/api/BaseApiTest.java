/**
 * --------------------------------------------------------------------------------------------------------------------
 * <copyright company="Aspose Pty Ltd" file="BaseApiTest.java">
 *   Copyright (c) Aspose Pty Ltd
 * </copyright>
 * <summary>
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 * 
 *  The above copyright notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 * 
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 * </summary>
 * --------------------------------------------------------------------------------------------------------------------
 */

package com.groupdocs.cloud.assembly.api;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.groupdocs.cloud.assembly.client.ApiException;
import com.groupdocs.cloud.assembly.client.Configuration;
import com.groupdocs.cloud.assembly.model.*;
import com.groupdocs.cloud.assembly.model.requests.*;

import org.junit.After;
import org.junit.Before;

/**
 * Base class of the tests that call the API
 */
public class BaseApiTest {

    protected AssembleApi assembleApi;
    protected InfoApi infoApi;
    protected StorageApi storageApi;
    protected FileApi fileApi;
    protected FolderApi folderApi;

    private static boolean setUpIsDone = false;

    /** Folders of the storage made by a test, they are removed after the test */
    private final List<String> tempFolders = new ArrayList<String>();

    /** Local files made by a test, they are removed after the test */
    private final List<File> tempFiles = new ArrayList<File>();

    public BaseApiTest() {
        super();

        Configuration configuration = new Configuration(Config.AppSID, Config.AppKey);
        configuration.setApiBaseUrl(Config.ApiBaseUrl);

        assembleApi = new AssembleApi(configuration);
        infoApi = new InfoApi(configuration);
        storageApi = new StorageApi(configuration);
        fileApi = new FileApi(configuration);
        folderApi = new FolderApi(configuration);
    }

    @Before
    public void setUp() throws ApiException, FileNotFoundException {
        if (setUpIsDone) return;

        for (TestFile file : TestFiles.GetList()) {
            ObjectExist response = storageApi.objectExists(new ObjectExistsRequest(file.getPath(), null, null));
            if (!response.getExists()) {
                fileApi.uploadFile(new UploadFileRequest(file.getPath(), getTestFile(file), null));
            }
        }

        setUpIsDone = true;
    }

    @After
    public void cleanup() throws ApiException {
        for (String folder : tempFolders) {
            if (exists(folder)) {
                folderApi.deleteFolder(new DeleteFolderRequest(folder, null, true));
            }
        }
        tempFolders.clear();

        for (File file : tempFiles) {
            file.delete();
            if (file.getParentFile() != null) file.getParentFile().delete();
        }
        tempFiles.clear();
    }

    public File getTestFile(TestFile testFile) throws FileNotFoundException {
        Path filePath = Paths.get("resources", testFile.getFileName());
        File file = filePath.toFile();
        if (!file.exists())
            throw new FileNotFoundException(file.getAbsolutePath());

        return file;
    }

    public String getTestFileText(TestFile testFile) throws IOException {
        return new String(Files.readAllBytes(getTestFile(testFile).toPath()), StandardCharsets.UTF_8);
    }

    /** Returns a unique folder name in the storage, the folder is removed after the test */
    protected String newTempFolder() {
        String folder = TestFiles.FOLDER + "tmp-" + UUID.randomUUID().toString().substring(0, 12);
        tempFolders.add(folder);
        return folder;
    }

    /** Writes the content to a local file with the given name, the file is removed after the test */
    protected File makeLocalFile(String name, String content) throws IOException {
        File dir = Files.createTempDirectory("assembly-sdk-").toFile();
        File file = new File(dir, name);
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        tempFiles.add(file);
        return file;
    }

    /** Returns the text of a file the API returned and removes the file */
    protected String readAndRemove(File file) throws IOException {
        try {
            return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        } finally {
            file.delete();
        }
    }

    protected boolean exists(String path) throws ApiException {
        return storageApi.objectExists(new ObjectExistsRequest(path, null, null)).getExists();
    }
}
