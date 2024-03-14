/*
 * The MIT License
 *
 * Copyright (c) 2004-2009, Sun Microsystems, Inc., Kohsuke Kawaguchi, Erik Ramfelt, Xavier Le Vourch, Tom Huybrechts, Yahoo!, Inc., Victor Garcia
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package com.codescroll.plugins.controllertester.testresult.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.jenkinsci.plugins.workflow.graph.FlowNode;
import org.kohsuke.stapler.export.Exported;
import org.kohsuke.stapler.export.ExportedBean;
import org.xml.sax.SAXException;

import com.codescroll.plugins.controllertester.testresult.processor.XMLEntityResolver;

import edu.umd.cs.findbugs.annotations.CheckForNull;
import edu.umd.cs.findbugs.annotations.NonNull;

/**
 * Result of one test suite.
 *
 * <p>
 * The notion of "test suite" is rather arbitrary in JUnit ant task.
 * It's basically one invocation of junit.
 *
 * <p>
 * This object is really only used as a part of the persisted
 * object tree.
 *
 * @author Kohsuke Kawaguchi
 */
@ExportedBean
public final class SuiteResult implements Serializable {
    private static final Logger LOGGER = Logger.getLogger(SuiteResult.class.getName());
    private final String file;
    private final String name;
    private final String stdout;
    private final String stderr;
    private long startTime;

    /**
     * Optional ID attribute of a test suite. E.g., Eclipse plug-ins tests always have the name 'tests' but a different id.
     **/
    private String id;

    /**
     * Optional {@link FlowNode#getId()} this suite was generated in.
     */
    private String nodeId;

    private final List<String> enclosingBlocks = new ArrayList<>();

    private final List<String> enclosingBlockNames = new ArrayList<>();

    /**
     * All test cases.
     */
    private final List<CaseResult> cases = new ArrayList<>();
    private transient Map<String, CaseResult> casesByName;
    private transient TestResult parent;
    
    /**
     * @since 1.22
     */
    public SuiteResult(String name, String stdout, String stderr, @CheckForNull PipelineTestDetails pipelineTestDetails) {
        this.name = name;
        this.stderr = CaseResult.fixNULs(stderr);
        this.stdout = CaseResult.fixNULs(stdout);
        this.file = null;
    }

    private synchronized Map<String, CaseResult> casesByName() {
        if (casesByName == null) {
            casesByName = new HashMap<>();
            for (CaseResult c : cases) {
                casesByName.put(c.getTransformedFullDisplayName(), c);
            }
        }
        return casesByName;
    }

    /**
     * Parses the JUnit XML file into {@link SuiteResult}s.
     * This method returns a collection, as a single XML may have multiple &lt;testsuite>
     * elements wrapped into the top-level &lt;testsuites>.
     */
    static List<SuiteResult> parse(File xmlReport, PipelineTestDetails pipelineTestDetails)
            throws DocumentException, IOException, InterruptedException {
        List<SuiteResult> r = new ArrayList<>();

        // parse into DOM
        SAXReader saxReader = new SAXReader();

        //source: https://www.owasp.org/index.php/XML_External_Entity_(XXE)_Prevention_Cheat_Sheet => SAXReader
        // setFeatureQuietly(saxReader, "http://apache.org/xml/features/disallow-doctype-decl", true);
        // setFeatureQuietly(saxReader, "http://xml.org/sax/features/external-parameter-entities", false);

        // only that seems to let the initial feature of testng namespace being loaded locally
        setFeatureQuietly(saxReader, "http://xml.org/sax/features/external-general-entities", false);

        saxReader.setEntityResolver(new XMLEntityResolver());

        try (FileInputStream xmlReportStream = new FileInputStream(xmlReport)) {
            Document result = saxReader.read(xmlReportStream);
            Element root = result.getRootElement();
            Element assembly = root.element("assembly");

            parseSuite(xmlReport, r, assembly, pipelineTestDetails);
        }

        return r;
    }

    private static void setFeatureQuietly(SAXReader reader, String feature, boolean value) {
        try {
            reader.setFeature(feature, value);
        }
        catch (SAXException ignored) {
            // ignore and continue in case the feature cannot be changed
        }
    }

	private static void parseSuite(File xmlReport, List<SuiteResult> r, Element root,
			PipelineTestDetails pipelineTestDetails) throws DocumentException, IOException {
        // nested test suites
        List<Element> collections = root.elements("collection");
        String packageName = root.attributeValue("name");
        for (Element collection : collections) {        	
        	r.add(new SuiteResult(xmlReport, packageName, collection, pipelineTestDetails));
        }
    }

