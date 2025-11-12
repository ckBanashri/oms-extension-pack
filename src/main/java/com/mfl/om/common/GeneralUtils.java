package com.mfl.om.common;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.yantra.yfc.dom.YFCDocument;
import com.yantra.yfc.dom.YFCElement;
import com.yantra.yfc.dom.YFCNode;
import com.yantra.yfc.log.YFCLogCategory;
import com.yantra.yfs.japi.YFSException;

public class GeneralUtils {
    
    private static YFCLogCategory log = YFCLogCategory.instance(GeneralUtils.class);
    
    public static final String YYYY_MM_DD_DATE_FORMAT = "yyyy-MM-dd";
    public static final String YYYY_MM_DD_HH_MM_SS_NO_SPACE_DATE_FORMAT = "yyyyMMddHHmmss";
    public static final String YYYY_MM_DD_HH_MM_SS_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final SimpleDateFormat sdf = new SimpleDateFormat(YYYY_MM_DD_HH_MM_SS_DATE_FORMAT);
    
    private static XPathFactory factory = XPathFactory.newInstance();
    private static XPath xpath = factory.newXPath();
    
    public static String extractAttribute(Document document, String xPath) {
        String attributeValue = null;
        try {
            if (document != null && xPath != null) {
                attributeValue = xpath.evaluate(xPath, document);
            }
        } catch (XPathExpressionException e) {
            log.warn("extractAttribute - invalid xpath or xml: " + xPath + " : document: " + document);
        }
        return attributeValue;
    }
    
    public static String extractAttribute(Node node, String xPath) {
        String attributeValue = null;
        try {
            if (node != null && xPath != null) {
                attributeValue = xpath.evaluate(xPath, node);
            }
        } catch (XPathExpressionException e) {
            log.warn("extractAttribute - invalid xpath or xml: " + xPath + " : node: " + node);
        }
        return attributeValue;
    }
    
    public static NodeList extractNodes(Document document, String xPath) {
        NodeList nodes = null;
        try {
            if (document != null && xPath != null) {
                nodes = (NodeList) xpath.evaluate(xPath, document, XPathConstants.NODESET);
            }
        } catch (XPathExpressionException e) {
            log.warn("extractNodes - invalid xpath or xml: " + xPath + " : document: " + document);
        }
        return nodes;
    }
    
    public static NodeList extractNodes(Node node, String xPath) {
        NodeList nodes = null;
        try {
            if (node != null && xPath != null) {
                nodes = (NodeList) xpath.evaluate(xPath, node, XPathConstants.NODESET);
            }
        } catch (XPathExpressionException e) {
            log.warn("extractNodes - invalid xpath or xml: " + xPath + " : node: " + node);
        }
        return nodes;
    }
    
    public static Node extractNode(Document document, String xPath) {
        Node node = null;
        try {
            if (document != null && xPath != null) {
                node = (Node) xpath.evaluate(xPath, document, XPathConstants.NODE);
            }
        } catch (XPathExpressionException e) {
            log.warn("extractNode - invalid xpath or xml: " + xPath + " : document: " + document);
        }
        return node;
    }
    
    public static Node extractNode(Node sourceNode, String xPath) {
        Node node = null;
        try {
            if (sourceNode != null && xPath != null) {
                node = (Node) xpath.evaluate(xPath, sourceNode, XPathConstants.NODE);
            }
        } catch (XPathExpressionException e) {
            log.warn("extractNode - invalid xpath or xml: " + xPath + " : sourceNode: " + sourceNode);
        }
        return node;
    }
    
    public static boolean evaluateBoolean(Document document, String xPath) {
        boolean evaluationResult = false;
        try {
            evaluationResult = (Boolean) xpath.evaluate(xPath, document, XPathConstants.BOOLEAN);
        } catch (XPathExpressionException e) {
            log.warn("evaluateBoolean - invalid xpath or xml: " + xPath + " : document: " + document);
        }
        return evaluationResult;
    }
    
    public static Document createDocument(String rootElementTag) {
        Document document = null;
        try {
            document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        } catch (ParserConfigurationException e) {
            throw new YFSException("Unable to operate with Document", "ERR001", "Document creation error");
        }
        Element rootElement = document.createElement(rootElementTag);
        document.appendChild(rootElement);
        return document;
    }
    
    public static String getNextAvailableDate(Date baseDate, int hoursToAdd, int minutesToAdd) {
        final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(baseDate);
        calendar.add(Calendar.HOUR_OF_DAY, hoursToAdd);
        calendar.add(Calendar.MINUTE, minutesToAdd);
        Date necessaryDate = calendar.getTime();
        
        String formattedDate = sdf.format(necessaryDate);
        return formattedDate;
    }
    
