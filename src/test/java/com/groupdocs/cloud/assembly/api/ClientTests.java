/**
 * --------------------------------------------------------------------------------------------------------------------
 * <copyright company="Aspose Pty Ltd" file="ClientTests.java">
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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

import com.groupdocs.cloud.assembly.client.ApiException;
import com.groupdocs.cloud.assembly.client.Configuration;
import com.groupdocs.cloud.assembly.model.*;
import com.groupdocs.cloud.assembly.model.requests.*;

import com.squareup.okhttp.mockwebserver.Dispatcher;
import com.squareup.okhttp.mockwebserver.MockResponse;
import com.squareup.okhttp.mockwebserver.MockWebServer;
import com.squareup.okhttp.mockwebserver.RecordedRequest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests of the requests the SDK sends and of the way it handles the responses.
 * They run against a local server, no network and no credentials are needed.
 */
public class ClientTests {

    private MockWebServer server;
    private final LinkedBlockingQueue<MockResponse> responses = new LinkedBlockingQueue<MockResponse>();
    private final List<RecordedRequest> requests = new ArrayList<RecordedRequest>();
    private final List<File> tempFiles = new ArrayList<File>();

    @Before
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.setDispatcher(new Dispatcher() {
            @Override
            public MockResponse dispatch(RecordedRequest request) throws InterruptedException {
                if (request.getPath().equals("/v1.0/connect/token") || request.getPath().equals("/connect/token")) {
                    requests.add(request);
                    return new MockResponse().setHeader("Content-Type", "application/json")
                        .setBody("{\"access_token\":\"test-token\",\"expires_in\":3600,\"token_type\":\"Bearer\"}");
                }
                requests.add(request);
                MockResponse response = responses.poll();
                return response != null ? response : new MockResponse().setResponseCode(500).setBody("no response is queued");
            }
        });
        server.start();
    }

    @After
    public void tearDown() throws IOException {
        server.shutdown();
        for (File file : tempFiles) {
            file.delete();
            file.getParentFile().delete();
        }
    }

    private Configuration configuration() {
        Configuration configuration = new Configuration("my-app-sid", "my app&key=+");
        configuration.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
        return configuration;
    }

    private void respondJson(String body) {
        responses.add(new MockResponse().setHeader("Content-Type", "application/json").setBody(body));
    }

    private RecordedRequest lastRequest() {
        return requests.get(requests.size() - 1);
    }

    private File localFile(String name, String content) throws IOException {
        File dir = Files.createTempDirectory("assembly-sdk-client-").toFile();
        File file = new File(dir, name);
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        tempFiles.add(file);
        return file;
    }

    // A double quote is not allowed in a Windows file name, so the content is stored under a safe name
    // and the returned file only reports the awkward one. The SDK reads just getName() for the multipart header.
    private File localFileReportedAs(final String reportedName, String content) throws IOException {
        final File stored = localFile("template.docx", content);
        return new File(stored.getPath()) {
            private static final long serialVersionUID = 1L;

            @Override
            public String getName() {
                return reportedName;
            }
        };
    }

    @Test
    public void TestTokenRequest() throws ApiException, IOException {
        respondJson("{\"formats\":[]}");

        new InfoApi(configuration()).getSupportedFileFormats(new GetSupportedFileFormatsRequest());

        RecordedRequest token = requests.get(0);
        assertEquals("POST", token.getMethod());
        assertTrue(token.getPath(), token.getPath().endsWith("/connect/token"));
        // the secret contains characters that would change the form if they were not encoded
        java.util.Map<String, String> form = new java.util.HashMap<String, String>();
        for (String pair : token.getBody().readUtf8().split("&")) {
            String[] parts = pair.split("=", 2);
            form.put(parts[0], java.net.URLDecoder.decode(parts[1], "UTF-8"));
        }
        assertEquals(3, form.size());
        assertEquals("client_credentials", form.get("grant_type"));
        assertEquals("my-app-sid", form.get("client_id"));
        assertEquals("my app&key=+", form.get("client_secret"));

        RecordedRequest request = requests.get(1);
        assertEquals("Bearer test-token", request.getHeader("Authorization"));
    }

    @Test
    public void TestTokenIsRequestedOnce() throws ApiException {
        respondJson("{\"formats\":[]}");
        respondJson("{\"formats\":[]}");
        InfoApi api = new InfoApi(configuration());

        api.getSupportedFileFormats(new GetSupportedFileFormatsRequest());
        api.getSupportedFileFormats(new GetSupportedFileFormatsRequest());

        int tokenRequests = 0;
        for (RecordedRequest request : requests) {
            if (request.getPath().endsWith("/connect/token")) tokenRequests++;
        }
        assertEquals(1, tokenRequests);
        assertEquals(3, requests.size());
    }

    @Test
    public void TestGetSupportedFileFormats() throws ApiException {
        respondJson("{\"formats\":[{\"extension\":\".docx\",\"fileFormat\":\"Microsoft Word\"},{\"extension\":\".odt\",\"fileFormat\":\"OpenDocument Text\"}]}");

        FormatsResult result = new InfoApi(configuration()).getSupportedFileFormats(new GetSupportedFileFormatsRequest());

        assertEquals("GET", lastRequest().getMethod());
        assertEquals("/v1.0/assembly/formats", lastRequest().getPath());
        assertEquals(2, result.getFormats().size());
        assertEquals(".docx", result.getFormats().get(0).getExtension());
        assertEquals("OpenDocument Text", result.getFormats().get(1).getFileFormat());
    }

    @Test
    public void TestAssembleDocumentRequest() throws ApiException, IOException {
        responses.add(new MockResponse().setHeader("Content-Type", "application/octet-stream").setBody("%PDF-1.7 content"));
        AssembleOptions options = new AssembleOptions()
            .templateFileInfo(new TemplateFileInfo().filePath("templates/my template.docx").password("pwd"))
            .saveFormat("pdf")
            .reportData("{\"a\":1}")
            .culture("en-GB");

        File result = new AssembleApi(configuration()).assembleDocument(new AssembleDocumentRequest(options));
        tempFiles.add(result);

        RecordedRequest request = lastRequest();
        assertEquals("POST", request.getMethod());
        assertEquals("/v1.0/assembly/assemble", request.getPath());
        assertTrue(request.getHeader("Content-Type"), request.getHeader("Content-Type").startsWith("application/json"));
        String body = request.getBody().readUtf8();
        assertTrue(body, body.contains("\"filePath\":\"templates/my template.docx\""));
        assertTrue(body, body.contains("\"saveFormat\":\"pdf\""));
        assertTrue(body, body.contains("\"culture\":\"en-GB\""));
        assertTrue(body, body.contains("\"reportData\":\"{\\\"a\\\":1}\""));
        assertEquals("%PDF-1.7 content", new String(Files.readAllBytes(result.toPath()), StandardCharsets.UTF_8));
    }

    @Test
    public void TestAssembleDocumentDirectRequest() throws ApiException, IOException {
        responses.add(new MockResponse().setHeader("Content-Type", "application/octet-stream").setBody("result"));
        File template = localFile("my template.docx", "template content");

        File result = new AssembleApi(configuration()).assembleDocumentDirect(
            new AssembleDocumentDirectRequest("pdf", template, "{\"a\":1}", "en-GB"));
        tempFiles.add(result);

        RecordedRequest request = lastRequest();
        assertEquals("PUT", request.getMethod());
        assertEquals("/v1.0/assembly/assemble?saveFormat=pdf&culture=en-GB", request.getPath());
        assertTrue(request.getHeader("Content-Type"), request.getHeader("Content-Type").startsWith("multipart/form-data"));
        String body = request.getBody().readUtf8();
        // the extension of the template file name tells the service the format of the template
        assertTrue(body, body.contains("name=\"template\"; filename=\"my template.docx\""));
        assertTrue(body, body.contains("template content"));
        assertTrue(body, body.contains("name=\"reportData\""));
        assertTrue(body, body.contains("{\"a\":1}"));
        assertFalse(body, body.contains("culture"));
    }

    @Test
    public void TestAssembleDocumentDirectWithoutCulture() throws ApiException, IOException {
        responses.add(new MockResponse().setBody("result"));

        File result = new AssembleApi(configuration()).assembleDocumentDirect(
            new AssembleDocumentDirectRequest("docx", localFile("t.docx", "x"), "<data/>", null));
        tempFiles.add(result);

        assertEquals("/v1.0/assembly/assemble?saveFormat=docx", lastRequest().getPath());
    }

    @Test
    public void TestTemplateFileNameIsEscaped() throws ApiException, IOException {
        responses.add(new MockResponse().setBody("result"));
        File template = localFileReportedAs("\u0141ukasz \"q\".docx", "x");

        File result = new AssembleApi(configuration()).assembleDocumentDirect(
            new AssembleDocumentDirectRequest("pdf", template, "{}", null));
        tempFiles.add(result);

        String body = lastRequest().getBody().readUtf8();
        assertTrue(body, body.contains("filename=\"%C5%81ukasz \\\"q\\\".docx\""));
    }

    @Test
    public void TestPathIsEscapedPerSegment() throws ApiException {
        respondJson("{\"value\":[]}");

        new FolderApi(configuration()).getFilesList(new GetFilesListRequest("folder/sub folder #1/\u0141ukasz & 100%", "my storage"));

        assertEquals("/v1.0/assembly/storage/folder/folder/sub%20folder%20%231/%C5%81ukasz%20%26%20100%25?storageName=my%20storage",
            lastRequest().getPath());
    }

    @Test
    public void TestQueryParametersAreEscaped() throws ApiException {
        respondJson("{}");

        new FileApi(configuration()).copyFile(new CopyFileRequest("a/src file.odt", "b/copy + plus.odt", null, null, null));

        RecordedRequest request = lastRequest();
        assertEquals("PUT", request.getMethod());
        assertEquals("/v1.0/assembly/storage/file/copy/a/src%20file.odt?destPath=b%2Fcopy%20%2B%20plus.odt", request.getPath());
    }

    @Test
    public void TestUploadFileSendsTheFile() throws ApiException, IOException {
        respondJson("{\"uploaded\":[\"f.txt\"],\"errors\":[]}");

        FilesUploadResult result = new FileApi(configuration()).uploadFile(new UploadFileRequest("dir/f.txt", localFile("f.txt", "file content"), null));

        RecordedRequest request = lastRequest();
        assertEquals("PUT", request.getMethod());
        assertEquals("/v1.0/assembly/storage/file/dir/f.txt", request.getPath());
        String body = request.getBody().readUtf8();
        assertTrue(body, body.contains("filename=\"f.txt\""));
        assertTrue(body, body.contains("file content"));
        assertEquals("f.txt", result.getUploaded().get(0));
    }

    @Test
    public void TestApiErrorHasMessageAndStatus() throws ApiException {
        responses.add(new MockResponse().setResponseCode(400).setHeader("Content-Type", "application/json")
            .setBody("{\"requestId\":\"r1\",\"error\":{\"code\":\"BadRequest\",\"message\":\"Format 'zzz' is not supported.\",\"description\":\"d\"}}"));

        try {
            new AssembleApi(configuration()).assembleDocumentDirect(new AssembleDocumentDirectRequest("zzz", tempFile(), "{}", null));
            fail("Expected ApiException was not thrown.");
        } catch (ApiException ex) {
            assertEquals(400, ex.getCode());
            assertEquals("Format 'zzz' is not supported.", ex.getMessage());
        } catch (IOException ex) {
            fail(ex.toString());
        }
    }

    private File tempFile() throws IOException {
        return localFile("t.docx", "x");
    }

    @Test
    public void TestNotJsonErrorIsReported() throws IOException {
        responses.add(new MockResponse().setResponseCode(502).setBody("<html>Bad Gateway</html>"));

        try {
            new AssembleApi(configuration()).assembleDocumentDirect(new AssembleDocumentDirectRequest("pdf", tempFile(), "{}", null));
            fail("Expected ApiException was not thrown.");
        } catch (ApiException ex) {
            assertEquals(502, ex.getCode());
        }
    }

    @Test
    public void TestAuthErrorIsReported() {
        // the token request is answered by the dispatcher: replace it to answer with the error
        server.setDispatcher(new Dispatcher() {
            @Override
            public MockResponse dispatch(RecordedRequest request) {
                return new MockResponse().setResponseCode(400).setHeader("Content-Type", "application/json").setBody("{\"error\":\"invalid_client\"}");
            }
        });

        try {
            new InfoApi(configuration()).getSupportedFileFormats(new GetSupportedFileFormatsRequest());
            fail("Expected ApiException was not thrown.");
        } catch (ApiException ex) {
            assertEquals("invalid_client", ex.getMessage());
            assertEquals(400, ex.getCode());
        }
    }

    @Test
    public void TestMissingRequiredParameters() {
        AssembleApi api = new AssembleApi(configuration());
        try {
            api.assembleDocument(new AssembleDocumentRequest(null));
            fail("Expected ApiException was not thrown.");
        } catch (ApiException ex) {
            assertTrue(ex.getMessage(), ex.getMessage().startsWith("Missing the required parameter"));
        }
        assertEquals("nothing is sent", 0, requests.size());
    }
}