    /**
     * @param xmlReport A JUnit XML report file whose top level element is 'testsuite'.
     * @param collection     The parsed result of {@code xmlReport}
     */
    private SuiteResult(File xmlReport, String packageName, Element collection, @CheckForNull PipelineTestDetails pipelineTestDetails)
            throws DocumentException, IOException {
        this.file = xmlReport.getAbsolutePath();
        String name = collection.attributeValue("name");
        this.name = TestObject.safe(name);
        this.id = collection.attributeValue("id");

//        Element ex = collection.element("error");
//        if (ex != null) {
//            // according to junit-noframes.xsl l.229, this happens when the test class failed to load
//            addCase(new CaseResult(this, collection, "<init>", stdioRetention));
//        }

        // offset for start time of cases if none is case timestamp is not specified
        long caseStartOffset = 0;
        List<Element> testCases = collection.elements("test");
        for (Element e : testCases) {
            String classname = collection.attributeValue("name");
            CaseResult caze = new CaseResult(packageName, this, e, classname);
            addCase(caze);
        }

        String stdout = CaseResult.possiblyTrimStdio(cases, collection.elementText("system-out"));
        String stderr = CaseResult.possiblyTrimStdio(cases, collection.elementText("system-err"));
        if (stdout == null && stderr == null) {
            // Surefire never puts stdout/stderr in the XML. Instead, it goes to a separate file (when ${maven.test.redirectTestOutputToFile}).
            Matcher m = SUREFIRE_FILENAME.matcher(xmlReport.getName());
            if (m.matches()) {
                // look for ***-output.txt from TEST-***.xml
                File mavenOutputFile = new File(xmlReport.getParentFile(), m.group(1) + "-output.txt");
                if (mavenOutputFile.exists()) {
                    try {
                        stdout = CaseResult.possiblyTrimStdio(cases, mavenOutputFile);
                    } catch (IOException e) {
                        throw new IOException("Failed to read " + mavenOutputFile, e);
                    }
                }
            }
        }

        this.stdout = CaseResult.fixNULs(stdout);
        this.stderr = CaseResult.fixNULs(stderr);
    }

    public void addCase(CaseResult cr) {
        cases.add(cr);
        casesByName().put(cr.getTransformedFullDisplayName(), cr);
    }

    @Exported(visibility=9)
    public String getName() {
        return name;
    }

    /**
     * The possibly-null {@link FlowNode#id} this suite was generated in.
     *
     * @since 1.22
     */
    @Exported(visibility=9)
    @CheckForNull
    public String getNodeId() {
        return nodeId;
    }

    /**
     * The possibly-empty list of {@link FlowNode#id}s for enclosing blocks within which this suite was generated.
     *
     * @since 1.22
     */
    @Exported(visibility=9)
    @NonNull
    public List<String> getEnclosingBlocks() {
        if (enclosingBlocks != null) {
            return Collections.unmodifiableList(enclosingBlocks);
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * The possibly-empty list of display names of enclosing blocks within which this suite was generated.
     *
     * @since 1.22
     */
    @Exported(visibility=9)
    @NonNull
    public List<String> getEnclosingBlockNames() {
        if (enclosingBlockNames != null) {
            return Collections.unmodifiableList(enclosingBlockNames);
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * The stdout of this test.
     *
     * @return the stdout of this test.
     * @since 1.281
     * @see CaseResult#getStdout()
     */
    @Exported
    public String getStdout() {
        return stdout;
    }

    /**
     * The stderr of this test.
     *
     * @return the stderr of this test.
     * @since 1.281
     * @see CaseResult#getStderr()
     */
    @Exported
    public String getStderr() {
        return stderr;
    }

    /**
     * The absolute path to the original test report. OS-dependent.
     *
     * @return the absolute path to the original test report.
     */
    public String getFile() {
        return file;
    }

    public TestResult getParent() {
        return parent;
    }
    
    public long getStartTime() {
    	return startTime;
    }
    
    public void setStartTime(long start) {
    	this.startTime = start;
    }

    @Exported(visibility=9)
    public String getId() {
        return id;
    }

    @Exported(inline=true,visibility=9)
    public List<CaseResult> getCases() {
        return cases;
    }

    public SuiteResult getPreviousResult() {
    	CTTestResult pr = parent.getPreviousResult();
        if(pr==null)    return null;
        if(pr instanceof CTTestResult)
            return ((TestResult)pr).getSuite(name);
        return null;
    }

    /**
     * Returns the {@link CaseResult} whose {@link CaseResult#getFullDisplayName()}
     * is the same as the given string.
     *
     * @param caseResultFullDisplayName The case FullDisplayName.
     *
     * @return the {@link CaseResult} with the provided name.
     */
    public CaseResult getCase(String caseResultFullDisplayName) {
        return casesByName().get(caseResultFullDisplayName);
    }

    public Set<String> getClassNames() {
        Set<String> result = new HashSet<>();
        for (CaseResult c : cases) {
            result.add(c.getClassName());
        }
        return result;
    }

    /** KLUGE. We have to call this to prevent freeze()
     * from calling c.freeze() on all its children,
     * because that in turn calls c.getOwner(),
     * which requires a non-null parent.
     * @param parent
     */
    public void setParent(TestResult parent) {
        this.parent = parent;
    }

    /*package*/ boolean freeze(TestResult owner) {
        if(this.parent!=null)
            return false;   // already frozen

        this.parent = owner;
        for (CaseResult c : cases)
            c.freeze(this);
        return true;
    }
    
    /**
     * Parses time as epoch milli from time string
     * @param time
     * @return time in epoch milli
     */
    public long parseTime(String time) {
        try {
            // if time is not in supported format due to missing zulu and offset
            if (time.charAt(time.length() - 1) != 'Z' && !time.contains("+") && time.lastIndexOf("-") <= 7)
                time += 'Z';
            OffsetDateTime odt = OffsetDateTime.parse(time.replace(" ", "")); 
            return odt.toInstant().toEpochMilli();
        } catch (Exception e) {
            // If time format causes error in parsing print message and return -1
            LOGGER.warning("Could not parse start time from timestamp.");
            return -1;
        }
    }

    private static final long serialVersionUID = 1L;

    private static final Pattern SUREFIRE_FILENAME = Pattern.compile("TEST-(.+)\\.xml");

    /**
     * Merges another SuiteResult into this one.
     * 
     * @param sr the SuiteResult to merge into this one
     */
    public void merge(SuiteResult sr) {
        for (CaseResult cr : sr.getCases()) {
            addCase(cr);
            cr.replaceParent(this);
        }
    }
}
