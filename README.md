# GroupDocs.Assembly Cloud SDK for Java

This repository contains GroupDocs.Assembly Cloud SDK for Java source code. This SDK has been developed to help you get started with using our document assembly REST API: build reports and documents from Microsoft Office, OpenDocument, email and text templates using XML or JSON data, and save them as PDF, HTML, images and many other formats.

## Requirements

* Java SE Development Kit 8 or later

## Installation

### Maven

Add following repository and dependency to your project's POM

```xml
<repository>
    <id>groupdocs-artifact-repository</id>
    <name>GroupDocs Artifact Repository</name>
    <url>https://repository.groupdocs.cloud/repo</url>
</repository>
```

```xml
<dependency>
    <groupId>com.groupdocs</groupId>
    <artifactId>groupdocs-assembly-cloud</artifactId>
    <version>26.12</version>
    <scope>compile</scope>
</dependency>
```

### Gradle

Add following repository and dependency to your build.gradle:

```javascript
repositories {
    maven {
        url "https://repository.groupdocs.cloud/repo/"
    }
}

...
dependencies {
    ...
    implementation 'com.groupdocs:groupdocs-assembly-cloud:26.12'
}
```

### Create an account
Creating an account is very simple. Go to Dashboard to create a free account.
We’re using Single Sign On across our websites, therefore, if you already have an account with our services, you can use it to also access the [Dashboard](https://dashboard.groupdocs.cloud).

### Create an API client app
Before you can make any requests to GroupDocs Cloud API you need to get a Client Id and a Client Secret. This will be used to invoke GroupDocs Cloud API. You can get it by creating a new [Application](https://dashboard.groupdocs.cloud/applications).

## Assemble document

The template and the data are sent in the request, nothing is read from or written to storage.

```java
import com.groupdocs.cloud.assembly.client.*;
import com.groupdocs.cloud.assembly.model.requests.*;
import com.groupdocs.cloud.assembly.api.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ApiExample {

    public static void main(String[] args) throws Exception {
        //TODO: Get your ClientId and ClientSecret at https://dashboard.groupdocs.cloud (free registration is required).
        String ClientId = "XXXXXXXX-XXXX-XXXX-XXXX-XXXXXXXXXXXX";
        String ClientSecret = "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX";

        Configuration configuration = new Configuration(ClientId, ClientSecret);

        AssembleApi apiInstance = new AssembleApi(configuration);

        // The extension of the template file name tells the template format
        File template = new File("template.docx");

        // Report data, JSON or XML
        String reportData = new String(Files.readAllBytes(new File("data.json").toPath()), StandardCharsets.UTF_8);

        AssembleDocumentDirectRequest request = new AssembleDocumentDirectRequest("pdf", template, reportData, "en-US");

        File result = apiInstance.assembleDocumentDirect(request);

        System.out.println("Document assembled: " + result.length());
    }
}
```

## Assemble document using cloud storage

```java
import com.groupdocs.cloud.assembly.client.*;
import com.groupdocs.cloud.assembly.model.*;
import com.groupdocs.cloud.assembly.model.requests.*;
import com.groupdocs.cloud.assembly.api.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ApiExample {

    public static void main(String[] args) throws Exception {
        //TODO: Get your ClientId and ClientSecret at https://dashboard.groupdocs.cloud (free registration is required).
        String ClientId = "XXXXXXXX-XXXX-XXXX-XXXX-XXXXXXXXXXXX";
        String ClientSecret = "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX";

        Configuration configuration = new Configuration(ClientId, ClientSecret);

        FileApi fileApi = new FileApi(configuration);
        AssembleApi assembleApi = new AssembleApi(configuration);

        // Upload template to cloud storage
        fileApi.uploadFile(new UploadFileRequest("templates/template.docx", new File("template.docx"), null));

        // Report data, JSON or XML
        String reportData = new String(Files.readAllBytes(new File("data.json").toPath()), StandardCharsets.UTF_8);

        // Prepare assemble options
        AssembleOptions options = new AssembleOptions()
            .templateFileInfo(new TemplateFileInfo().filePath("templates/template.docx"))
            .saveFormat("pdf")
            .reportData(reportData)
            .outputPath("reports/report.pdf");

        // With outputPath the document is saved to storage and the result describes the saved file in JSON.
        // Without outputPath the result is the document itself.
        File result = assembleApi.assembleDocument(new AssembleDocumentRequest(options));
        System.out.println("Document assembled: " + result.length());

        // Download the result
        File response = fileApi.downloadFile(new DownloadFileRequest("reports/report.pdf", null, null));
        System.out.println("Downloaded: " + response.length());
    }
}
```

## Running the tests

`./test.sh` (`test.ps1` on Windows) runs the tests with Maven. The tests of the requests and the responses use a local server. The other tests call the API and need an application's Client Id and Client Secret, they are set in [Config.java](src/test/java/com/groupdocs/cloud/assembly/api/Config.java).

## Upgrading from version 25.1 and earlier

Version 26.12 has the same structure as the other GroupDocs Cloud SDKs for Java, which changes the public interface:

| Before | Now |
| --- | --- |
| Package `com.groupdocs.assembly.cloud` | `com.groupdocs.cloud.assembly` (`client`, `api`, `model`, `model.requests`) |
| `new AssemblyApi(appSid, appKey, baseUrl)` | `AssembleApi`, `InfoApi`, `FileApi`, `FolderApi` and `StorageApi`, created with `new Configuration(appSid, appKey)` (`setApiBaseUrl(url)` to change the host) |
| `AssemblyApi.assembleDocument`, `getSupportedFileFormats` | `AssembleApi.assembleDocument`, `InfoApi.getSupportedFileFormats` |
| `AssemblyApi.uploadFile`, `downloadFile`, `copyFile`, `moveFile`, `deleteFile` | the same methods of `FileApi` |
| `AssemblyApi.getFilesList`, `createFolder`, `copyFolder`, `moveFolder`, `deleteFolder` | the same methods of `FolderApi` |
| `FileFormatsResponse`, `FormatCollection` | `FormatsResult` |
| Maven artifact version `25.1` | `com.groupdocs:groupdocs-assembly-cloud:26.12` |

New in 26.12: `AssembleApi.assembleDocumentDirect` assembles a document from a template and data sent in the request, and `AssembleOptions.culture` sets the culture of the formatting of numbers and dates.

## Licensing

All GroupDocs.Assembly Cloud SDKs are licensed under [MIT License](LICENSE).

## Resources

* [**Website**](https://www.groupdocs.cloud)
* [**Product Home**](https://products.groupdocs.cloud/assembly)
* [**Documentation**](https://docs.groupdocs.cloud/assembly)
* [**Free Support Forum**](https://forum.groupdocs.cloud/c/assembly)
* [**Blog**](https://blog.groupdocs.cloud/categories/groupdocs.assembly-cloud-product-family/)

## Contact Us
Your feedback is very important to us. Please feel free to contact us using our [Support Forums](https://forum.groupdocs.cloud/c/assembly).
