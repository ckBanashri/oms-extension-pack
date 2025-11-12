package com.mfl.om.fms;

import com.mfl.om.common.GeneralUtils;
import com.mfl.om.common.MasterDataAPIUtils;
import com.mfl.om.common.OMSConstants;
import com.yantra.yfc.log.YFCLogCategory;
import com.yantra.yfs.japi.YFSEnvironment;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

public class FMSOrderProcessingHelper {
    
    public static final YFCLogCategory LOG = YFCLogCategory.instance(FMSOrderProcessingHelper.class);
    
    public static boolean isD365Node(YFSEnvironment env, String shipNode) {
        // call getCommonCodeList
        /*
         * <CommonCode OrganizationCode="MFL" CodeType="FMS_NODES" CodeValue="WBLRWBL" />
         */
        MasterDataAPIUtils masterDataAPIUtils = new MasterDataAPIUtils();
        Document getCommonCodeInDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, OMSConstants.MFL_ORG, "FMS_NODES", shipNode);
        NodeList commonCodeList = getCommonCodeInDoc.getElementsByTagName("CommonCode");
        return GeneralUtils.isValidNodeList(commonCodeList);
    }
    
    public static String sellerIdFromShipNode(YFSEnvironment env, String shipNode) {
        // call getCommonCodeList
        /*
         * <CommonCode OrganizationCode="MFL" CodeType="FMS_NODES" CodeValue="WBLRWBL" />
         */
        MasterDataAPIUtils masterDataAPIUtils = new MasterDataAPIUtils();
        LOG.verbose("FMSOrderProcessingHelper:sellerIdFromShipNode");
        Document getCommonCodeInDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, OMSConstants.MFL_ORG, "FMS_NODES", shipNode);
        String sellerId = GeneralUtils.extractAttribute(getCommonCodeInDoc, "/CommonCodeList/CommonCode/@CodeShortDescription");
        return sellerId;
    }
    
    //code changes for Mapping of seller Id with System [CH-3481]<<START>>
    public static String systemFromShipNode(YFSEnvironment env, String shipNode) {
        // call getCommonCodeList
        /*
         * <CommonCode OrganizationCode="MFL" CodeType="FMS_NODES" CodeValue="WBLRWBL" />
         */
        MasterDataAPIUtils masterDataAPIUtils = new MasterDataAPIUtils();
        LOG.verbose("FMSOrderProcessingHelper:sellerIdFromShipNode");
        Document getCommonCodeInDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, OMSConstants.MFL_ORG, "FMS_NODES", shipNode);
        
        String system = GeneralUtils.extractAttribute(getCommonCodeInDoc, "/CommonCodeList/CommonCode/@CodeLongDescription");
        
        return system;
    }
    
    public static String systemFromSellerId(YFSEnvironment env, String sellerId) {
        // call getCommonCodeList
        /*
         * <CommonCode OrganizationCode="MFL" CodeType="FMS_SELLERID"
         * CodeValue="11004756" />
         */
        MasterDataAPIUtils masterDataAPIUtils = new MasterDataAPIUtils();
        LOG.verbose("FMSOrderProcessingHelper:sellerIdFromShipNode");
        Document getCommonCodeInDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, OMSConstants.MFL_ORG, "FMS_SELLERID", sellerId);
        String system = GeneralUtils.extractAttribute(getCommonCodeInDoc, "/CommonCodeList/CommonCode/@CodeShortDescription");
        
        return system;
    }
    
    // Mapping of seller Id with System[CH-3481]<<END>>
    
    public static Document getSellerIdList(YFSEnvironment env) {
        // call getCommonCodeList
        /*
         * <CommonCode OrganizationCode="MFL" CodeType="FMS_NODES" CodeValue="WBLRWBL"
         * />
         */
        MasterDataAPIUtils masterDataAPIUtils = new MasterDataAPIUtils();
        Document getCommonCodeInDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, OMSConstants.MFL_ORG, "FMS_NODES", "");
        
        return getCommonCodeInDoc;
    }
    
    //[CH-6247] MFL-TCNS Implementation on Sterling<<START>>
    public static boolean getTcnsBrandsList(YFSEnvironment env, String brandName) {
        // call getCommonCodeList
        /*
         * <CommonCode OrganizationCode="MFL" CodeType="TCNS_BRANDS" CodeValue="Aurelia/W/Wishful/Folksong/Elleven"
         * />
         */
        LOG.beginTimer("FMSOrderProcessingHelper:getTcnsBrandsList");
        MasterDataAPIUtils masterDataAPIUtils = new MasterDataAPIUtils();
        Document getCommonCodeInDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, OMSConstants.MFL_ORG, "TCNS_BRANDS", brandName);
        String codeValue = GeneralUtils.extractAttribute(getCommonCodeInDoc, "/CommonCodeList/CommonCode/@CodeValue");
        
        boolean isTcnsItem = false;
        if (GeneralUtils.isValidString(codeValue)) {
            isTcnsItem = true;
        }
        LOG.verbose("isTcnsItem: " + isTcnsItem);
        LOG.endTimer("FMSOrderProcessingHelper:getTcnsBrandsList");
        return isTcnsItem;
        
    }
    //[CH-6247] MFL-TCNS Implementation on Sterling<<STOP>>
    
}