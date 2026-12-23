/**
 * --------------------------------------------------------------------------------------------------------------------
 * <copyright company="Aspose Pty Ltd" file="FileApiTests.java">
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

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import com.groupdocs.cloud.assembly.client.ApiException;
import com.groupdocs.cloud.assembly.model.*;
import com.groupdocs.cloud.assembly.model.requests.*;

import org.junit.Test;

public class FileApiTests extends BaseApiTest {

    @Test
    public void TestDownloadFile() throws ApiException, IOException {
        File file = fileApi.downloadFile(new DownloadFileRequest(TestFiles.TableTemplate.getPath(), null, null));
        try {
            assertArrayEquals(Files.readAllBytes(getTestFile(TestFiles.TableTemplate).toPath()), Files.readAllBytes(file.toPath()));
        } finally {
            file.delete();
        }
    }

    @Test
    public void TestDownloadMissingFile() {
        try {
            fileApi.downloadFile(new DownloadFileRequest(TestFiles.NotExist.getPath(), null, null));
            fail("Expected ApiException was not thrown.");
        } catch (ApiException ex) {
            assertEquals(404, ex.getCode());
        }
    }

    @Test
    public void TestUploadCopyMoveDeleteFile() throws ApiException, IOException {
        String folder = newTempFolder();

        // path with characters that must be escaped in the URL
        String path = folder + "/sub folder/name with spaces #1 & 100% \u0141ukasz.odt";
        FilesUploadResult uploaded = fileApi.uploadFile(new UploadFileRequest(path, getTestFile(TestFiles.TableTemplate), null));
        assertEquals(1, uploaded.getUploaded().size());
        assertEquals(0, uploaded.getErrors().size());
        assertTrue(exists(path));

        // the content survives the upload and the download
        File downloaded = fileApi.downloadFile(new DownloadFileRequest(path, null, null));
        try {
            assertArrayEquals(Files.readAllBytes(getTestFile(TestFiles.TableTemplate).toPath()), Files.readAllBytes(downloaded.toPath()));
        } finally {
            downloaded.delete();
        }

        // the destination is a query parameter: spaces and "+" must survive
        String copyPath = folder + "/copy with spaces + plus.odt";
        fileApi.copyFile(new CopyFileRequest(path, copyPath, null, null, null));
        assertTrue(exists(copyPath));

        String movePath = folder + "/moved.odt";
        fileApi.moveFile(new MoveFileRequest(copyPath, movePath, null, null, null));
        assertFalse(exists(copyPath));
        assertTrue(exists(movePath));

        fileApi.deleteFile(new DeleteFileRequest(movePath, null, null));
        assertFalse(exists(movePath));
        assertTrue(exists(path));
    }

    @Test
    public void TestUploadEmptyFile() throws ApiException, IOException {
        String path = newTempFolder() + "/empty.txt";
        FilesUploadResult uploaded = fileApi.uploadFile(new UploadFileRequest(path, makeLocalFile("empty.txt", ""), null));

        assertEquals(1, uploaded.getUploaded().size());
        assertTrue(exists(path));
    }
}
