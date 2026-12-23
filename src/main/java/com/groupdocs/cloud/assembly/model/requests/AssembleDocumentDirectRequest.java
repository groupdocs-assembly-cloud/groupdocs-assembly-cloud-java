/**
 * --------------------------------------------------------------------------------------------------------------------
 * <copyright company="Aspose Pty Ltd" file="AssembleDocumentDirectRequest.java">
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

package com.groupdocs.cloud.assembly.model.requests;

import java.util.Objects;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.groupdocs.cloud.assembly.model.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.IOException;
import java.io.File;

/**
 * Request model for assembleDocumentDirect method.
 */
public class AssembleDocumentDirectRequest {
    
    /**
    * Initializes a new instance of the AssembleDocumentDirectRequest class.
    */      
    public AssembleDocumentDirectRequest()
    {
    }

    /**
    * Initializes a new instance of the AssembleDocumentDirectRequest class.    
    * @param saveFormat Save format of the document, e.g. pdf or docx.
    * @param template Template file. Its extension tells the template format, e.g. template.docx.
    * @param reportData Report data, JSON or XML.
    * @param culture Name of the culture which is used to format numbers, dates and currency in the document, e.g. "en-US" or "de-DE". The server culture is used by default.
    */
    public AssembleDocumentDirectRequest(String saveFormat, File template, String reportData, String culture)
    {
        this.saveFormat = saveFormat;
        this.template = template;
        this.reportData = reportData;
        this.culture = culture;
    }

  @SerializedName("saveFormat")
  private String saveFormat = null;

  /**
   * Save format of the document, e.g. pdf or docx.
   * @return Save format of the document, e.g. pdf or docx.
  **/
  @ApiModelProperty(example = "&quot;saveFormat_example&quot;", required = true, value = "Save format of the document, e.g. pdf or docx.")
  public String getSaveFormat() {
    return saveFormat;
  }

  public void setSaveFormat(String saveFormat) {
    this.saveFormat = saveFormat;
  }

  @SerializedName("template")
  private File template = null;

  /**
   * Template file. Its extension tells the template format, e.g. template.docx.
   * @return Template file. Its extension tells the template format, e.g. template.docx.
  **/
  @ApiModelProperty(example = "new File(&quot;/path/to/file.txt&quot;)", required = true, value = "Template file. Its extension tells the template format, e.g. template.docx.")
  public File getTemplate() {
    return template;
  }

  public void setTemplate(File template) {
    this.template = template;
  }

  @SerializedName("reportData")
  private String reportData = null;

  /**
   * Report data, JSON or XML.
   * @return Report data, JSON or XML.
  **/
  @ApiModelProperty(example = "&quot;reportData_example&quot;", required = true, value = "Report data, JSON or XML.")
  public String getReportData() {
    return reportData;
  }

  public void setReportData(String reportData) {
    this.reportData = reportData;
  }

  @SerializedName("culture")
  private String culture = null;

  /**
   * Name of the culture which is used to format numbers, dates and currency in the document, e.g. "en-US" or "de-DE". The server culture is used by default.
   * @return Name of the culture which is used to format numbers, dates and currency in the document, e.g. "en-US" or "de-DE". The server culture is used by default.
  **/
  @ApiModelProperty(example = "&quot;culture_example&quot;", value = "Name of the culture which is used to format numbers, dates and currency in the document, e.g. \"en-US\" or \"de-DE\". The server culture is used by default.")
  public String getCulture() {
    return culture;
  }

  public void setCulture(String culture) {
    this.culture = culture;
  }

  @Override
  public boolean equals(java.lang.Object o) {
    if (this == o) {
      return true;
    }

    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    
    AssembleDocumentDirectRequest request = (AssembleDocumentDirectRequest) o;
    return Objects.equals(this.saveFormat, request.saveFormat) &&
        Objects.equals(this.template, request.template) &&
        Objects.equals(this.reportData, request.reportData) &&
        Objects.equals(this.culture, request.culture);
  }

  @Override
  public int hashCode() {
    return Objects.hash(saveFormat, template, reportData, culture);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class AssembleDocumentDirectRequest {\n");
    
    sb.append("    saveFormat: ").append(toIndentedString(saveFormat)).append("\n");
    sb.append("    template: ").append(toIndentedString(template)).append("\n");
    sb.append("    reportData: ").append(toIndentedString(reportData)).append("\n");
    sb.append("    culture: ").append(toIndentedString(culture)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(java.lang.Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}
