package com.mfl.om.api;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;
import com.mfl.om.fms.FMSOrderProcessingHelper;
import com.mfl.om.common.GeneralUtils;
import com.mfl.om.common.MasterDataAPIUtils;
import com.mfl.om.common.OMSConstants;
import com.mfl.om.common.TransactionDataUtils;
import com.yantra.yfc.dom.YFCDocument;
import com.yantra.yfc.dom.YFCElement;
import com.yantra.yfc.dom.YFCNode;
import com.yantra.yfc.dom.YFCNodeList;
import com.yantra.yfc.log.YFCLogCategory;
import com.yantra.yfc.util.YFCCommon;
import com.yantra.yfs.japi.YFSEnvironment;

public class SOReleaseRequestProcessAPI extends AbstractCustomAPI {
    
    public static final YFCLogCategory LOG = YFCLogCategory.instance(SOReleaseRequestProcessAPI.class);
    
    public static final String SHIPMENT_NO_XPATH = "/Shipment/@ShipmentNo";
    public static final String ENT_ORG_XPATH = "/Shipment/Extn/@EntOrg";
    public static final String SHIPNODE_XPATH = "/Shipment/@ShipNode";
    public static final String ORGANIZATION_CODE_XPATH = "/Shipment/@SellerOrganizationCode";
    public static final String ENTERPRISE_CODE_XPATH = "/Shipment/@EnterpriseCode";
    
    // Reconstructed based on usage: String.format(..., shipmentNo, orgCode, shipNode)
    public static final String GET_SHIPMENT_DETAILS_INPUT = "<Shipment ShipmentNo='%s' SellerOrganizationCode='%s' ShipNode='%s'/>";
    
    public static final String FULFILMENT_TYPE_INPUT = "/Shipment/ShipmentLines/ShipmentLine[1]/OrderLine/@FulfillmentType";
    public static final String LINE_SHIP_NODE_INPUT = "/Shipment/ShipmentLines/ShipmentLine[1]/OrderLine/@ShipNode";
    public static final String NODE_TYPE_XPATH = "/Shipment/ShipNode/@NodeType";
    public static final String REQ_SHIP_DATE = "/Shipment/ShipmentLines/ShipmentLine[1]/Order/@ReqShipDate";
    public static final String SHOP_CODE_XPATH = "/Shipment/ShipmentLines/ShipmentLine[1]/Order/Extn/@ShopCode";
    public static final String IS_HYPER_LOCAL_ORDER_XPATH = "/Shipment/ShipmentLines/ShipmentLine[1]/Order/Extn/@IsHyperlocalOrder";
    public static final String SUPER_IS_HYPER_LOCAL_LINE_XPATH = "/Shipment/ShipmentLines/ShipmentLine[1]/OrderLine/Extn/@IsHyperLocal";
    public static final String MPPO_AMOUNT_XPATH = "/Shipment/ShipmentLines/ShipmentLine[1]/Order/Extn/@MPPOAmount";
    public static final String SHIPMENT_EXTN_XPATH = "/Shipment/Extn";
    public static final String LINE_DISPATCH_PRIORITY_XPATH = "/Shipment/ShipmentLines/ShipmentLine[1]/OrderLine/Extn/EXTNOrderLineInfoList/EXTNOrderLineInfo/DispatchPriority";
    
    // TCNS UC SHOPIFY
    private static final String SHOPIFY_ORDERNO_XPATH = "/Shipment/ShipmentLines/ShipmentLine[1]/Order/Extn/EXTNOrderInfoList/EXTNOrderInfo/@ShopifyOrderNo";

