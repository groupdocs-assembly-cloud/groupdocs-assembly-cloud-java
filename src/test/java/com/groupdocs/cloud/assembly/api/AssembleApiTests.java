/**
 * --------------------------------------------------------------------------------------------------------------------
 * <copyright company="Aspose Pty Ltd" file="AssembleApiTests.java">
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

import com.groupdocs.cloud.assembly.client.ApiException;
import com.groupdocs.cloud.assembly.model.*;
import com.groupdocs.cloud.assembly.model.requests.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.Test;

public class AssembleApiTests extends BaseApiTest {

    private static final String MONEY_TEMPLATE = "<<[client]>> total: <<[total]:\"C\">>";
    private static final String MONEY_DATA = "{\"client\":\"J\u00fcrgen \u0141ukasz\",\"total\":1234.5}";
    private static final String[][] CULTURES = {
        { "en-US", "J\u00fcrgen \u0141ukasz total: $1,234.50" },
        { "en-GB", "J\u00fcrgen \u0141ukasz total: \u00a31,234.50" },
    };

    private AssembleOptions tableOptions(String saveFormat) throws IOException {
        return new AssembleOptions()
            .templateFileInfo(new TemplateFileInfo().filePath(TestFiles.TableTemplate.getPath()))
            .saveFormat(saveFormat)
            .reportData(getTestFileText(TestFiles.TableData));
    }

    @Test
    public void TestAssembleDocument() throws ApiException, IOException {
        File file = assembleApi.assembleDocument(new AssembleDocumentRequest(tableOptions("pdf")));

        assertTrue(file.length() > 0);
        assertTrue(readAndRemove(file).startsWith("%PDF"));
    }

    @Test
    public void TestAssembleDocumentToStorage() throws ApiException, IOException {
        AssembleOptions options = tableOptions("pdf").outputPath(newTempFolder() + "/report.pdf");
        File file = assembleApi.assembleDocument(new AssembleDocumentRequest(options));

        // the document is saved to the storage, the result describes the saved file
        JsonObject saved = new JsonParser().parse(readAndRemove(file)).getAsJsonObject();
        assertEquals(options.getOutputPath(), saved.get("path").getAsString());
        assertTrue(exists(options.getOutputPath()));
    }

    @Test
    public void TestAssembleDocumentWithCulture() throws ApiException, IOException {
        String path = newTempFolder() + "/money.txt";
        fileApi.uploadFile(new UploadFileRequest(path, makeLocalFile("money.txt", MONEY_TEMPLATE), null));

        for (String[] culture : CULTURES) {
            AssembleOptions options = new AssembleOptions()
                .templateFileInfo(new TemplateFileInfo().filePath(path))
                .saveFormat("txt")
                .reportData(MONEY_DATA)
                .culture(culture[0]);
            String text = readAndRemove(assembleApi.assembleDocument(new AssembleDocumentRequest(options)));

            assertTrue(culture[0] + ": \"" + text + "\" does not contain \"" + culture[1] + "\"", text.contains(culture[1]));
        }
    }

    @Test
    public void TestAssembleDocumentWithoutReportData() throws IOException {
        try {
            assembleApi.assembleDocument(new AssembleDocumentRequest(tableOptions("pdf").reportData("")));
            fail("Expected ApiException was not thrown.");
        } catch (ApiException ex) {
            assertEquals(400, ex.getCode());
            assertTrue(ex.getMessage(), ex.getMessage().contains("ReportData"));
        }
    }

    @Test
    public void TestAssembleDocumentDirect() throws ApiException, IOException {
        File file = assembleApi.assembleDocumentDirect(new AssembleDocumentDirectRequest("pdf", getTestFile(TestFiles.TableTemplate),
            getTestFileText(TestFiles.TableData), null));

        assertTrue(file.length() > 0);
        assertTrue(readAndRemove(file).startsWith("%PDF"));
    }

    @Test
    public void TestAssembleDocumentDirectWithCulture() throws ApiException, IOException {
        File template = makeLocalFile("money.txt", MONEY_TEMPLATE);

        for (String[] culture : CULTURES) {
            String text = readAndRemove(assembleApi.assembleDocumentDirect(new AssembleDocumentDirectRequest("txt", template, MONEY_DATA, culture[0])));

            assertTrue(culture[0] + ": \"" + text + "\" does not contain \"" + culture[1] + "\"", text.contains(culture[1]));
        }
    }

    @Test
    public void TestAssembleDocumentDirectUnsupportedFormat() throws IOException {
        try {
            assembleApi.assembleDocumentDirect(new AssembleDocumentDirectRequest("zzz", makeLocalFile("money.txt", MONEY_TEMPLATE), MONEY_DATA, null));
            fail("Expected ApiException was not thrown.");
        } catch (ApiException ex) {
            assertEquals(400, ex.getCode());
            assertEquals("Format 'zzz' is not supported.", ex.getMessage());
        }
    }

    @Test
    public void TestAssembleDocumentDirectRequiresParameters() throws IOException {
        File template = makeLocalFile("money.txt", MONEY_TEMPLATE);
        AssembleDocumentDirectRequest[] requests = {
            new AssembleDocumentDirectRequest(null, template, MONEY_DATA, null),
            new AssembleDocumentDirectRequest("txt", null, MONEY_DATA, null),
            new AssembleDocumentDirectRequest("txt", template, null, null),
        };

        for (AssembleDocumentDirectRequest request : requests) {
            try {
                assembleApi.assembleDocumentDirect(request);
                fail("Expected ApiException was not thrown.");
            } catch (ApiException ex) {
                assertTrue(ex.getMessage(), ex.getMessage().startsWith("Missing the required parameter"));
            }
        }
    }
}
