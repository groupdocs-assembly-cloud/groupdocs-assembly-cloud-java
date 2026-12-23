/**
 * --------------------------------------------------------------------------------------------------------------------
 * <copyright company="Aspose Pty Ltd" file="StorageApiTests.java">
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

import java.util.ArrayList;
import java.util.List;

import com.groupdocs.cloud.assembly.client.ApiException;
import com.groupdocs.cloud.assembly.model.*;
import com.groupdocs.cloud.assembly.model.requests.*;

import org.junit.Test;

public class StorageApiTests extends BaseApiTest {

    @Test
    public void TestGetDiscUsage() throws ApiException {
        DiscUsage usage = storageApi.getDiscUsage(new GetDiscUsageRequest(null));

        assertTrue(usage.getUsedSize() > 0);
        assertTrue(usage.getTotalSize() > usage.getUsedSize());
    }

    @Test
    public void TestStorageExists() throws ApiException {
        StorageExist result = storageApi.storageExists(new StorageExistsRequest("no-such-storage"));

        assertFalse(result.getExists());
    }

    @Test
    public void TestGetFileVersions() throws ApiException {
        FileVersions versions = storageApi.getFileVersions(new GetFileVersionsRequest(TestFiles.TableTemplate.getPath(), null));

        List<String> latest = new ArrayList<String>();
        for (FileVersion version : versions.getValue()) {
            if (Boolean.TRUE.equals(version.getIsLatest())) latest.add(version.getName());
        }
        assertEquals(1, latest.size());
        assertEquals(TestFiles.TableTemplate.getFileName(), latest.get(0));
    }

    @Test
    public void TestObjectExists() throws ApiException {
        ObjectExist file = storageApi.objectExists(new ObjectExistsRequest(TestFiles.TableTemplate.getPath(), null, null));
        assertTrue(file.getExists());
        assertFalse(file.getIsFolder());

        ObjectExist folder = storageApi.objectExists(new ObjectExistsRequest(TestFiles.FOLDER.replaceAll("/$", ""), null, null));
        assertTrue(folder.getExists());
        assertTrue(folder.getIsFolder());

        ObjectExist missing = storageApi.objectExists(new ObjectExistsRequest(TestFiles.NotExist.getPath(), null, null));
        assertFalse(missing.getExists());
    }
}