    public void releaseRequestProcess(YFSEnvironment env, Document inputDoc) {
        // Input to this code is Create Shipment ON SUCCESS event XML
        LOG.beginTimer("SOReleaseRequestProcessAPI:releaseRequestProcess");
        LOG.verbose("Input to releaseRequestProcess: " + GeneralUtils.convertDocToString(inputDoc));
        
        String shipmentNo = GeneralUtils.extractAttribute(inputDoc, SHIPMENT_NO_XPATH);
        String shipNode = GeneralUtils.extractAttribute(inputDoc, SHIPNODE_XPATH);
        String orgCode = GeneralUtils.extractAttribute(inputDoc, ORGANIZATION_CODE_XPATH);
        String reqShipDate = GeneralUtils.extractAttribute(inputDoc, REQ_SHIP_DATE);
        String LineShipNode = GeneralUtils.extractAttribute(inputDoc, LINE_SHIP_NODE_INPUT);
        
        LOG.verbose("reqShipDate: " + reqShipDate);
        
        String getShipmentDetailsInputXML = String.format(GET_SHIPMENT_DETAILS_INPUT, shipmentNo, orgCode, shipNode);
        Document getShipmentDetailsInputDoc = GeneralUtils.convertToDocument(getShipmentDetailsInputXML);
        
        LOG.verbose("Input to getShipmentDetails API: " + getShipmentDetailsInputXML);

        String voucherName = null;
        String voucherNote = null;
        String cvVoucher = null;
        String dvVoucher = null;
        String eqvVoucher = null;
        String csatVoucher = null;
        String lspVoucher = null;
        double shippingChrage = 0.0;
        double convenienceFee = 0.0;
        double codCharge = 0.0;
        double prodDiscount = 0.0;
        double cashDiscount = 0.0;
        double giftWrapAmount = 0.0;
        String orderType = null;
        String entryType = "";
        String vendorID = "";
        String brandName = "";
        String vendorName = "";
        String egvReference = "";
        String shopifyOrderNo = "";
        
        // code changes for domestic jaypore
        String shipmentFulfillment = "";
        Document shipmentDetailsOutputDoc;
        
        if (OMSConstants.MFL_ORG.equals(orgCode)) {
            shipmentDetailsOutputDoc = invokeService(env, OMSConstants.SERVICE_GET_SHIPMENT_DETAILS_WITH_SELLER_ID, getShipmentDetailsInputDoc);
        } else {
            shipmentDetailsOutputDoc = invokeService(env, OMSConstants.SERVICE_GET_SHIPMENT_DETAILS, getShipmentDetailsInputDoc);
        }
        
        YFCElement shipmentDetailsOutEle = YFCDocument.getDocumentFor(shipmentDetailsOutputDoc).getDocumentElement();
        shipmentDetailsOutEle.setAttribute("ReqShipDate", reqShipDate);
        
        LOG.verbose("Output of getShipmentDetails API: " + shipmentDetailsOutEle.toString());
        
        String fulfillmentType = GeneralUtils.extractAttribute(shipmentDetailsOutputDoc, FULFILMENT_TYPE_INPUT);
        String nodeType = GeneralUtils.extractAttribute(shipmentDetailsOutputDoc, NODE_TYPE_XPATH);
        String enterpriseCode = GeneralUtils.extractAttribute(shipmentDetailsOutputDoc, ENTERPRISE_CODE_XPATH);
        String shopCode = GeneralUtils.extractAttribute(shipmentDetailsOutputDoc, SHOP_CODE_XPATH);
        String isHyperlocalOrder = GeneralUtils.extractAttribute(shipmentDetailsOutputDoc, IS_HYPER_LOCAL_ORDER_XPATH);
        String isHyperlocalLine = GeneralUtils.extractAttribute(shipmentDetailsOutputDoc, SUPER_IS_HYPER_LOCAL_LINE_XPATH);
        
        LOG.verbose("Attributes that decides whether or not SAP Node Type: " + nodeType);
        
        // ShopCode for Virtual Store identification
        shipmentDetailsOutEle.setAttribute("ShopCode", shopCode);
        
        // Changes for adding MPPO Amount in SAP Release Request <<START>>
        // double mppoAmount = GeneralUtils.extractAttribute(inputDoc, MPPO_AMOUNT_XPATH);
        double mppoAmount = GeneralUtils.convertToDouble(GeneralUtils.extractAttribute(inputDoc, MPPO_AMOUNT_XPATH), 0.0);
        YFCElement shipmentExtnEle = shipmentDetailsOutEle.getChildElement("Extn");
        shipmentExtnEle.setAttribute("MPPOAmount", mppoAmount);
        
        // CH-7196-TC-MPOS Queue Split adding EntOrg Field
        String entorg = GeneralUtils.extractAttribute(inputDoc, ENT_ORG_XPATH);
        shipmentDetailsOutEle.setAttribute(OMSConstants.ENT_ORG, entorg);
        if (GeneralUtils.isValidString(entorg)) {
            shipmentExtnEle.removeAttribute(OMSConstants.ENT_ORG);
        }
        // Changes for adding MPPO Amount in SAP Release Request <<END>>
        
        // code changes for domestic Jaypore
        shipmentFulfillment = shipmentExtnEle.getAttribute("ShipmentFulfillment");
        
        if ("NTO".equalsIgnoreCase(shipmentFulfillment)) {
            shipmentExtnEle.setAttribute("IsNTO", "Y");
            shipmentExtnEle.setAttribute("IsListing", "N");
            shipmentExtnEle.removeAttribute("ShipmentFulfillment");
        } else if ("LISTING".equalsIgnoreCase(shipmentFulfillment)) {
            shipmentExtnEle.setAttribute("IsNTO", "N");
            shipmentExtnEle.setAttribute("IsListing", "Y");
            shipmentExtnEle.removeAttribute("ShipmentFulfillment");
        } else if ("SOR/PRIVATELABEL".equalsIgnoreCase(shipmentFulfillment)) {
            shipmentExtnEle.removeAttribute("ShipmentFulfillment");
        }
        
        YFCNodeList<YFCElement> shipmentLineNodeList = shipmentDetailsOutEle.getElementsByTagName("ShipmentLine");
        for (YFCElement eachShipmentLine : shipmentLineNodeList) {
            
            YFCElement eachShipmentLineExtn = eachShipmentLine.getChildElement("Extn");
            YFCElement eachShipmentOrderLine = eachShipmentLine.getChildElement("OrderLine");
            
            orderType = eachShipmentLine.getChildElement("Order").getAttribute("OrderType");
            entryType = eachShipmentLine.getChildElement("Order").getAttribute("EntryType");
            vendorID = eachShipmentLine.getChildElement("Order").getAttribute("VendorID");
            vendorName = eachShipmentLine.getChildElement("Order").getChildElement("Extn").getAttribute("VendorName");
            
            shippingChrage = GeneralUtils.convertToDouble(eachShipmentLineExtn.getAttribute("ShippingCharge"), 0.0);
            codCharge = GeneralUtils.convertToDouble(eachShipmentLineExtn.getAttribute("CODCharges"), 0.0);
            giftWrapAmount = GeneralUtils.convertToDouble(eachShipmentLineExtn.getAttribute("GiftWrapCharge"), 0.0);
            prodDiscount = GeneralUtils.convertToDouble(eachShipmentLineExtn.getAttribute("ProductDiscount"), 0.0);
            cashDiscount = GeneralUtils.convertToDouble(eachShipmentLineExtn.getAttribute("CashDiscount"), 0.0);
            
            // code changes for SuperApp <<START>>
            brandName = eachShipmentLine.getChildElement("Order").getChildElement("Extn").getAttribute("BrandName");
            String orderLineVendorID = eachShipmentOrderLine.getChildElement("Extn").getAttribute("VendorID");
            String orderLineBrandName = eachShipmentOrderLine.getChildElement("Extn").getAttribute("BrandName");
            String orderLineBrandId = eachShipmentOrderLine.getChildElement("Extn").getAttribute("BrandId");
            
            LOG.info("orderLineVendorID: " + orderLineVendorID);
            LOG.info("orderLineBrandName: " + orderLineBrandName);
            
            if ("SuperApp".equalsIgnoreCase(orderType)) {
                eachShipmentLine.getChildElement("Order").setAttribute("VendorID", orderLineVendorID);
                eachShipmentLine.getChildElement("Order").getChildElement("Extn").setAttribute("BrandName", orderLineBrandName);
                eachShipmentOrderLine.getChildElement("Extn").removeAttribute("VendorID");
                eachShipmentOrderLine.getChildElement("Extn").removeAttribute("BrandName");
                eachShipmentOrderLine.getChildElement("Extn").removeAttribute("BrandId");
                
                YFCNodeList<YFCElement> paymentList = eachShipmentLine.getChildElement("Order").getElementsByTagName("PaymentMethod");
                YFCElement orderEle = eachShipmentLine.getChildElement("Order");
                YFCElement payMethodsEleOrg = orderEle.getChildElement("PaymentMethods");
                
                Iterator<YFCElement> it = paymentList.iterator();
                YFCDocument paymentMethodDoc = YFCDocument.createDocument("PaymentMethods");
                YFCElement payMethodsEleNew = paymentMethodDoc.getDocumentElement();
                
                while (it.hasNext()) {
                    YFCElement i = it.next();
                    String paymentType = i.getAttribute("PaymentType");
                    
                    if (paymentType.contains("TRENDIN_POINT") && !YFCCommon.isVoid(orderLineBrandId) && !paymentType.contains(orderLineBrandId)) {
                        // skip
                    } else {
                        YFCNode importNode = paymentMethodDoc.importNode(i, true);
                        payMethodsEleNew.appendChild(importNode);
                    }
                }
                
                orderEle.removeChild(payMethodsEleOrg);
                YFCNode importNode = orderEle.importNode(payMethodsEleNew);
                orderEle.appendChild(importNode);
            }
            // code changes for superapp <<END>>

            YFCElement eachLinePriceInfo = eachShipmentLine.getChildElement("OrderLine").getChildElement("LinePriceInfo");
            String shipmentQuantity = eachShipmentLine.getAttribute("Quantity");
            double quantity = GeneralUtils.convertToDouble(shipmentQuantity, 0.0);
            double unitPriceD = GeneralUtils.convertToDouble(eachLinePriceInfo.getAttribute("UnitPrice"), 0.0);
            YFCElement eachShipmentLineOrderExtn = eachShipmentLine.getChildElement("Order").getChildElement("Extn");
            
            double LineAmount = unitPriceD * quantity;
            eachLinePriceInfo.setAttribute("ExLineAmount", LineAmount);
            
            // Net Sales Value Calculation
            String unitPrice = eachShipmentOrderLine.getChildElement("LinePriceInfo").getAttribute("UnitPrice");
            String listPrice = eachShipmentOrderLine.getChildElement("LinePriceInfo").getAttribute("ListPrice");
            
            double mrp = GeneralUtils.convertToDouble(unitPrice, 0.0);
            double lstmrp = GeneralUtils.convertToDouble(listPrice, 0.0);
            double qty = GeneralUtils.convertToDouble(eachShipmentLine.getAttribute("Quantity"), 0.0);
            double promoDiscount = (lstmrp - mrp) * qty;
            double lineTotal = mrp * qty;
            double charges = shippingChrage + codCharge + giftWrapAmount;
            double discounts = prodDiscount + cashDiscount;
            double netSalesValue = lineTotal + charges - discounts;
            
            String orderNo = shipmentDetailsOutEle.getAttribute("OrderNo");
            
            // Get the Trendin wallet voucher code
            YFCNodeList<YFCElement> trendinWalletNodeList = eachShipmentOrderLine.getElementsByTagName("EXTNTrendinWallet");
            for (YFCElement eachTrendinWallet : trendinWalletNodeList) {
                voucherName = eachTrendinWallet.getAttribute("VoucherName");
                LOG.verbose("Voucher Name for the each trendin wallet line: " + voucherName);
                
                if (GeneralUtils.isValidString(voucherName)) {
                    if (OMSConstants.CV_VOUCHER.equalsIgnoreCase(voucherName)) {
                        LOG.verbose("customer paid using credit voucher");
                        voucherNote = eachTrendinWallet.getAttribute("VoucherNote");
                        cvVoucher = voucherName;
                    }
                    if (OMSConstants.DV_VOUCHER.equalsIgnoreCase(voucherName)) {
                        LOG.verbose("customer paid using discount voucher");
                        dvVoucher = voucherName;
                    }
                    if (OMSConstants.EGV_VOUCHER.equalsIgnoreCase(voucherName)) {
                        LOG.verbose("customer paid using Electronic Gift voucher");
                        eqvVoucher = eachTrendinWallet.getAttribute("VoucherUniqueCode");
                        // Changes for adding new gift card vendor GYFTR
                        egvReference = eachTrendinWallet.getAttribute(OMSConstants.A_EGV_REFERENCE);
                    }
                    if (OMSConstants.LSP_VOUCHER.equalsIgnoreCase(voucherName)) {
                        LOG.verbose("customer paid using LSP points");
                        lspVoucher = voucherName;
                    }
                    if (OMSConstants.CSAT_VOUCHER.equalsIgnoreCase(voucherName)) {
                        LOG.verbose("customer paid using CSAT values");
                        csatVoucher = voucherName;
                    }
                }
            }
            
            // CH-8312/CH-8313 MFL Returns Profiler and Charges module - Convenience Fee
            if (enterpriseCode.equalsIgnoreCase(OMSConstants.MFL_ORG)) {
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.DELIVERY_CHARGE, OMSConstants.CONV_DELIVERY_CH);
                // Consolidate all other charges using the helper method for clean, repeatable logic.
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.CV_SHIP_AMT, OMSConstants.CV_CONV_AMT);
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.DV_SHIP_AMT, OMSConstants.DV_CONV_AMT);
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.CSAT_SHIP_AMT, OMSConstants.CSAT_CONV_AMT);
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.LOYALP_SHIP_AMT, OMSConstants.LOYALP_CONV_AMT);
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.LY_POINTS_SHIP_AMT, OMSConstants.LY_POINTS_CONV_AMT);
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.EGV_SHIP_AMT, OMSConstants.EGV_CONV_AMT);
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.PREPAID_SHIP_AMT, OMSConstants.PREPAID_CONV_AMT);
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.COD_SHIP_AMT, OMSConstants.COD_CONV_AMT);
                GeneralUtils.sumAndSetAttribute(eachShipmentLineExtn, OMSConstants.LSP_SHIP_AMT, OMSConstants.LSP_CONV_AMT);
            }

            eachShipmentLineExtn.setAttribute("CVCode", cvVoucher);
            eachShipmentLineExtn.setAttribute("EGVCode", eqvVoucher);
            // Changes for adding new gift card vendor GYFTR
            eachShipmentLineExtn.setAttribute("EGVReference", egvReference);
            eachShipmentLineExtn.setAttribute("CVCreditNoteNo", voucherNote);
            eachShipmentLineExtn.setAttribute("DVCode", dvVoucher);
            eachShipmentLineExtn.setAttribute("LSPCode", lspVoucher);
            eachShipmentLineExtn.setAttribute("CSATCode", csatVoucher);
            eachShipmentLineExtn.setAttribute("NetSalesValue", netSalesValue);
            eachShipmentLineExtn.setAttribute("ListPrice", lstmrp);
            eachShipmentLineExtn.setAttribute("PromotionalDiscountAmount", promoDiscount);

            // CH-7790/CH-7791 Adding MPPOLineAmount in Line Level <<START>>
            String strmppoLineAmount = eachShipmentOrderLine.getChildElement("Extn").getAttribute("MPPOLineAmount");
            double mppoLineAmount = GeneralUtils.convertToDouble(strmppoLineAmount, 0.0);
            eachShipmentLineExtn.setAttribute("MPPOLineAmount", mppoLineAmount);
            eachShipmentOrderLine.getChildElement("Extn").removeAttribute("MPPOLineAmount");
            // CH-7790/CH-7791 Adding MPPOLineAmount in Line Level <<STOP>>

            YFCElement eachTrendinWalletList = eachShipmentOrderLine.getChildElement("Extn").getChildElement("EXTNTrendinWalletList");
            if (!YFCCommon.isVoid(eachTrendinWalletList)) {
                eachShipmentOrderLine.getChildElement("Extn").removeChild(eachTrendinWalletList);
            }
            
            YFCElement eachShippingChargeList = eachShipmentOrderLine.getChildElement("Extn").getChildElement("EXTNShippingChargeList");
            if (!YFCCommon.isVoid(eachShippingChargeList)) {
                 eachShipmentOrderLine.getChildElement("Extn").removeChild(eachShippingChargeList);
            }
            
            YFCElement eachConvenienceFeeList = eachShipmentOrderLine.getChildElement("Extn").getChildElement("EXTNConvenienceFeeList");
            if (!YFCCommon.isVoid(eachConvenienceFeeList)) {
                 eachShipmentOrderLine.getChildElement("Extn").removeChild(eachConvenienceFeeList);
            }

            // Apportion the Line Charges in case of single orderline with multiple shipments
            String shipOutPlNo = eachShipmentOrderLine.getAttribute("PrimeLineNo");
            String shipOutSblNo = eachShipmentOrderLine.getAttribute("SubLineNo");
            double shipmentQty = eachShipmentLine.getDoubleAttribute("Quantity");
            LOG.verbose("shipmentQty: " + shipmentQty);
            
            Document ordLineListOutDoc = getOrderLineList(env, orderNo, shipOutPlNo, shipOutSblNo);
            LOG.verbose("Output of getOrderLineList: " + YFCDocument.getDocumentFor(ordLineListOutDoc));
            
            YFCDocument orderLineListOutDoc = YFCDocument.getDocumentFor(ordLineListOutDoc);
            YFCElement ordLineListOutEle = orderLineListOutDoc.getDocumentElement();
            YFCElement origOrderLineEle = ordLineListOutEle.getChildElement("OrderLine");
            double orginalOrdQty = origOrderLineEle.getDoubleAttribute("OriginalOrderedQty");
            
            // CH-4369, CH-4396 Calculating LineCharge amount based on the Shipment Quantity
            YFCElement linecharge = eachShipmentOrderLine.getChildElement("LineCharges");
            
            if(linecharge != null) {
                YFCNodeList<YFCElement> linechargeEle = linecharge.getElementsByTagName("LineCharge");
                for (YFCElement eachLinechargeEle : linechargeEle) {
                    if (eachLinechargeEle != null && eachLinechargeEle.hasAttribute("ChargePerLine")) {
                        double chargePerLine = eachLinechargeEle.getDoubleAttribute("ChargePerLine");
                        LOG.verbose("chargePerLine:: " + chargePerLine);
                        LOG.verbose("shipmentQty: " + shipmentQty);
                        LOG.verbose("orginalOrdQty: " + orginalOrdQty);
                        
                        if (shipmentQty < orginalOrdQty) {
                            LOG.verbose("shipmentQty is lesser than original ordered Qty ");
                            double eachQtyCharge = chargePerLine / orginalOrdQty;
                            LOG.verbose("chargeDiscount for each line" + eachQtyCharge);
                            double shipmentQtyCharge = eachQtyCharge * shipmentQty;
                            LOG.verbose("shipmentQtyCharge: " + shipmentQtyCharge);
                            eachLinechargeEle.setAttribute("ChargePerLine", shipmentQtyCharge);
                            eachLinechargeEle.setAttribute("ChargeAmount", shipmentQtyCharge);
                        }
                    }
                }
            }

            // CH-8312 CH-8313 MFL Returns Profiler and Charges module
            YFCElement orderEle = eachShipmentLine.getChildElement("Order");
            YFCElement headerCharges = orderEle.getChildElement("HeaderCharges");
            
            if (headerCharges != null) {
                YFCNodeList<YFCElement> headerChargelis = headerCharges.getElementsByTagName("HeaderCharge");
                YFCElement shippingCharge = null;
                YFCElement convenienceFees = null;
                double shippingAmt = 0.00;
                double convenienceAmt = 0.00;
                
                for (YFCElement charge : headerChargelis) {
                    if (charge == null) continue;
                    String name = null;
                    String chargeAmtStr = null;
                    double amount = 0.00;
                    
                    try {
                        name = charge.getAttribute("ChargeName");
                        chargeAmtStr = charge.getAttribute("ChargeAmount");
                        if (name == null || chargeAmtStr == null || chargeAmtStr.trim().isEmpty()) {
                            LOG.verbose("Skipping charge due to missing ChargeName or ChargeAmount.");
                            continue;
                        }
                        amount = Double.parseDouble(chargeAmtStr.trim());
                    } catch (Exception e) {
                        LOG.verbose("Error parsing ChargeAmount for ChargeName: " + name + " value:" + chargeAmtStr + " error: " + e.getMessage());
                        continue;
                    }
                    
                    if ("SHIPPING_CHARGE".equalsIgnoreCase(name)) {
                        shippingCharge = charge;
                        shippingAmt = amount;
                    } else if ("CONVENIENCE_FEE".equalsIgnoreCase(name)) {
                        convenienceFees = charge;
                        convenienceAmt = amount;
                    }
                }
                
                if (shippingCharge != null) {
                    shippingCharge.setAttribute("RemainingChargeAmount", String.valueOf(shippingAmt + convenienceAmt));
                    shippingCharge.setAttribute("ChargeAmount", String.valueOf(shippingAmt + convenienceAmt));
                } else if (convenienceFees != null) {
                    YFCElement newShipping = headerCharges.createChild("HeaderCharge");
                    newShipping.setAttribute("ChargeAmount", String.valueOf(convenienceAmt));
                    newShipping.setAttribute("ChargeCategory", convenienceFees.getAttribute("ChargeCategory"));
                    newShipping.setAttribute("ChargeNameKey", convenienceFees.getAttribute("ChargeNameKey"));
                    newShipping.setAttribute("InvoicedChargeAmount", convenienceFees.getAttribute("InvoicedChargeAmount"));
                    newShipping.setAttribute("IsBillable", convenienceFees.getAttribute("IsBillable"));
                    newShipping.setAttribute("IsDiscount", convenienceFees.getAttribute("IsDiscount"));
                    newShipping.setAttribute("Reference", convenienceFees.getAttribute("Reference"));
                    newShipping.setAttribute("ChargeName", "SHIPPING_CHARGE");
                    newShipping.setAttribute("RemainingChargeAmount", String.valueOf(convenienceAmt));
                }
            }

            MasterDataAPIUtils masterDataAPIUtils = new MasterDataAPIUtils();
            // CH-8853/CH-8854 PFRL SDD/NDO activation on MP for PFRL (dispatch priority should be picked from line level in order XML)
            if ("DROPSHIP".equalsIgnoreCase(orderType)) {
                String dispatchPriority = GeneralUtils.extractAttribute(shipmentDetailsOutputDoc, LINE_DISPATCH_PRIORITY_XPATH);
                Optional.ofNullable(dispatchPriority).filter(s -> !s.trim().isEmpty())
                    .ifPresent(p -> eachShipmentLineOrderExtn.setAttribute("DispatchPriority", p));
            } else if ((OMSConstants.PFRL_ORG.equalsIgnoreCase(enterpriseCode)) && (!"DROPSHIP".equalsIgnoreCase(orderType))) {
                String isHyperLocal = eachShipmentOrderLine.getChildElement("Extn").getAttribute("IsHyperLocal");
                String codeValue = "";
                // CH-6161/CH-6162 Code changes for PFRL-HL Enhancement
                String isSDDNDO = eachShipmentOrderLine.getChildElement("Extn").getAttribute("IsSDDNDO");
                
                if ("Y".equalsIgnoreCase(isHyperLocal)) {
                    codeValue = "Y".equalsIgnoreCase(isSDDNDO) ? "SDDNDO" : "HYPERLOCAL";
                } else {
                    codeValue = fulfillmentType;
                }
                
                if (!YFCCommon.isVoid(codeValue)) {
                    Document getCommonCodeInDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, OMSConstants.PFRL_ORG, "DISPATCH_PRIORITY", codeValue);
                    String dispatchPriority = GeneralUtils.extractAttribute(getCommonCodeInDoc, "/CommonCodeList/CommonCode/@CodeShortDescription");
                    eachShipmentLineOrderExtn.setAttribute("DispatchPriority", dispatchPriority);
                }
            }
            // Code changes for adding dispatch priority for PFRL <<>>
            // CH-5065/CH-5066 Code changes for adding dispatch priority for MFL <<Start>>
            else if (OMSConstants.MFL_ORG.equalsIgnoreCase(enterpriseCode)) {
                if (!OMSConstants.YES_INDICATOR.equalsIgnoreCase(isHyperlocalLine) && !OMSConstants.YES_INDICATOR.equalsIgnoreCase(isHyperlocalOrder)) {
                    LOG.verbose("MFL Dispatch Priority");
                    String codeType = "";
                    String codeValue = orderType;
                    
                    // Code changes for CH-5192 For fulfillment type
                    String isExpressDel = eachShipmentOrderLine.getChildElement("Extn").getAttribute("IsExpressDel");
                    if (!YFCCommon.isVoid(isExpressDel) && isExpressDel.equalsIgnoreCase("Y")) {
                        codeType = "EXP_DISPATCHPRIORITY";
                    } else if (fulfillmentType.startsWith(OMSConstants.STD_FULFILLMENT_TYPE)) {
                        codeType = "STD_DISPATCHPRIORITY";
                    } else if (OMSConstants.EXP_HOME_DEL.equalsIgnoreCase(fulfillmentType)) {
                        codeType = "EXP_DISPATCHPRIORITY";
                    }
                    
                    LOG.verbose("CodeType: " + codeType + " CodeValue: " + codeValue);
                    
                    if (!YFCCommon.isVoid(codeValue) && !YFCCommon.isVoid(codeType)) {
                        Document getCommonCodeInDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, OMSConstants.MFL_ORG, codeType, codeValue);
                        String dispatchPriority = GeneralUtils.extractAttribute(getCommonCodeInDoc, "/CommonCodeList/CommonCode/@CodeShortDescription");
                        LOG.verbose("DispatchPriority: " + dispatchPriority);
                        eachShipmentLineOrderExtn.setAttribute("DispatchPriority", dispatchPriority);
                    }
                }
            }
            // TCNS UC SHOPIFY <<START>>
            LOG.verbose("OrderType: " + orderType);
            LOG.verbose("EntryType: " + entryType);
            
            if (OMSConstants.TCNS.equalsIgnoreCase(orderType) && OMSConstants.UC_ENTRY_TYPE.equalsIgnoreCase(entryType)) {
                shopifyOrderNo = GeneralUtils.extractAttribute(shipmentDetailsOutputDoc, SHOPIFY_ORDERNO_XPATH);
                eachShipmentLineOrderExtn.getChildElement(OMSConstants.E_EXTN_ORDERINFO_LIST)
                    .getChildElement(OMSConstants.E_EXTN_ORDERINFO)
                    .removeAttribute(OMSConstants.A_SHOPIFY_ORDER_NO);
                LOG.verbose("Order-Extn:" + eachShipmentLineOrderExtn.toString());
                LOG.verbose("ShopifyOrderNo:" + shopifyOrderNo);
            }
            // TCNS UC SHOPIFY <<STOP>>
        } // End of ShipmentLine Loop

        // CH-5065/CH-5066 Code changes for adding dispatch priority for MFL <<End>>
        // CH-6871 Adding EnterpriseCode, OrderType and ORG
        shipmentDetailsOutEle.setAttribute("OrderType", orderType);
        
        // Modified for stamping Hyper Local Order flag
        LOG.info("isHyperLocalOrder: " + isHyperlocalOrder);
        LOG.info("isHyperlocalLine: " + isHyperlocalLine);
        
        if ("Y".equalsIgnoreCase(isHyperlocalOrder) || "Y".equalsIgnoreCase(isHyperlocalLine)) {
            shipmentDetailsOutEle.setAttribute("IsHyperlocalOrder", "Y");
        } else {
            shipmentDetailsOutEle.setAttribute("IsHyperlocalOrder", "N");
        }
        
        // Integration audit
        LOG.verbose("Integration audit payload: " + GeneralUtils.convertDocToString(shipmentDetailsOutputDoc));
        String integAuditIp = GeneralUtils.convertDocToString(shipmentDetailsOutputDoc);
        invokeService(env, "IF05MFLOrderRelease2SAP", YFCDocument.getDocumentFor(integAuditIp).getDocument());
        
        // Code changes for CH-5192 For fulfillment type
        // Code changes for TCNS - 6247
        TransactionDataUtils utilsObj = new TransactionDataUtils();
        boolean isD365Node = utilsObj.checkIsD365Node(env, shipNode, enterpriseCode);
        String IsD365Node = "";
        
        if (isD365Node) {
            shipmentDetailsOutEle.setAttribute("IsD365Node", "Y");
            IsD365Node = "Y";
        } else {
            shipmentDetailsOutEle.setAttribute("IsD365Node", "N");
            IsD365Node = shipmentDetailsOutEle.getAttribute("IsD365Node");
        }
        
        LOG.verbose("IsD365Node: " + IsD365Node);
        
        // CH-6985 CH-6986 MFL-TCNS Brand.com
        // TCNS Vendor Addition Configuration
        boolean isTCNSVendor = utilsObj.getCommonCodeListWithOrganisationCodeValue(env, enterpriseCode, OMSConstants.TCNS_DROPSHIP_VENDORS, vendorID);
        LOG.verbose("isTCNSVendor:: " + isTCNSVendor);
        
        // TCNS UC SHOPIFY <<START>>
        if (GeneralUtils.isValidString(shopifyOrderNo)) {
            shipmentDetailsOutEle.setAttribute(OMSConstants.A_SHOPIFY_ORDER_NO, shopifyOrderNo);
        }
        // TCNS UC SHOPIFY STOP
        
        if (("DROPSHIP".equalsIgnoreCase(orderType) && isTCNSVendor) || (OMSConstants.UC_ENTRY_TYPE.equalsIgnoreCase(entryType))) {
            LOG.verbose("Request message to MPI for TCNS: " + GeneralUtils.convertDocToString(shipmentDetailsOutputDoc));
            String sellerId = shipmentExtnEle.getAttribute(OMSConstants.SELLER_ID);
            
            // CH-6983 Code changes for MFL-TCNS Dropship/MP on MPOS
            if (IsD365Node.equalsIgnoreCase(OMSConstants.YES_INDICATOR) || (OMSConstants.UC_ENTRY_TYPE.equalsIgnoreCase(entryType))) {
                invokeService(env, OMSConstants.SERVICE_RELEASE_REQUEST_TO_STORE, shipmentDetailsOutputDoc);
            } else if (StringUtils.isNotEmpty(sellerId)) {
                shipmentDetailsOutEle.setAttribute("SellerId", sellerId);
                shipmentDetailsOutEle.setAttribute("System", FMSOrderProcessingHelper.systemFromSellerId(env, sellerId));
                
                ZonedDateTime now = ZonedDateTime.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
                String dispatchByDate = now.format(formatter);
                shipmentExtnEle.setAttribute("DispatchByDate", dispatchByDate);
                shipmentDetailsOutEle.removeAttribute("ShipNode");
                
                invokeService(env, OMSConstants.SERVICE_RELEASE_REQUEST_TO_FMS, shipmentDetailsOutputDoc);
            }
        } else if (fulfillmentType.startsWith(OMSConstants.STD_FULFILLMENT_TYPE) && OMSConstants.DC_NODE_TYPE.equalsIgnoreCase(nodeType)) {
            LOG.verbose("Request message to SAP: " + GeneralUtils.convertDocToString(shipmentDetailsOutputDoc));
            
            if (enterpriseCode.equalsIgnoreCase(OMSConstants.MFL_ORG)) {
                if (orderType.equalsIgnoreCase(OMSConstants.FE21_ORDER_TYPE) || 
                   (!YFCCommon.isVoid(vendorID) && 
                   (vendorID.equalsIgnoreCase(OMSConstants.MYNTRA_FE21_VENDOR_ID)
                    || vendorID.equalsIgnoreCase(OMSConstants.MYNTRA_FE21_VENDOR_ID_NEW)
                    || vendorID.equalsIgnoreCase(OMSConstants.TATACLIQ_FE21_VENDOR_ID)
                    || vendorID.equalsIgnoreCase(OMSConstants.NYKAA_FE21_VENDOR_ID)
                    || vendorID.equalsIgnoreCase(OMSConstants.NYKAA_FE21_VENDOR_ID_NEW_1)
                    || vendorID.equalsIgnoreCase(OMSConstants.FK_FE21_VENDOR_ID)
                    || vendorID.equals(OMSConstants.FE21_FLIPKART_BOSS_VENDOR_ID)
                    || vendorID.equalsIgnoreCase(OMSConstants.AJIO_FE21_VENDOR_ID)))) {
                    
                    // Invoke service to drop the Release Request message to SAP
                    shipmentDetailsOutEle.setAttribute("ORG", "F21");
                    
                    if (StringUtils.isNotEmpty(shipmentExtnEle.getAttribute(OMSConstants.SELLER_ID))) {
                        // CH-3100 Remove duplicate Shipnode field from Shipment XML to FMS
                        // Code changes for Unicommerce Development Changes [CH-4718/CH-4719]
                        shipmentDetailsOutEle.removeAttribute("ShipNode");
                        shipmentDetailsOutEle.setAttribute("SellerId", FMSOrderProcessingHelper.sellerIdFromShipNode(env, shipNode));
                        // Code changes for Mapping of seller Id with System [CH-3483]
                        shipmentDetailsOutEle.setAttribute("System", FMSOrderProcessingHelper.systemFromShipNode(env, shipNode));
                        
                        ZonedDateTime now = ZonedDateTime.now();
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
                        String dispatchByDate = now.format(formatter);
                        shipmentExtnEle.setAttribute("DispatchByDate", dispatchByDate);
                        
                        invokeService(env, OMSConstants.SERVICE_RELEASE_REQUEST_TO_FMS, shipmentDetailsOutputDoc);
                        shipmentDetailsOutEle.setAttribute("IsProformaInvoice", OMSConstants.YES_INDICATOR);
                        shipmentDetailsOutEle.setAttribute("ShipNode", shipNode);
                    }
                } else {
                    shipmentDetailsOutEle.setAttribute("ORG", "MFL");
                    if (StringUtils.isNotEmpty(shipmentExtnEle.getAttribute(OMSConstants.SELLER_ID))) {
                        // CH-3100 Remove duplicate Shipnode field from Shipment XML to FMS
                        ZonedDateTime now = ZonedDateTime.now();
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
                        String dispatchByDate = now.format(formatter);
                        shipmentExtnEle.setAttribute("DispatchByDate", dispatchByDate);
                        
                        // CH-4718/CH-4719 code changes for Unicommerce Development Changes
                        shipmentDetailsOutEle.setAttribute("SellerId", FMSOrderProcessingHelper.sellerIdFromShipNode(env, shipNode));
                        shipmentDetailsOutEle.removeAttribute("ShipNode");
                        
                        // Code changes for Mapping of seller Id with System [CH-3483]
                        shipmentDetailsOutEle.setAttribute("System", FMSOrderProcessingHelper.systemFromShipNode(env, shipNode));
                        
                        invokeService(env, OMSConstants.SERVICE_RELEASE_REQUEST_TO_FMS, shipmentDetailsOutputDoc);
                        shipmentDetailsOutEle.setAttribute("IsProformaInvoice", OMSConstants.YES_INDICATOR);
                        shipmentDetailsOutEle.setAttribute("ShipNode", shipNode);
                    }
                    // Changes for F21-MPOS Queue merging
                    invokeService(env, OMSConstants.SERVICE_RELEASE_REQUEST_TO_STORE, shipmentDetailsOutputDoc);
                }
            } else if (enterpriseCode.equalsIgnoreCase(OMSConstants.PFRL_ORG)) {
                // [CH-5539] Code changes for PFRL-PT BOSS Migration for MPOS
                if (IsD365Node.equalsIgnoreCase(OMSConstants.YES_INDICATOR)) {
                    invokeService(env, OMSConstants.SERVICE_PFRL_RELEASE_REQUEST_TO_STORE, shipmentDetailsOutputDoc);
                } else {
                    // Invoking release request to SAP service in case of FFLF Store orders
                    invokeService(env, OMSConstants.SERVICE_PFRL_RELEASE_REQUEST_TO_SAP, shipmentDetailsOutputDoc);
                }
                
                // Integration audit
                LOG.verbose("Integration audit payload " + GeneralUtils.convertDocToString(shipmentDetailsOutputDoc));
                // invokeService(env, "IF05MFLOrderRelease2SAP", YFCDocument.getDocumentFor(integAuditIp).getDocument());
            }
        }
        
        LOG.endTimer("SOReleaseRequestProcessAPI:releaseRequestProcess");
    }

    public Document getOrderLineList(YFSEnvironment env, String orderNo, String primeLineNo, String subLineNo) {
        // call getOrderLineList
        YFCDocument getOrderLineInDoc = YFCDocument.createDocument("OrderLine");
        YFCElement getOrderLineInEle = getOrderLineInDoc.getDocumentElement();
        getOrderLineInEle.setAttribute("PrimeLineNo", primeLineNo);
        getOrderLineInEle.setAttribute("SubLineNo", subLineNo);
        YFCElement orderEle = getOrderLineInEle.createChild("Order");
        orderEle.setAttribute("OrderNo", orderNo);
        
        YFCDocument getOrderLineListOutDoc = YFCDocument.getDocumentFor("<OrderLineList><OrderLine PrimeLineNo='' SubLineNo='' OriginalOrderedQty='' OrderedQty=''><Order/><LineCharges/></OrderLine></OrderLineList>");
        
        Document ordLineListOutDoc = invokeAPI(env, "getOrderLineList", getOrderLineInDoc.getDocument(), getOrderLineListOutDoc.getDocument());
        return ordLineListOutDoc;
    }
}