    //code changes for Dirty node to be removed on SAP inventory push (or 9999 days) [CH-4172]<<START>>
    public static String getNextAvailableDateFromDays(Date baseDate, int daysToAdd, int hoursToAdd) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(baseDate);
        calendar.add(Calendar.DAY_OF_MONTH, daysToAdd);
        calendar.add(Calendar.HOUR_OF_DAY, hoursToAdd);
        Date necessaryDate = calendar.getTime();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formattedDate = sdf.format(necessaryDate);
        return formattedDate;
    }
    
    //code changes for Dirty node to be removed on SAP inventory push (or 9999 days) [CH-4172]<<STOP>>
    public static Date getAdjustedDate(Date baseDate, int hoursToAdd, int minutesToAdd) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(baseDate);
        calendar.add(Calendar.HOUR_OF_DAY, hoursToAdd);
        calendar.add(Calendar.MINUTE, minutesToAdd);
        return calendar.getTime();
    }
    
    public static String convertDateToText(Date date, String format) {
        String formattedDate = null;
        
        if (date != null) {
            sdf.applyPattern(format);
            formattedDate = sdf.format(date);
            sdf.applyPattern(YYYY_MM_DD_HH_MM_SS_DATE_FORMAT);
        }
        return formattedDate;
    }
    
    public static Date convertToDate(String dateAsText) throws ParseException {
        return convertToDate(dateAsText, YYYY_MM_DD_HH_MM_SS_DATE_FORMAT);
    }
    
    public static Date convertToDate(String dateAsText, String format) throws ParseException {
        Date parsedDate = null;
        
        if (isValidString(dateAsText)) {
            sdf.applyPattern(format);
            parsedDate = sdf.parse(dateAsText);
            sdf.applyPattern(YYYY_MM_DD_HH_MM_SS_DATE_FORMAT);
        }
        return parsedDate;
    }
    
    public static int convertToInt(String number, int defaultValue) {
        int convertedValue = 0;
        
        if (number != null) {
            try {
                convertedValue = Integer.parseInt(number);
            } catch (NumberFormatException e) {
                // the input is not a number; keep quiet and assume a default
                // value
                convertedValue = defaultValue;
            }
        }
        return convertedValue;
    }
    
    public static float convertToFloat(String number, int defaultValue) {
        float convertedValue = 0;
        
        if (number != null) {
            try {
                convertedValue = Float.parseFloat(number);
            } catch (NumberFormatException e) {
                // the input is not a number; keep quiet and assume a default
                // value
                convertedValue = defaultValue;
            }
        }
        return convertedValue;
    }
    
    public static Double getDouble(String orderStatus) {
        int count = orderStatus.length() - orderStatus.replaceAll("[^\\\\]", "").length();
        int dot1 = orderStatus.indexOf(".");
        if (count == 2) {
            int dot2 = orderStatus.indexOf(".", dot1 + 1);
            orderStatus = orderStatus.substring(0, dot2);
        }
        return Double.parseDouble(orderStatus);
    }
    
    public static double convertToDouble(String number, int defaultValue) {
        double convertedValue = 0;
        if (number != null) {
            try {
                convertedValue = Double.parseDouble(number);
            } catch (NumberFormatException e) {
                // the input is not a number; keep quiet and assume a default
                // value
                convertedValue = defaultValue;
            }
        }
        return convertedValue;
    }
    
    public static Document convertToDocument(String xmlString) {
        Document document = null;
        
        if (isValidString(xmlString)) {
            try {
                document = YFCDocument.parse(xmlString).getDocument();
            } catch (SAXException e) {
                throw handleException(e.getCause(), null);
            } catch (IOException e) {
                throw handleException(e.getCause(), null);
            }
        }
        return document;
    }
    
    public static String convertDocToYFCDocToString(Document inDoc) {
        if (inDoc == null) {
            return null;
        }
        return inDoc.toString();
    }
    
    public static String convertDocToString(Document inDoc) {
        String xmlInString = null;
        try {
            if (inDoc != null) {
                YFCDocument yfcDoc = YFCDocument.getDocumentFor(inDoc);
                xmlInString = yfcDoc.getString();
            }
        } catch (Exception e) {
            throw handleException(e.getCause(), null);
        }
        return xmlInString;
    }
    
    public static Document convertStringToDoc(String str) throws TransformerException, ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
        InputSource source = new InputSource(new StringReader(str));
        Document inDoc = docBuilder.parse(source);
        return inDoc;
    }
    
    public static String convertNodeToString(Node inputNode) {
        String xmlInString = null;
        try {
            if (inputNode != null) {
                YFCDocument yfcDoc = YFCDocument.getNodeFor(inputNode);
                xmlInString = yfcDoc.toString();
            }
        } catch (Exception e) {
            throw handleException(e.getCause(), null);
        }
        return xmlInString;
    }
    
    public static Document createDocument() throws ParserConfigurationException {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
    }
    
    public static boolean isValidString(String value) {
        return ((value != null) && (value.trim().length() > 0));
    }
    
    public static boolean isValidList(List values) {
        return (values != null) && (values.size() > 0);
    }
    
    public static boolean isValidNodeList(NodeList values) {
        return (values != null) && (values.getLength() > 0);
    }
    
    public static boolean getBooleanValue(String value) {
        boolean indicator = false;
        
        if (value != null) {
            indicator = OMSConstants.YES_INDICATOR.equalsIgnoreCase(value) || Boolean.parseBoolean(value);
        }
        return indicator;
    }
    
    public static String getBooleanText(Boolean indicator) {
        if (indicator) {
            return OMSConstants.YES_INDICATOR;
        } else {
            return OMSConstants.NO_INDICATOR;
        }
    }
    
    /**
     * This method is static and handles systemic exceptions.
     * * @param throwable Instance of Exception object.
     * @param locale Locale Locale of the system.
     * @return Returns the object of YFSException
     */
    public static YFSException handleException(Throwable throwable, Locale locale) {
        YFSException yfsException = null;
        
        if (throwable instanceof YFSException) {
            yfsException = (YFSException) throwable;
        } else {
            String stackTrace = getStackTrace(throwable);
            yfsException = new YFSException(throwable.getMessage(), "", stackTrace);
        }
        return yfsException;
    }
    
    /**
     * This methods retrieves the stack trace from a exception object.
     * * @param throwable The exception instance.
     * @return A string format of stack trace.
     */
    private static String getStackTrace(Throwable throwable) {
        if (throwable == null) {
            return "Null Exception Stack";
        } else {
            StringWriter sWriter = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sWriter));
            return sWriter.toString();
        }
        // something
    }
    
    public static boolean isValidMap(Map mapEntity) {
        boolean valid = (mapEntity != null && !mapEntity.isEmpty()) ? true : false;
        return valid;
    }
    
    public static String convertOMSDateFormat(String omsDate) {
        StringBuilder sbOmsDateFormat = new StringBuilder();
        String inDateArr[] = omsDate.split("T");
        String timeArr[] = inDateArr[1].split("-");
        sbOmsDateFormat.append(inDateArr[0]).append(" ").append(timeArr[0]).append(":000");
        return sbOmsDateFormat.toString();
    }
    
    public static String convertReportHeaderDateFormat(String reportDate) {
        
        DateFormat rdf = new SimpleDateFormat("MM/dd/yyyy");
        SimpleDateFormat rformat2 = new SimpleDateFormat("dd-MMM-yy");
        Date rconvertedformatDate;
        String convertedFormat = "";
        
        try {
            rconvertedformatDate = rdf.parse(reportDate);
            convertedFormat = rformat2.format(rconvertedformatDate);
            
        } catch (ParseException e) {
            
            e.printStackTrace();
        }
        return convertedFormat;
    }
    
    // CH-6417 | CH-6418 Bug Fix for FlyteEID to Flamingo from Sterling
    public static String convertToFlyteDate(String dateAsText) throws ParseException {
        String format = "yyyy-MM-dd";
        String formattedDate = null;
        
        if (GeneralUtils.isValidString(dateAsText)) {
            SimpleDateFormat sdfOutput = new SimpleDateFormat(format);
            SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
            Date parsedDate = sdfInput.parse(dateAsText);
            formattedDate = sdfOutput.format(parsedDate);
        }
        return formattedDate;
    }
    
    //CH-8312/CH-8313 MFL Returns Profiler and Charges module - Convenience Fee
    public static BigDecimal getNumericAttribute(YFCElement element, String attributeName) {
        if (element == null) {
            return BigDecimal.ZERO;
        }
        
        String attrValue = element.getAttribute(attributeName);
        // Check if the attribute string is null, empty, or just whitespace.
        if (attrValue == null || attrValue.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        // Check if the attribute is a valid number.
        try {
            return new BigDecimal(attrValue.trim());
        } catch (NumberFormatException e) {
            // Log the warning and return ZERO
            log.warn("Attribute " + attributeName + " with value " + attrValue + " is not a valid number.");
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(attrValue);
        } catch (NumberFormatException e) {
            // The attribute contains a value that is not a valid number.
            // Log this for debugging if necessary, and return ZERO.
            return BigDecimal.ZERO;
        }
    }

    public static void sumAndSetAttribute(YFCElement element, String targetAttr, String sourceAttr) {
        BigDecimal targetValue = getNumericAttribute(element, targetAttr);
        BigDecimal sourceValue = getNumericAttribute(element, sourceAttr);
        // Use .add() for BigDecimal arithmetic and .toPlainString() to avoid scientific notation.
        element.setAttribute(targetAttr, targetValue.add(sourceValue).toPlainString());
    }
}