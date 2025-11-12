package com.mfl.om.common;

import org.w3c.dom.Document;

import com.mfl.om.api.AbstractCustomAPI;
import com.yantra.yfc.log.YFCLogCategory;
import com.yantra.yfs.japi.YFSEnvironment;
import com.yantra.yfs.japi.YFSException;

/**
 * Utility API class for master data related interactions
 *
 */
public class MasterDataAPIUtils extends AbstractCustomAPI {
    
    private static YFCLogCategory LOGGER = YFCLogCategory.instance(MasterDataAPIUtils.class);
    private static final String GET_COMMON_CODE_LIST_API = "getCommonCodeList";
    
    private static final String GET_COMMON_CODE_TEMPLATE = "<CommonCode OrganizationCode='%s' CodeType='%s' CodeValue='%s' />";
    
    private static final String GET_COMMON_CODE_ATTRIBUTE_OUTPUT_TEMPLATE = "<CommonCodeList> <CommonCode CodeLength='' CodeLongDescription='' CodeName='' CodeShortDescription=''"
        + " CodeSymbol='' CodeType='' CodeValue='' OrganizationCode=''> <CommonCodeAttribute AttributeName=''"
        + " Value=''/> </CommonCodeAttribute> </CommonCodeList>";
    private static final String GET_COMMON_CODE_VALUE_FROM_SHORT_DESCRIPTION_XPATH = "/CommonCodeList/CommonCode[@CodeValue='%s']/@CodeShortDescription";
    private static final String GET_COMMON_CODE_VALUE_FROM_ATTRIBUTE_VALUE_XPATH = "/CommonCodeList/CommonCode/CommonCodeAttribute[@Name='%s']/@Value";
    
    public Document getCommonCodeByCodeValue(YFSEnvironment env, String organizationCode, String codeType, String codeKey) throws YFSException {
        String getCommonCodeListInputXML = String.format(GET_COMMON_CODE_TEMPLATE, organizationCode, codeType, codeKey);
        LOGGER.verbose("getCommonCodeListInput:" + getCommonCodeListInputXML);
        
        Document getCommonCodeInput = GeneralUtils.convertToDocument(getCommonCodeListInputXML);
        
        env.setApiTemplate(GET_COMMON_CODE_LIST_API, GeneralUtils.convertToDocument(GET_COMMON_CODE_ATTRIBUTE_OUTPUT_TEMPLATE));
        Document getCommonCodeOutput = invokeAPI(env, GET_COMMON_CODE_LIST_API, getCommonCodeInput);
        env.clearApiTemplate(GET_COMMON_CODE_LIST_API);
        
        return getCommonCodeOutput;
    }
    
    public Document getCommonCodeByCodeType(YFSEnvironment env, String organizationCode, String codeType) throws YFSException {
        return getCommonCodeByCodeValue(env, organizationCode, codeType, "");
    }
    
    public String getCommonCodeValueFromShortDescription(YFSEnvironment env, String organizationCode, String codeType, String codeKey) throws YFSException {
        Document getCommonCodeOutput = getCommonCodeByCodeValue(env, organizationCode, codeType, codeKey);
        String value = getCommonCodeValueFromShortDescription(getCommonCodeOutput, codeKey);
        return value;
    }
    
    public static String getCommonCodeValueFromShortDescription(Document getCommonCodeOutput, String codeKey) throws YFSException {
        String valueXpath = String.format(GET_COMMON_CODE_VALUE_FROM_SHORT_DESCRIPTION_XPATH, codeKey);
        String value = GeneralUtils.extractAttribute(getCommonCodeOutput, valueXpath);
        return value;
    }
    
    public static String getCommonCodeValueFromAttributeValue(Document getCommonCodeOutput, String attributeName) throws YFSException {
        String value = null;
        
        if (getCommonCodeOutput != null) {
            String valueXpath = String.format(GET_COMMON_CODE_VALUE_FROM_ATTRIBUTE_VALUE_XPATH, attributeName);
            value = GeneralUtils.extractAttribute(getCommonCodeOutput, valueXpath);
        }
        return value;
    }
    
    public boolean isAuditEnabledForTransaction(YFSEnvironment env, String transactionName) {
        boolean auditEnabled = false;
        String codeType = "INTERFACE_AUDIT";
        Document auditAccessSetup = getCommonCodeByCodeType(env, "DEFAULT", codeType);
        String globalSwitchedOff = getCommonCodeValueFromShortDescription(auditAccessSetup, "ALL_OFF");
        
        if (LOGGER.isDebugEnabled()) {
            LOGGER.verbose("CommonCode setup for codeType :" + codeType + " global setting: " + globalSwitchedOff + " transaction name to check "
                + transactionName + " from common code output:" + GeneralUtils.convertDocToString(auditAccessSetup));
        }
        
        if (GeneralUtils.isValidString(globalSwitchedOff) && GeneralUtils.getBooleanValue(globalSwitchedOff)) {
            // its globally switched off, so return as audit not enabled
            return auditEnabled;
        }
        String transactionEnabled = getCommonCodeValueFromShortDescription(auditAccessSetup, transactionName);
        if (GeneralUtils.getBooleanValue(transactionEnabled)) {
            auditEnabled = true;
        }
        return auditEnabled;
        
        // if neither globally switched off nor setup at transaction level then do not allow audit i.e. return the default value of audit not enabled
        return auditEnabled;
    }
    
}