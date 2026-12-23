/**
 * --------------------------------------------------------------------------------------------------------------------
 * <copyright company="Aspose Pty Ltd" file="FolderApiTests.java">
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

import com.groupdocs.cloud.assembly.client.ApiException;
import com.groupdocs.cloud.assembly.model.*;
import com.groupdocs.cloud.assembly.model.requests.*;

import org.junit.Test;

public class FolderApiTests extends BaseApiTest {

    @Test
    public void TestGetFilesList() throws ApiException {
        FilesList list = folderApi.getFilesList(new GetFilesListRequest(TestFiles.FOLDER.replaceAll("/$", ""), null));

        StorageFile found = null;
        for (StorageFile file : list.getValue()) {
            if (TestFiles.TableTemplate.getFileName().equals(file.getName())) found = file;
        }
        assertNotNull(TestFiles.TableTemplate.getFileName() + " is not listed", found);
        assertFalse(found.getIsFolder());
        assertTrue(found.getSize() > 0);
        assertNotNull(found.getModifiedDate());
    }

    @Test
    public void TestCreateCopyMoveDeleteFolder() throws ApiException {
        String folder = newTempFolder();

        String source = folder + "/source folder";
        folderApi.createFolder(new CreateFolderRequest(source, null));
        assertTrue(exists(source));

        String copied = folder + "/copied";
        folderApi.copyFolder(new CopyFolderRequest(source, copied, null, null));
        assertTrue(exists(copied));

        String moved = folder + "/moved";
        folderApi.moveFolder(new MoveFolderRequest(copied, moved, null, null));
        assertFalse(exists(copied));
        assertTrue(exists(moved));

        folderApi.deleteFolder(new DeleteFolderRequest(moved, null, true));
        assertFalse(exists(moved));
        assertTrue(exists(source));
    }
}
