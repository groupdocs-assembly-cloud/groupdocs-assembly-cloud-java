/**
 * --------------------------------------------------------------------------------------------------------------------
 * <copyright company="Aspose Pty Ltd" file="TestFiles.java">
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

import java.util.ArrayList;
import java.util.List;

public class TestFiles {
    public static final String FOLDER = "assembly-sdk-tests/";

    /** ODT template with a table */
    public static final TestFile TableTemplate = new TestFile("TableFeatures.odt", FOLDER);

    /** JSON data for the template with a table */
    public static final TestFile TableData = new TestFile("TableData.json", FOLDER);

    /** File that should not exist in the storage */
    public static final TestFile NotExist = new TestFile("not-exist.odt", FOLDER);

    /** Files to upload to the storage before the tests */
    public static List<TestFile> GetList() {
        List<TestFile> list = new ArrayList<TestFile>();
        list.add(TableTemplate);
        list.add(TableData);
        return list;
    }
}
