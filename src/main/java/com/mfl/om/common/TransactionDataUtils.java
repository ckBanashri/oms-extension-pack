package com.mfl.om.common;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;

import com.mfl.om.api.AbstractCustomAPI;
import com.mfl.om.api.MFLStoreUpdateProcessAPI;
import com.yantra.yfc.dom.YFCDocument;
import com.yantra.yfc.dom.YFCElement;
import com.yantra.yfc.dom.YFCNodeList;
import com.yantra.yfc.log.YFCLogCategory;
import com.yantra.yfc.util.YFCCommon;
import com.yantra.yfs.japi.YFSEnvironment;

public class TransactionDataUtils extends AbstractCustomAPI {
    
    public static YFCLogCategory LOG = YFCLogCategory.instance(TransactionDataUtils.class);
    public static final String GET_ORDER_LIST_INPUT_TEMPLATE = "<OrderLine OrderHeaderKey='%s' DocumentType='%s' />";
    public static final String GET_ORDER_LIST_INP_TEMPLATE = "<Order OrderNo='%s' OrderHeaderKey='%s' DocumentType='%s' />";
    
    //[CH-4304] code changes for Cancellation Bug Fix
    public static final String GET_ORDER_DETAILS_INPUT_TEMPLATE = "<Order OrderNo='%s' OrderHeaderKey='%s' EnterpriseCode='%s' DocumentType='%s'/>";
    public static final String GET_ORDER_DETAILS_INPUT_TEMPLATE_OHK = "<Order OrderHeaderKey='%s' />";
    public static final String GET_ORDER_LINE_INPUT_TEMPLATE = "<OrderLine OrderLineKey='%s' />";
    //Changes for Exchange[CH-2979/CH-3099] added EXTNOrderInfoList -> EXTNOrderInfo IsExchange='Y' /> </EXTNOrderInfoList> in template
    //[CH-7167 CH-7168] Adding EntOrg in all the interfaces
    //[CH-7450] | PFRL Partial lines of TataCliq Orders getting stuck in Scheduled Status
    public static final String GET_ORDER_LIST_OUTPUT_TEMPLATE = "<OrderList> <Order BillToID='' CustomerEMailID='' OrderDate='' EntryType='' OrderType='' DocumentType='' EnterpriseCode='' VendorID=''>"
        + " <OrderLine HoldFlag='' OrderHeaderKey='' Status='' MinOrderSatus='' MaxOrderSatus='' SellerOrganizationCode='' Modifyts=''> <PaymentMethods> <PaymentMethod"
        + " /> </PaymentMethods> <HeaderCharges> <HeaderCharge ChargeAmount='' /> </HeaderCharges> <Extn IsHyperlocalOrder='' ImmdRefundInits='' RefundStatus='' TypeOfOrder='' PhoneNo=''"
        + " RefundType='' PickUpType='' ReferenceOrderNo='' ISFOrder='' FCustomerID='' VendorName='' BrandName='' EntOrg=''> <EXTNBankDetailsList/>"
        + " <EXTNOrderInfoList> <EXTNOrderInfo OrderInfoKey='' IsExchange='' CustomerID=''> </EXTNOrderInfo> </EXTNOrderInfoList> <EXTNOrderSignedInfoList> <EXTNOrderSignedInfo"
        + " OrderSignedInfoKey=''> </EXTNOrderSignedInfo> </EXTNOrderSignedInfoList> </Extn> </OrderLine> <OrderLine ReturnReason='' MinLineStatus='' MaxLineStatus='' MaxLineStatusDesc=''"
        + " DerivedFromOrderLineKey='' DerivedFromOrderHeaderKey='' OrderHeaderKey='' OrderLineKey='' ShipNode='' OriginalOrderedQty='' RemainingQty='' OrderedQty=''"
        + " StatusQuantity='' SubLineNo='' PrimeLineNo='' LineType=''> <Extn OrderItemid='' InvoiceNo='' StyleCode='' AssignStoreCount=''"
        + " MPInvoiceDate='' VendorID='' BrandID='' Personalization=''/> <EXTNTrendinWalletList> <EXTNTrendinWallet VoucherName=''"
        + " VoucherNote=''> <EXTNTaxBreakupList> <EXTNTaxBreakup TaxRate=''> </EXTNTaxBreakup> </EXTNTaxBreakupList> </Extn>"
        + " </EXTNTrendinWallet> </EXTNTrendinWalletList> </Extn>"
        + " <Item ItemID=''> </Item> <OrderLineTranQuantity TotalQty=''> </OrderLineTranQuantity> <OrderStatuses> <PersonInfoShipTo State='' /> <LineCharges> <LineCharge /> </LineCharges> <OrderLineKey/> <OrderLines>"
        + " TotalQuantity='' StatusQuantity=''> <OrderStatuses> <OrderStatus Status='' OrderLineKey=''"
        + " /> </OrderStatuses> </OrderLines> </Example> <OrderStatuses> <OrderStatus ShipNode='' OrderLineKey='' /> </OrderStatuses> <OrderLineKey"
        + " /> </OrderLine> </Order> <OrderStatuses /> <OrderLines /> </OrderList>";
        
    //[CH-4304] code changes for Cancellation Bug Fix
    public static final String GET_ORDER_DETAILS_OUTPUT_TEMPLATE = "<Order OrderNo='' OrderHeaderKey='' EnterpriseCode='' DocumentType=''>"
        + " <OrderLine OrderHeaderKey='' Status='' MinOrderStatus='' MaxOrderSatus='' SellerOrganizationCode='' Modifyts=''> <PaymentMethods> <PaymentMethod"
        + " /> </PaymentMethods> <HeaderCharges> <HeaderCharge ChargeAmount='' /> </HeaderCharges> <Extn IsHyperlocalOrder='' ImmdRefundInits='' RefundStatus='' TypeOfOrder='' PhoneNo=''"
        + " RefundType='' PickUpType='' ReferenceOrderNo='' ISFOrder='' FCustomerID='' VendorName='' BrandName='' EntOrg=''> <EXTNBankDetailsList/>"
        + " <EXTNOrderInfoList> <EXTNOrderInfo OrderInfoKey='' IsExchange=''> </EXTNOrderInfo> </EXTNOrderInfoList> <Extn> </OrderLine> <OrderLine ReturnReason='' MinLineStatus='' MaxLineStatus=''"
        + " MaxLineStatusDesc='' Status='' DerivedFromOrderLineKey='' DerivedFromOrderHeaderKey='' OrderHeaderKey='' OrderLineKey='' ShipNode='' OriginalOrderedQty='' RemainingQty='' OrderedQty=''"
        + " StatusQuantity='' SubLineNo='' PrimeLineNo='' LineType=''> <Extn OrderItemid='' InvoiceNo='' StyleCode='' AssignStoreCount=''"
        + " MPInvoiceDate='' VendorID='' BrandID='' Personalization=''> <EXTNTaxBreakupList> <EXTNTaxBreakup TaxRate=''> </EXTNTaxBreakup> </EXTNTaxBreakupList> </Extn>"
        + " <EXTNTrendinWalletList> <EXTNTrendinWallet VoucherName='' VoucherNote=''> </EXTNTrendinWallet> </EXTNTrendinWalletList> </Extn>"
        + " <Item ItemID=''> </Item> <OrderLineTranQuantity TotalQty=''> </OrderLineTranQuantity> <OrderStatuses> <PersonInfoShipTo State='' /> <LineCharges> <LineCharge /> </LineCharges> <OrderLineKey/> <OrderLines>"
        + " TotalQuantity='' StatusQuantity=''> <OrderStatuses> <OrderStatus Status='' OrderLineKey=''"
        + " /> </OrderStatuses> </OrderLines> </Example> <OrderStatuses> <OrderStatus ShipNode='' OrderLineKey='' /> </OrderStatuses> <OrderLineKey"
        + " /> </OrderLine> </Order>";
        
    // [CH-6425 Bugfix for double records getting inserted
    public static final String LSP_REQUEST_OUTPUT_TEMPLATE = "<OrderList> <Order DocumentType='' EnterpriseCode='' OrderNo='' ShipNode='' OrderDate='' EntryType='' VendorID=''"
        + " FreightTerms=''> <Extn RMASource=''> </Extn> <EXTNOrderInfoList> <EXTNOrderInfo OrderInfoKey=''/> </EXTNOrderInfoList> </Extn> <OrderLines> <OrderLine ReturnReason=''"
        + " PrimeLineNo='' SubLineNo='' OrderType='' DocumentType=''> <ItemDetails OrganizationCode=''> <PrimaryInformation ColorCode=''> </PrimaryInformation> </ItemDetails> <Item ItemSrc='' ItemID='' UnitCost=''"
        + " UnitOfMeasure=''> </Item> <DerivedFromOrderLine OrderLineKey=''> </DerivedFromOrderLine> <OrderLineTranQuantity OrderedQty=''> </OrderLineTranQuantity> <PersonInfoShipTo AddressID='' AddressLine1=''"
        + " AddressLine2='' AddressLine3='' AddressLine4='' AddressLine5='' AddressLine6='' City='' Country='' EMailID='' FirstName='' LastName='' MiddleName='' MobilePhone='' State=''"
        + " Title='' ZipCode=''> </PersonInfoShipTo> <Extn OrderItemID='' ShipNode='' InvoiceNo='' StyleCode='' VendorID=''> </Extn> <LinePriceInfo UnitPrice=''> </LinePriceInfo> </OrderLine> </OrderLines>"
        + " <PersonInfoShipTo AddressID='' AddressLine1='' AddressLine2='' AddressLine3='' AddressLine4='' AddressLine5='' AddressLine6='' City='' Country='' EMailID='' FirstName=''"
        + " LastName='' MiddleName='' MobilePhone='' State='' Title='' ZipCode=''> </PersonInfoShipTo> </Order> </OrderList>";
        
    private static final String ELAPSED_HOURS_XPATH = "<TaskQueue/TransactionFilters/RELAPSED_HOURS";
    private static final String ELAPSED_MINUTES_XPATH = "<TaskQueue/TransactionFilters/RELAPSED_MINUTES";
    public static final String PROCESS_COMPLETION_TEMPLATE = "<RegisterProcessCompletionInput KeepTaskOpen='%s' NewTaskDate='%s' > <CurrentTask TaskQKey='%s'"
        + " /> </RegisterProcessCompletionInput>";
        
    private static final String CHANGE_ORDER_STATUS_INPUT = "<OrderLineStatus OrderHeaderKey='%s' TransactionId='%s'"
        + " /> <OrderLine OrderLineKey='' OrderHeaderKey='' Status='' MinLineStatus='' MaxLineStatus=''> <OrderStatuses> <OrderStatus Status='' StatusDate='%s' /> </OrderStatuses> </OrderLine>";
    private static final String STATUS_QTY_CONTROL_INPUT = "<InventoryNodeControl OrganizationCode='%s' InvPictureInCorrectTillDate='%s' InventoryPictureCorrected='N'"
        + " /> <Items> <Item ItemID='%s' NodeControlType='ON_HOLD' /> </Items>";
        
    private static final String GET_SHIPMENT_LIST_INPUT = "<Shipment ShipNode='%s' />";
    private static final String GET_SHIPMENT_LIST_OUTPUT_TEMPLATE = "<Shipments> <Shipment ShipmentKey='' ShipmentNo='' TotalQuantity='' Status='' OrderReleaseKey=''> <Extn"
        + " /> </Shipment> </Shipments>";
    public static final String GET_SHIPMENT_LIST_ORDER_OUTPUT_TEMPLATE = "<Shipments TotalShipmentList=''> <Shipment ShipmentKey='' ShipmentNo='' TotalQuantity='' Status=''"
        + " OrderReleaseKey=''> <ShipmentLines> <ShipmentLine OrderLineKey='' ShipmentLineKey='' OrderReleaseKey='' /> </ShipmentLines> </Shipment> </EntryType=''"
        + " OrderHeaderKey=''> <ExtnOrderLineInfoList> <ExtnOrderLineInfo/> </ExtnOrderLineInfoList> </Extn> <Item ItemID='' /> </OrderLine> </OrderLines> </Shipment> </Shipments>";
        
    public static final String GET_SHIPMENT_FOR_ORDER = "<Order OrderHeaderKey='%s' DocumentType='%s' />";
    public static final String GET_SHIPMENT_FOR_SHIPMENT_ORDER = "<Shipment OrderHeaderKey='%s' OrderNo=''> </Shipment>";
    private static final String GET_SHIPMENT_FOR_ORDER_TEMP = "<ShipmentList> <Shipment OrderHeaderKey='%s' ShipmentNo='' /> <ShipmentLine OrderLineKey=''"
        + " /> <Extn InvoiceNo='' /> </Shipment> <ShipmentList>";
    private static final String AVAILABILITY_CHANGE_NODE_UPDATE = "<InventoryItemAvailabilityChanges AvailabilityChange='' />";
    private static final String GET_SHIPMENT_LINE_LIST_INPUT = "<ShipmentLine OrderLineKey='%s' />";
    public static final String GET_SHIPMENT_LINE_LIST_OUTPUT_TEMPLATE = "<ShipmentLines> <ShipmentLine ShipmentKey='' ShipDate='' ShipmentNo=''"
        + " SellerOrganizationCode='' TrackingNo=''> <Extn InvoiceNo='' /> <OrderLine PrimeLineNo='' Extn OrderItemID='' /> </OrderLine> <Order EntryType='' OrderType=''"
        + " /> </ShipmentLine> </ShipmentLines>";
        
    public static final String GET_ORG_LIST_INPUT = "<Organization OrganizationCode='%s' ParentOrganizationCode='%s' />";
    public static final String GET_ORG_LIST_OUT_TEMPLATE = "<OrganizationList> <Organization OrganizationCode=''> <Extn/> </Organization> </OrganizationList>";
    
    //Dropship new Vendor onboarding process to be configurable along with first cry onboarding[CH-4256]
    public static final String GET_COMMON_CODE_ORGANISATION_CODE_INPUT = "<CommonCode OrganizationCode='%s' CodeValue='%s' />";
    public static final String GET_COMMON_CODE_ORGANISATION_CODE_OUTPUT = "<CommonCodeList> <CommonCode CodeValue='%s' CodeShortDescription='%s' CodeLongDescription='%s'"
        + " /> </CommonCodeList>";
    private static final String RESTRICT_RMA_CREATION_VENDOR = "IGNORE_RMA_CREATION";
    private static final String RETURN_TO_STORE = "RETURN_TO_STORE";
    //CH-4767/CH-4768 If return node is missing in return create xml, fetch the value from default nodes of RVP or RTO from extn_return_details
    private static final String RET_NODE_FROM_TABLE = "RET_NODE_FROM_TABLE";
    
    //Dropship new Vendor onboarding process to be configurable along with first cry onboarding[CH-4256]
    public static final String PFRL_DS_UPD_SHIPNODE = "PFRL_DS_UPD_SHIPNODE";
    public static final String MFL_DS_UPD_SHIPNODE = "MFL_DS_UPD_SHIPNODE";
    public static final String SF_NP_CANCEL_DATE = "SF_NP_CANCEL_DATE";
    public static final String COMMON_CODE_OUTPUT = "<CommonCode OrganizationCode='%s' CodeType='%s' />";
    private static final String COMMON_CODE_OUTPUTT = "<CommonCodeList> <CommonCode CodeValue='%s' CodeShortDescription='%s' CodeLongDescription='%s' /> </CommonCodeList>";
    private static final String BACKORDER_CANCEL_DATE = "BO_CANCEL_DATE";
    private static final String DIRTY_NODE_FILL_DATE = "DIRTY_NODE_FILL_DATE";
    private static final String NoOfDays = "NO_OF_DAYS";
    private static final String NoOfHours = "NO_OF_HOURS";
    public static final String GET_COMPLETE_ORDER_DETAIL_OUT_TEMP = "<OrderLines> <OrderLine OrderHeaderKey='%s'> <Extn /> </OrderLine> <OrderLines> <ReturnOrders> <ReturnOrder OrderHeaderKey=''"
        + " OrderLineKey=''> <DerivedFromOrderHeaderKey LineType=''> </DerivedFromOrderHeaderKey> <OrderLines> <OrderLine OrderHeaderKey='' OriginalOrderedQty='' OrderedQty=''"
        + " PrimeLineNo='' SubLineNo=''> <Item ItemID='' /> <Extn> <EXTNOrderInfoList> <EXTNOrderInfo/> </EXTNOrderInfoList> </Extn> </OrderLine> </OrderLines>"
        + " </ReturnOrder> </ReturnOrders> </Order>";
        
    //[CH-3272/CH-3269] On boarding of Jaypore - Domestic Flow
    public static final String GET_ORDER_LINE_STATUS_LIST_INPUT_TEMPLATE = "<OrderLineStatus DocumentType='%s' EnterpriseCode='%s' OrderHeaderKey='%s' OrderLineKey='%s'"
        + " IgnoreTransactionDependencies='Y' />";
        
    public static final String GET_ORDER_LINE_STATUS_LIST_OUTPUT_TEMPLATE = "<OrderLineStatusList TotalNumberOfRecords=''>\r\n"
        + " <OrderStatus OrderHeaderKey='' ShipNode='' Status='' TotalQuantity=''>\r\n"
        + " <OrderLine OrderHeaderKey=''\r\n"
        + " OrderLineKey='' OrderedQty='' OriginalOrderedQty='' StatusQuantity='' TransactionalUOM=''>\r\n"
        + " <OrderLineTranQuantity OrderedQty='' OriginalOrderedQty='' StatusQuantity='' TransactionalUOM=''>\r\n"
        + " </OrderLineTranQuantity>\r\n"
        + " <OrderLineInvAttRequest InventoryItemKey='' Quantity=''>\r\n"
        + " </OrderLineInvAttRequest>\r\n"
        + " <OrderStatuses>\r\n"
        + " <OrderStatus Status='' StatusDate='' StatusDescription='' StatusKey='' StatusReason=''\r\n"
        + " TotalQuantity='' StatusTranQuantity='' StatusQty='' TotalQuantity='' TransactionalUOM=''> </OrderStatus> </OrderStatuses> <Order EnterpriseCode='' DocumentType=''"
        + " OrderHeaderKey=''> </Order> </OrderLine>\r\n"
        + " </OrderStatus>\r\n"
        + " </OrderLineStatusList>";
        
    public static final String REMOVE_SHIPNODE_IN_ORDER_STR = "<Order OrderHeaderKey='%s' EnterpriseCode='%s' DocumentType='%s' Override='Y' Action='MODIFY'> <OrderLines /> </Order>";
    private static final String GET_ORDER_LIST_OUT_STR = "<OrderList OrderHeaderKey='' EnterpriseCode='0001'/>";
    private static final String GET_ORDER_LIST_IN_STR = "<OrderList TotalOrderLineList=''> <OrderLine OrderHeaderKey='%s' OrderLineKey='%s'"
        + " /> </OrderLines> </OrderList>";
    private static final String CANCEL_CHANGE_SHIPMENT_INPUT = "<Shipment BackOrderRemovedQuantity='%s' Action='%s' ShipNode='%s' SellerOrganizationCode='%s'"
        + " />";
        
    private static final String GET_SHIP_LINE_LIST_IN_STR = "<Shipment ShipmentNo='%s' ShipmentKey='%s' />";
    public static final String GET_SHIP_LINE_LIST_OUT_PLANNING_TEMP = "<ShipmentLines> <ShipmentLine ShipmentKey='%s'> <Extn> <EXTNInvoiceInfoList> <EXTNInvoiceInfo SGSTAmount=''"
        + " SGSTPercentage='' CGSTAmount='' CGSTPercentage='' IGSTAmount='' IGSTPercentage='' GrossAmount='' TaxableAmount='' Cess='' OtherCharges=''"
        + " Discount='' InvoiceAmount=''> </EXTNInvoiceInfo> </EXTNInvoiceInfoList> </Extn> <OrderLine PrimeLineNo=''> <Extn OrderItemID='' HsnCode='' /> </OrderLine> </ShipmentLine> </ShipmentLines>";
    private static final String GET_TYPE_OF_ORDER_INPUT = "<CommonCode OrganizationCode='%s' CodeType='SA_OrderType' CodeShortDescription='%s' />";
    private static final String GET_TYPE_OF_ORDER_OUTPUT = "<CommonCodeList> <CommonCode CodeValue='%s' CodeShortDescription='%s' CodeLongDescription='%s' /> </CommonCodeList>";
    public static final String GET_SHIP_LINE_LIST_OUT_STR = "<ShipmentLines> <ShipmentLine OrderHeaderKey='' PrimeLineNo='' ShipmentKey='%s' DocumentType=''"
        + " /> </ShipmentLine> </ShipmentLines>";
        
    public static final String GET_ORDR_LINE_LIST_OUT_TEMP = "<OrderLineList LastOrderLineKey='' TotalNumberOfRecords=''> <OrderLine OrderHeaderKey='' PrimeLineNo='' DocumentType=''"
        + " OrderHeaderKey='' OriginalOrderedQty=''> <OrderStatuses> <OrderStatus OrderHeaderKey='' OrderLineKey='' OrderLineScheduleKey='' OrderReleaseKey=''"
        + " OrderReleaseStatusKey='' PipelineKey='' ReceivingNode='' ShipNode='' Status='' StatusDate='' StatusDescription='' StatusKey='' StatusReason=''"
        + " TotalQuantity='' StatusTranQuantity='' StatusQty='' TotalQuantity='' TransactionalUOM=''> </OrderStatus> </OrderStatuses> <Order EnterpriseCode='' DocumentType=''"
        + " /> </OrderLine> </OrderLineList>";
        
    //[CH-356] Westbury Integration with Increff removed AcceptOutOfSequenceFlag
    public static final String CHANGE_SHIPMENT_STATUS_INPUT = "<Shipment ShipmentKey='%s' ShipNode='%s' SellerOrganizationCode='%s' TransactionId='%s' BasDropStatus='%s' />";
    public static final String CHANGE_SHIPMENT_INPUT = "<Shipment BackOrderRemovedQuantity='%s' SellerOrganizationCode='%s' ShipNode='%s' ShipmentKey='%s' />";
    public static final String CHANGE_SHIPMENT_INPUTT = "<Shipment DocumentType='%s' SellerOrganizationCode='%s' ShipNode='%s' ShipmentKey='%s' />";
    public static final String ORIGINAL_ORDERED_QUANTITY_XPATH = "/Shipments/Shipment/ShipmentLines/ShipmentLine[@ShipmentLineKey='%s']/OrderLine/@OriginalOrderedQty";
    public static final String ITEM_ID_XPATH = "/Shipments/Shipment/ShipmentLines/ShipmentLine[@ShipmentLineKey='%s']/OrderLine/Extn/@OrderItemID";
    public static final String PRIME_LINE_NO_XPATH = "/Shipments/Shipment/ShipmentLines/ShipmentLine[@ShipmentLineKey='%s']/OrderLine/@PrimeLineNo";
    public static final String SUB_LINE_NO_XPATH = "/Shipments/Shipment/ShipmentLines/ShipmentLine[@ShipmentLineKey='%s']/OrderLine/@SubLineNo";
    public static final String DETAILS_INPUT = "<Shipment ShipmentNo='%s' SellerOrganizationCode='%s' />";
    
    public static final String GET_SHIPMENT_NODE_LIST = "<ShipNode ShipNode='%s' />";
    public static final String GET_SHIPMENT_NODE_LIST_TEMP = "<ShipNodeList> <ShipNode NodeKey='' ShipNode='%s' NodeType=''> </ShipNode> </ShipNodeList>";
    
    public static final String GET_ORDERLINE_STATUS_LIST = "<OrderLineStatus OrderLineKey='' />";
    public static final String GET_ORDERLINE_STATUS_LIST_TEMP = "<OrderLineStatusList> <OrderStatus OrderHeaderKey='' OrderLineKey='' OrderReleaseKey='' Status=''"
        + " TotalQuantity=''> </OrderStatus> </OrderLineStatusList>";
    //[CH-6247] MFL TCNS Change
    public static final String GET_SHIPMENTLIST_FOR_ORDER_TEMP = "<Shipment> <Shipment EnterpriseCode='' ShipmentKey='' OrderNo='' Status=''"
        + " ShipNode=''> <ShipmentHoldTypes> <ShipmentHoldType HoldType='' Status=''> </ShipmentHoldType> </ShipmentHoldTypes> </Shipment> <OrderLine"
        + " OrderLineKey='' PrimeLineNo='' SubLineNo='' FulfillmentType='' OrderedQty='' MinLineStatus='' MaxLineStatus=''> <Extn OrderItemID='' VendorID='' /> </OrderLine> <Order"
        + " OrderHeaderKey='' VendorID=''> <Extn ReferenceOrderNo=''> </Extn> </Order> <ShipmentLines> <ShipmentLine ExtnDeliveryNo='' InvoiceNo='' TripDate=''"
        + " /> </ShipmentLines> </Shipment>";
    //[CH-5151/CH-5152]Release Reservation for Exchange Orders <<START>>
    public static final String GET_INVENTORY_RESERVATION_LIST_TEMP = "<InventoryReservationList> <InventoryReservation DemandType='' ExpirationDate='' InventoryItemKey=''"
        + " OrganizationCode='' Quantity='' ReservationID='' ShipNode=''> <Item ItemID=''/> <InventoryReservation/> </InventoryReservation> </InventoryReservationList>";
    public static final String GET_EXTN_RESERVATION_DETAILS_INPUT = "<ExtnReservationDetails OrganizationCode='%s' RMA='%s' ReservationID='%s' ReservationKey='%s' />";
    //[CH-4767/CH-4768 If return node is missing in return create xml, fetch the value from default nodes of RVP or RTO from extn_return_details
    public static final String GET_EXTN_SETUP_NODE_DETAILS_INPUT = "<ReturnOrderDetails> <OrderLineKey='%s' ForwardNode='%s' />";
    public static final String GET_INV_SUPPLY_TEMP_TEMPLATE = "<ItemList> <Item ConsiderAllNodes=''"
        + " ItemID=''> <OrganizationCodes> <Organization OrganizationCode=''/> </OrganizationCodes> <Supplies> <InventorySupply AvailabilityType=''"
        + " OrganizationCode='' Quantity='' ShipNode='' SupplyType=''> <InventoryItem ItemID=''/> </InventorySupply> </Supplies> </Item>";
    public static final String GET_INV_SUPPLY_INPUT_TEMPLATE = "<InventorySupply ItemID='%s' OrganizationCode='%s' ShipNode='%s' SupplyType='ONHAND' > </InventorySupply>";
    
    public Document getInventoryReservation(YFSEnvironment env, Document inDoc) {
        LOG.beginTimer("TransactionDataUtils:getInventoryReservation");
        String inventoryReservationKey = "";
        YFCDocument yfcInDoc = YFCDocument.getDocumentFor(inDoc);
        YFCElement yfcInEle = yfcInDoc.getDocumentElement();
        String reservationID = yfcInEle.getChildElement(OMSConstants.EXTN_RESERVATION_DETAILS).getAttribute("ReservationID");
        String shipNode = yfcInEle.getChildElement(OMSConstants.EXTN_RESERVATION_DETAILS).getAttribute("ShipNode");
        YFCDocument getInventoryReservationInp = YFCDocument.createDocument("InventoryReservation");
        YFCElement getInventoryReservationInpEle = getInventoryReservationInp.getDocumentElement();
        getInventoryReservationInpEle.setAttribute("ReservationID", reservationID);
        getInventoryReservationInpEle.setAttribute("ShipNode", shipNode);
        Document getInventoryReservationTemp = GeneralUtils.convertToDocument(GET_INVENTORY_RESERVATION_LIST_TEMP);
        Document getInventoryReservationList =
            invokeAPI(env, OMSConstants.API_GET_INVENTORY_RESERVATION_LIST, getInventoryReservationInp.getDocument(), getInventoryReservationTemp);
        YFCElement getInventoryReservationListEle = YFCDocument.getDocumentFor(getInventoryReservationList)
            .getDocumentElement();
        YFCNodeList<YFCElement> inventoryReservation = getInventoryReservationListEle.getElementsByTagName("InventoryReservation");
        inventoryReservationKey = GeneralUtils.extractAttribute(getInventoryReservationList, "InventoryReservation/InventoryReservationKey");
        
        LOG.endTimer("TransactionDataUtils:getInventoryReservation");
        return getInventoryReservationList;
    }
    
    public void cancelReservation(YFSEnvironment env, Document getExtnReservationDetailsDoc, String inventoryReservationKey, String organisationCode) {
        LOG.beginTimer("TransactionDataUtils:cancelReservation");
        LOG.verbose("getExtnReservationDetailsDoc OutDoc: " + GeneralUtils.convertDocToString(getExtnReservationDetailsDoc));
        YFCDocument yfcInDoc = YFCDocument.getDocumentFor(getExtnReservationDetailsDoc);
        YFCElement yfcInEle = yfcInDoc.getDocumentElement();
        YFCElement extnReservationDetailsEle = yfcInEle.getChildElement(OMSConstants.EXTN_RESERVATION_DETAILS);
        String reservationID = extnReservationDetailsEle.getAttribute("ReservationID");
        String qtyToCancelled = extnReservationDetailsEle.getAttribute("ReservedQty");
        String shipNode = extnReservationDetailsEle.getAttribute("ShipNode");
        String itemID = extnReservationDetailsEle.getAttribute("ItemID");
        YFCDocument cancelReservationInp = YFCDocument.createDocument("InventoryReservation");
        YFCElement cancelReservationInpEle = cancelReservationInp.getDocumentElement();
        cancelReservationInpEle.setAttribute("ReservationID", reservationID);
        cancelReservationInpEle.setAttribute("InventoryReservationKey", inventoryReservationKey);
        cancelReservationInpEle.setAttribute("OrganizationCode", organisationCode);
        cancelReservationInpEle.setAttribute("QtyToBeCancelled", qtyToCancelled);
        cancelReservationInpEle.setAttribute("ShipNode", shipNode);
        cancelReservationInpEle.setAttribute("ItemID", itemID);
        LOG.verbose("cancelReservationInp " + GeneralUtils.convertDocToString(cancelReservationInp));
        
        Document cancelReservation = invokeAPI(env, OMSConstants.API_CANCEL_RESERVATION, cancelReservationInp.getDocument());
        LOG.verbose("cancelReservation " + GeneralUtils.convertDocToString(cancelReservation));
        LOG.endTimer("TransactionDataUtils:cancelReservation");
    }
    
    public Document getReservationDetails(YFSEnvironment env, String opRefKey, String rmaId, String reservationId, String reservationKey, String itemID) {
        LOG.beginTimer("TransactionDataUtils:getReservationDetails");
        Document getReservationDetails = null;
        Document getReservationDetailsInp = GeneralUtils
            .convertToDocument(String.format(GET_EXTN_RESERVATION_DETAILS_INPUT, opRefKey, rmaId, reservationId, reservationKey, itemID));
        LOG.verbose("GetReservation Input : " + GeneralUtils.convertDocToString(getReservationDetailsInp));
        getReservationDetails = invokeService(env, OMSConstants.SERVICE_GET_RESERVATION_DETAILS, getReservationDetailsInp);
        LOG.verbose("GetReservation Output : " + GeneralUtils.convertDocToString(getReservationDetails));
        LOG.endTimer("TransactionDataUtils:getReservationDetails");
        return getReservationDetails;
    }
    
    public void updateCancelledStatusInExtnReservationDetails(YFSEnvironment env, Document getExtnReservationDetailsDoc) {
        LOG.beginTimer("TransactionDataUtils:updateCancelledStatusInExtnReservationDetails");
        LOG.verbose("getExtnReservationDetailsDoc OutDoc: " + GeneralUtils.convertDocToString(getExtnReservationDetailsDoc));
        YFCDocument yfcInDoc = YFCDocument.getDocumentFor(getExtnReservationDetailsDoc);
        YFCElement yfcInEle = yfcInDoc.getDocumentElement();
        YFCElement extnReservationDetailsEle = yfcInEle.getChildElement(OMSConstants.EXTN_RESERVATION_DETAILS);
        String reservationKey = extnReservationDetailsEle.getAttribute(OMSConstants.RESERVATION_KEY);
        YFCDocument changeExtnReservationDetailsInp = YFCDocument.createDocument(OMSConstants.EXTN_RESERVATION_DETAILS);
        YFCElement changeExtnReservationDetailsInpEle = changeExtnReservationDetailsInp.getDocumentElement();
        changeExtnReservationDetailsInpEle.setAttribute(OMSConstants.RESERVATION_KEY, reservationKey);
        changeExtnReservationDetailsInpEle.setAttribute("Status", "CANCELLED");
        
        LOG.verbose("changeExtnReservationDetailsInp " + GeneralUtils.convertDocToString(changeExtnReservationDetailsInp));
        
        Document changeExtnReservationDetails = invokeService(env, OMSConstants.SERVICE_CHANGE_RESERVATION_DETAILS, changeExtnReservationDetailsInp.getDocument());
        LOG.verbose("changeExtnReservationDetails " + GeneralUtils.convertDocToString(changeExtnReservationDetails));
        LOG.endTimer("TransactionDataUtils:updateCancelledStatusInExtnReservationDetails");
    }
    //[CH-5151/CH-5152]Release Reservation for Exchange Orders <<STOP>>
    
    public Document invokeExternalService(YFSEnvironment env, Document inputDoc, String serviceName) {
        
        Document outDoc = invokeService(env, serviceName, inputDoc);
        return outDoc;
    }
    
    public Document invokeChangeOrderStatus(YFSEnvironment env, Document inputDoc) {
        
        Document outDoc = invokeAPI(env, OMSConstants.API_CHANGE_ORDER_STATUS, inputDoc);
        return outDoc;
    }
    
    public void invokeCreditNoteRequestService(YFSEnvironment env, Document inputDoc) {
        
        invokeService(env, OMSConstants.SERVICE_CREDIT_NOTE_REQUEST_TO_SAP, inputDoc);
    }
    
    public void invokeFE21CreditNoteRequestService(YFSEnvironment env, Document inputDoc) {
        invokeService(env, OMSConstants.SERVICE_FE21_CREDIT_NOTE_REQUEST_TO_SAP, inputDoc);
    }
    
    public void invokePFRLCreditNoteRequestService(YFSEnvironment env, Document inputDoc) {
        
        invokeService(env, OMSConstants.SERVICE_PFRL_CREDIT_NOTE_REQUEST_TO_SAP, inputDoc);
    }
    
    public void invokePEREDCreditNoteRequestService(YFSEnvironment env, Document inputDoc) {
        
        invokeService(env, OMSConstants.SERVICE_PERED_CREDIT_NOTE_REQUEST_TO_AXPOS, inputDoc);
    }
    
    public Document invokeChangeOrder(YFSEnvironment env, Document inputDoc) {
        
        Document outDoc = invokeAPI(env, OMSConstants.API_CHANGE_ORDER, inputDoc);
        return outDoc;
    }
    
    public Document invokeGetOrderLineList(YFSEnvironment env, Document inputDoc, Document outputTemplate) {
        
        Document outDoc = invokeAPI(env, "getOrderLineList", inputDoc, outputTemplate);
        return outDoc;
    }
    
    public Document invokeGetOrderHoldResolutionList(YFSEnvironment env, Document inputDoc) {
        
        Document outDoc = invokeAPI(env, "getOrderHoldResolutionList", inputDoc);
        return outDoc;
    }
    
    public Document invokeFlamingoService(YFSEnvironment env, Document inputDoc) {
        
        Document outDoc = invokeService(env, OMSConstants.SERVICE_RETURN_AWB_REQUEST_TO_FLAMINGO, inputDoc);
        return outDoc;
    }
    
    public Document getOrderListForLSP(YFSEnvironment env, String orderNo, String orderHeaderKey) {
        
        Document orderListInput = GeneralUtils
            .convertToDocument(String.format(GET_ORDER_LIST_INPUT_TEMPLATE, orderNo, orderHeaderKey));
        Document lspRequestOutputTemp = GeneralUtils.convertToDocument(LSP_REQUEST_OUTPUT_TEMPLATE);
        
        Document lspRequestOutputDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LIST, orderListInput,
            lspRequestOutputTemp);
        
        return lspRequestOutputDoc;
    }
    
    public Document getOrderList(YFSEnvironment env, String orderNo, String orderHeaderKey) {
        LOG.beginTimer("TransactionDataUtils:getOrderList");
        
        Document orderListOutputDoc = null;
        if ((!YFCCommon.isVoid(orderNo)) || (!YFCCommon.isVoid(orderHeaderKey))) {
            LOG.verbose("OrderHeader: " + orderHeaderKey + " orderNo: " + orderNo);
            Document orderListInput = GeneralUtils
                .convertToDocument(String.format(GET_ORDER_LIST_INPUT_TEMPLATE, orderNo, orderHeaderKey));
            LOG.verbose("orderListInput :" + GeneralUtils.convertDocToString(orderListInput));
            Document orderListOutputTemp = GeneralUtils.convertToDocument(GET_ORDR_LINE_LIST_OUT_TEMP);
            LOG.verbose("orderListOutputTemp :" + GeneralUtils.convertDocToString(orderListOutputTemp));
            orderListOutputDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LIST, orderListInput, orderListOutputTemp);
            LOG.verbose("orderListOutputDoc :" + GeneralUtils.convertDocToString(orderListOutputDoc));
        }
        
        LOG.endTimer("TransactionDataUtils:getOrderList");
        return orderListOutputDoc;
        
    }
    
    //[CH-4304] code changes for Cancellation Bug Fix <<START>>
    public Document getOrderDetails(YFSEnvironment env, String orderNo, String orderHeaderKey, String enterpriseCode, String documentType) {
        LOG.beginTimer("TransactionDataUtils:getOrderDetails");
        Document orderDetailsOutputDoc = null;
        if ((!YFCCommon.isVoid(orderNo)) || (!YFCCommon.isVoid(orderHeaderKey)) || (!YFCCommon.isVoid(enterpriseCode)) || (!YFCCommon.isVoid(documentType))) {
            LOG.verbose("OrderHeader: " + orderHeaderKey + " orderNo: " + orderNo + " enterpriseCode: " + enterpriseCode + " documentType: " + documentType);
            Document orderDetailsInput = GeneralUtils
                .convertToDocument(String.format(GET_ORDER_DETAILS_INPUT_TEMPLATE, orderNo, orderHeaderKey, enterpriseCode, documentType));
            LOG.verbose("orderDetailsInput :" + GeneralUtils.convertDocToString(orderDetailsInput));
            Document orderDetailsOutputTemp = GeneralUtils.convertToDocument(GET_ORDER_DETAILS_OUTPUT_TEMPLATE);
            LOG.verbose("orderDetailsOutputTemp :" + GeneralUtils.convertDocToString(orderDetailsOutputTemp));
            orderDetailsOutputDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_DETAILS, orderDetailsInput, orderDetailsOutputTemp);
            LOG.verbose("orderListOutputDoc :" + GeneralUtils.convertDocToString(orderDetailsOutputDoc));
        }
        
        LOG.endTimer("TransactionDataUtils:getOrderDetails");
        return orderDetailsOutputDoc;
    }
    //[CH-4304] code changes for Cancellation Bug Fix <<STOP>>
    
    public Document getOrderListForType(YFSEnvironment env, String orderNo, String orderHeaderKey, String docType) {
        LOG.beginTimer("TransactionDataUtils:getOrderList");
        Document orderListInput = GeneralUtils
            .convertToDocument(String.format(GET_ORDER_LIST_DOC_INPUT_TEMPLATE, orderNo, orderHeaderKey, docType));
        Document orderListOutputTemp = GeneralUtils.convertToDocument(GET_ORDER_LIST_OUTPUT_TEMPLATE);
        
        Document orderListOutputDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LIST, orderListInput,
            orderListOutputTemp);
        
        LOG.endTimer("TransactionDataUtils:getOrderList");
        return orderListOutputDoc;
    }
    
    public Document getOrderListForHold(YFSEnvironment env, String orderNo, String orderHeaderKey) {
        LOG.beginTimer("TransactionDataUtils:getOrderList");
        
        Document orderListInput = GeneralUtils
            .convertToDocument(String.format(GET_ORDER_LIST_INPUT_TEMPLATE, orderNo, orderHeaderKey));
        Document orderListOutputTemp = GeneralUtils.convertToDocument(GET_ORDER_LIST_OUTPUT_TEMPLATE);
        
        Document orderListOutputDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LIST, orderListInput,
            orderListOutputTemp);
        
        LOG.endTimer("TransactionDataUtils:getOrderList");
        return orderListOutputDoc;
    }
    
    public Document getOrderLineDetail(YFSEnvironment env, String orderLineKey) {
        LOG.beginTimer("TransactionDataUtils:getOrderLineDetail");
        Document orderLineInput = GeneralUtils.convertToDocument(String.format(GET_ORDER_LINE_INPUT_TEMPLATE, orderLineKey));
        Document orderLineOutputTemp = GeneralUtils.convertToDocument(GET_ORDER_LINE_OUTPUT_TEMPLATE);
        
        Document orderlineOutputDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LINE_DETAIL, orderLineInput,
            orderLineOutputTemp);
        
        LOG.endTimer("TransactionDataUtils:getOrderLineDetail");
        return orderlineOutputDoc;
    }
    
    public void registerProcessCompletion(YFSEnvironment env, Document criteria, String KeepTaskOpenFlag,
        String taskQKey) throws Exception {
        LOG.beginTimer("TransactionDataUtils:registerProcessCompletion");
        String availableDate = null;
        
        boolean keepTaskOpen = OMSConstants.YES_INDICATOR.equalsIgnoreCase(KeepTaskOpenFlag);
        
        int elapsedHourSetting = 0;
        int elapsedMinutesSetting = 0;
        
        if (keepTaskOpen) {
            
            String elapseHoursConfig = GeneralUtils.extractAttribute(criteria, ELAPSED_HOURS_XPATH);
            String elapseMinutesConfig = GeneralUtils.extractAttribute(criteria, ELAPSED_MINUTES_XPATH);
            
            elapsedHourSetting = GeneralUtils.convertToInt(elapseHoursConfig, 0);
            elapsedMinutesSetting = GeneralUtils.convertToInt(elapseMinutesConfig, 0);
            // calculate this based on some logic
            availableDate = GeneralUtils.getNextAvailableDate(new Date(), elapsedHourSetting, elapsedMinutesSetting);
        } else {
            // still not reached terminal status, calculate the next run date
            availableDate = GeneralUtils.getNextAvailableDate(new Date(), 0, 0); // just for closing the task q record
        }
        
        String processCompletionInputXML = String.format(PROCESS_COMPLETION_TEMPLATE, KeepTaskOpenFlag, availableDate,
            taskQKey);
        Document processCompletionInput = YFCDocument.parse(processCompletionInputXML).getDocument();
        
        LOG.verbose("Invoking registerProcessCompletion API.. "
            + YFCDocument.parse(processCompletionInputXML).toString());
        invokeAPI(env, OMSConstants.API_REGISTER_PROCESS_COMPLETION, processCompletionInput);
        
        LOG.endTimer("TransactionDataUtils:registerProcessCompletion");
    }
    
    //[CH-5316] code changes for ShipmentCancellation<<START>>
    public static final ArrayList<String> shipmentCancelAllowedStatusSet = new ArrayList<String>(Arrays.asList("1100", "1100.100", "1100.101", "1100.50", "1100.51", "1100.200",
        "1100.001"));
    //[CH-5316] code changes for ShipmentCancellation<<STOP>>
    
    public Document changeOrderStatusHeader(YFSEnvironment env, String orderHeaderKey, String transactionID) {
        // TODO Auto-generated method stub
        LOG.beginTimer("TransactionDataUtils:changeOrderHeader");
        String changeOrderStatusInXML = String.format(CHANGE_ORDER_STATUS_INPUT, orderHeaderKey, transactionID);
        Document changeOrderStatusInDoc = GeneralUtils.convertToDocument(changeOrderStatusInXML);
        YFCElement changeOrderStatusInEle = YFCDocument.getDocumentFor(changeOrderStatusInDoc).getDocumentElement();
        changeOrderStatusInEle.createChild("OrderLines");
        
        LOG.endTimer("TransactionDataUtils:changeOrderHeader");
        return changeOrderStatusInDoc;
    }
    
    public Document moveOrderStatus(YFSEnvironment env, Document orderDetailsOutDoc, Document changeOrderStatusInDoc, String baseDropStatus, String qcPassedDropStatus) {
        // TODO Auto-generated method stub
        LOG.beginTimer("TransactionDataUtils:moveStatusToAwaitingRefund");
        YFCElement orderDetailsInEle = YFCDocument.getDocumentFor(orderDetailsOutDoc).getDocumentElement();
        
        YFCElement changeOrderStatusLinesEle = YFCDocument.getDocumentFor(changeOrderStatusInDoc).getDocumentElement().getChildElement("OrderLines");
        
        YFCNodeList<YFCElement> orderLineNodeList = orderDetailsInEle.getElementsByTagName("OrderLine");
        for (YFCElement eachOrderLine : orderLineNodeList) {
            YFCElement changeEachOrderLineEle = changeOrderStatusLinesEle.createChild("OrderLine");
            
            String orderLineKey = eachOrderLine.getAttribute("OrderLineKey");
            String statusQty = GeneralUtils.extractAttribute(orderDetailsOutDoc, String.format(STATUS_QTY_XPATH,
                orderLineKey, qcPassedDropStatus));
            
            changeEachOrderLineEle.setAttribute("OrderLineKey", eachOrderLine.getAttribute("OrderLineKey"));
            changeEachOrderLineEle.setAttribute("Quantity", statusQty);
            changeEachOrderLineEle.setAttribute("BaseDropStatus", baseDropStatus);
        }
        
        LOG.verbose("Input to ChangeOrderStatus moveOrderStatus : " + GeneralUtils.convertDocToString(changeOrderStatusInDoc));
        
        //Node removableOrderLineNode = GeneralUtils.extractNode(changeOrderStatusInDoc, "OrderStatusChange/OrderLines/OrderLine[@Quantity='0' or @Quantity='0.00']");
        //removableOrderLineNode.getParentNode().removeChild(removableOrderLineNode);
        NodeList invalidQtyList = GeneralUtils.extractNodes(changeOrderStatusInDoc, "OrderStatusChange/OrderLines/OrderLine[@Quantity='0' or @Quantity='0.00']");
        for (int i = 0; i < invalidQtyList.getLength(); i++) {
            
            Node eachNode = invalidQtyList.item(i);
            eachNode.getParentNode().removeChild(eachNode);
        }
        
        Document changeOrderStatusOutDoc = invokeAPI(env, OMSConstants.API_CHANGE_ORDER_STATUS, changeOrderStatusInDoc);
        
        LOG.endTimer("TransactionDataUtils:moveStatusToAwaitingRefund");
        
        return changeOrderStatusOutDoc;
    }
    
    public void formManageInventoryNodeControlInput(YFSEnvironment env, String enterpriseCode, String shipNode,
        String itemID) {
        
        LOG.beginTimer("TransactionDataUtils:formManageInventoryNodeControlInput");
        //code changes for Dirty node to be removed on SAP Inventory push (for 9999 days) [CH-4172]<<START>>
        String getCommonCodeListInputStr = String.format(COMMON_CODE_INPUT, enterpriseCode, DIRTY_NODE_FILL_DATE, "");
        Document getCommonCodeListOutDoc = invokeAPI(env, OMSConstants.API_GET_COMMON_CODE_LIST,
            GeneralUtils.convertToDocument(getCommonCodeListInputStr),
            GeneralUtils.convertToDocument(COMMON_CODE_OUTPUT));
        
        int dirtyNodeFillDays = Integer.parseInt(GeneralUtils.extractAttribute(getCommonCodeListOutDoc, "/CommonCodeList/CommonCode[@CodeValue='" + NoOfDays
            + "']/@CodeShortDescription"));
        int dirtyNodeFillHours = Integer.parseInt(GeneralUtils.extractAttribute(getCommonCodeListOutDoc, "/CommonCodeList/CommonCode[@CodeValue='" + NoOfHours
            + "']/@CodeShortDescription"));
        
        LOG.verbose("dirtyNodeFillDays : " + dirtyNodeFillDays);
        LOG.verbose("dirtyNodeFillHours : " + dirtyNodeFillHours);
        String invPictureCorrectDate = GeneralUtils.getNextAvailableDateFromDays(new Date(), dirtyNodeFillDays,
            dirtyNodeFillHours);
        //code changes for Dirty node to be removed on SAP Inventory push (or 9999 days) [CH-4172]<<STOP>>
        LOG.verbose("Current Date : " + new Date() + " Inventory Picture Incorrect Till Date : " + invPictureCorrectDate);
        
        String invNodeControlInput = String.format(INV_NODE_CONTROL_INPUT, enterpriseCode, invPictureCorrectDate,
            itemID, shipNode);
        
        Document invNodeControlInputDoc = GeneralUtils.convertToDocument(invNodeControlInput);
        LOG.verbose("Input to ManageInventoryNodeControl API : " + invNodeControlInput);
        Document invNodeControlOutputDoc = null;
        //[CH-3130] SF/NP Message consumption issue from MPOS
        int retryCount = 0;
        int maxRetries = 2;
        int waitTimeMillis = 2000; // 2 seconds
        
        while (retryCount < maxRetries) {
            try {
                invNodeControlOutputDoc = invokeAPI(env, OMSConstants.API_MANAGE_INV_NODE_CONTROL, invNodeControlInputDoc);
                break; // success, exit loop
            } catch (Exception e) {
                LOG.verbose("An exception occurred while calling manageInventoryNodeControl API: " + e.getMessage());
                retryCount++;
                if (retryCount < maxRetries) {
                    LOG.verbose("Retrying in " + (waitTimeMillis / 1000) + " seconds...");
                    try {
                        Thread.sleep(waitTimeMillis);
                    } catch (InterruptedException ex) {
                        throw new RuntimeException(ex);
                    }
                } else {
                    LOG.verbose("Max retries exceeded.");
                    throw e;
                }
            }
        }
        
        LOG.verbose("Output of ManageInventoryNodeControl API : "
            + GeneralUtils.convertDocToString(invNodeControlOutputDoc));
        
        LOG.endTimer("TransactionDataUtils:formManageInventoryNodeControlInput");
    }
    
    public Document getShipmentListForOrders(YFSEnvironment env, String shipmentNo) {
        LOG.beginTimer("TransactionDataUtils:getShipmentList");
        
        String shipmentListInXML = String.format(GET_SHIPMENT_LIST_INPUT, shipmentNo);
        Document shipmentListInDoc = GeneralUtils.convertToDocument(shipmentListInXML);
        Document shipmentListOutTemp = GeneralUtils.convertToDocument(GET_SHIPMENT_LIST_OUTPUT_TEMPLATE);
        Document shipmentListOutDoc = invokeAPI(env, OMSConstants.API_GET_SHIPMENT_LIST, shipmentListInDoc, shipmentListOutTemp);
        
        LOG.endTimer("TransactionDataUtils:getShipmentList");
        return shipmentListOutDoc;
    }
    
    public YFCDocument getShipmentForOrderInStr(YFSEnvironment env, String ohk, String olk) {
        String getShipmentForOrderInStr = String.format(GET_SHIPMENT_FOR_ORDER, ohk);
        YFCDocument getShipmentForOrderIn = YFCDocument.getDocumentFor(getShipmentForOrderInStr);
        YFCDocument getShipmentForOrderOutTemp = YFCDocument.getDocumentFor(GET_SHIPMENT_FOR_ORDER_TEMP);
        YFCDocument outDoc = invokeAPI(env, "getShipmentListForOrder", false, getShipmentForOrderIn,
            getShipmentForOrderOutTemp);
        return outDoc;
    }
    
    public YFCDocument getShipmentListForOrder(YFSEnvironment env, String ohk, String olk) {
        LOG.beginTimer("TransactionDataUtils:getShipmentListForOrder");
        YFCDocument getShipmentForOrderInStr = YFCDocument.getDocumentFor(String.format(GET_SHIPMENT_FOR_ORDER, ohk, olk));
        YFCDocument getShipmentForOrderTemp = YFCDocument.getDocumentFor(GET_SHIPMENTLIST_FOR_ORDER_TEMP);
        YFCDocument outDoc = invokeAPI(env, "getShipmentListForOrder", false, getShipmentForOrderInStr,
            getShipmentForOrderTemp);
        
        LOG.endTimer("TransactionDataUtils:getShipmentListForOrder");
        return outDoc;
    }
    
    public YFCDocument getShipNodeList(YFSEnvironment env, String shipNode) {
        LOG.beginTimer("TransactionDataUtils:getShipNodeList");
        
        String getShipNodeListInStr = String.format(GET_SHIPMENT_NODE_LIST, shipNode);
        YFCDocument getShipNodeListIn = YFCDocument.getDocumentFor(getShipNodeListInStr);
        YFCDocument getShipNodeListTemp = YFCDocument.getDocumentFor(GET_SHIPMENT_NODE_LIST_TEMP);
        YFCDocument outDoc = invokeAPI(env, OMSConstants.API_GET_SHIP_NODE_LIST, getShipNodeListIn,
            getShipNodeListTemp);
        
        LOG.endTimer("TransactionDataUtils:getShipNodeList");
        return outDoc;
    }
    
    //code changes for Return created for wrong shipment in case of Single EAN multiple Qty case <<CH-3342>>
    public Document getShipmentList(YFSEnvironment env, String shipmentNo, String salesOrderNo) {
        LOG.beginTimer("TransactionDataUtils:getShipmentList");
        
        String shipmentListInXML = String.format(GET_SHIPMENT_FOR_SHIPMENT_ORDER, shipmentNo, salesOrderNo);
        Document shipmentListInDoc = GeneralUtils.convertToDocument(shipmentListInXML);
        Document shipmentListOutTemp = GeneralUtils.convertToDocument(GET_SHIPMENT_LIST_ORDER_OUTPUT_TEMPLATE);
        Document shipmentListOutDoc = invokeAPI(env, OMSConstants.API_GET_SHIPMENT_LIST, shipmentListInDoc, shipmentListOutTemp);
        
        LOG.endTimer("TransactionDataUtils:getShipmentList");
        return shipmentListOutDoc;
    }
    //code changes for Return created for wrong shipment in case of Single EAN multiple Qty case <<CH-3342>>
    
    public Document getWOHoldResolve(YFSEnvironment env, Document manageTaskQDoc) {
        LOG.beginTimer("TransactionDataUtils:getWOHoldResolve");
        Document getOrdListOutDoc = invokeAPI(env, OMSConstants.API_MANAGE_TASK_QUEUE, manageTaskQDoc);
        LOG.endTimer("TransactionDataUtils:getWOHoldResolve");
        return null;
    }
    
    public Document getSalesOrderNo(YFSEnvironment env, Document getOrdListInDoc) {
        LOG.beginTimer("TransactionDataUtils:getSalesOrderNo");
        Document getOrdListOutDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LIST, getOrdListInDoc,
            YFCDocument.getDocumentFor(OMSConstants.GET_ORDER_LIST_WO_OUT_TEMP).getDocument());
        LOG.endTimer("TransactionDataUtils:getSalesOrderNo");
        return getOrdListOutDoc;
    }
    
    public Document getHoldList(YFSEnvironment env, Document getOrderListInputDoc) {
        LOG.beginTimer("TransactionDataUtils:getHoldList");
        Document getOrdListOutDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LIST, getOrderListInputDoc,
            YFCDocument.getDocumentFor(OMSConstants.GET_ORDER_LIST_OUT_TEMP).getDocument());
        LOG.endTimer("TransactionDataUtils:getHoldList");
        return getOrdListOutDoc;
    }
    
    public Document resolveWOPaymentHold(YFSEnvironment env, Document changeOrderDoc) {
        LOG.beginTimer("TransactionDataUtils:resolveWOPaymentHold");
        Document changeDoc = invokeAPI(env, OMSConstants.API_CHANGE_ORDER, changeOrderDoc);
        LOG.endTimer("TransactionDataUtils:resolveWOPaymentHold");
        return null;
    }
    
    public Document invokeService(YFSEnvironment env, String serviceName, Document inputDocument) {
        return invokeAPI(env, serviceName, true, inputDocument, null);
    }
    
    //[CH-8501] PFRL Audit addition for SAP Inventory call
    public Document invokeAwaitingReleaseService(YFSEnvironment env, String serviceName, Document inputDocument) {
        LOG.beginTimer("TransactionDataUtils:invokeAwaitingReleaseService");
        Document insertInMPILIntegrationAuditSyncOutDoc = invokeAPI(env, serviceName, true, inputDocument, null);
        LOG.endTimer("TransactionDataUtils:invokeAwaitingReleaseService");
        return insertInMPILIntegrationAuditSyncOutDoc;
    }
    
    public Document getOrderList(YFSEnvironment env, String orderHeaderKey) {
        LOG.beginTimer("TransactionDataUtils:getOrderList");
        Document orderListInput = GeneralUtils.convertToDocument(String.format(GET_ORDER_LIST_INPUT_TEMPLATE_OHK,
            orderHeaderKey));
        Document orderListOutputTemp = GeneralUtils.convertToDocument(GET_ORDER_LIST_OUTPUT_TEMPLATE);
        
        Document orderListOutputDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LIST, orderListInput,
            orderListOutputTemp);
        
        LOG.endTimer("TransactionDataUtils:getOrderList");
        return orderListOutputDoc;
    }
    
    public Document getDistributionRuleList(YFSEnvironment env, Document getDistributionRuleListInput) {
        LOG.beginTimer("TransactionDataUtils:getHoldList");
        Document getDistributionRuleListOutDoc = invokeAPI(env, OMSConstants.API_GET_DISTRIBUTION_RULE_LIST, getDistributionRuleListInput,
            YFCDocument.getDocumentFor(OMSConstants.GET_DISTRIBUTION_RULE_LIST_OUTPUT).getDocument());
        LOG.endTimer("TransactionDataUtils:getHoldList");
        return getDistributionRuleListOutDoc;
    }
    
    public Document getShipmentLineListDocType(YFSEnvironment env, String derivedFromOrderLineKey) {
        LOG.beginTimer("TransactionDataUtils:getShipmentLineListDocType");
        Document shipmentLineListIP = GeneralUtils.convertToDocument(String.format(GET_SHIPMENT_LINE_LIST_INPUT, derivedFromOrderLineKey));
        Document shipmentLineListOutDoc = invokeAPI(env, "getShipmentLineList", shipmentLineListIP, GeneralUtils.convertToDocument(GET_SHIPMENT_LINE_LIST_OUTPUT_TEMPLATE));
        LOG.endTimer("TransactionDataUtils:getShipmentLineListDocType");
        return shipmentLineListOutDoc;
    }
    
    //CH-9571 Mapping the return node in return release if any return creation request received null/blank shipnode
    public String returnNode(YFSEnvironment env, String shipNode, String enterprise) {
        Document getOrgListInStr = String.format(GET_ORG_LIST_INPUT, shipNode, enterprise);
        Document getOrgListInDoc = GeneralUtils.convertToDocument(getOrgListInStr);
        Document getOrgListOutTemp = GeneralUtils.convertToDocument(GET_ORG_LIST_OUT_TEMPLATE);
        Document getOrgListOutDoc = invokeAPI(env, OMSConstants.API_GET_ORGANIZATION_LIST, getOrgListInDoc, getOrgListOutTemp);
        YFCElement getOrgListEle = YFCDocument.getDocumentFor(getOrgListOutDoc).getDocumentElement();
        String returnNode = "";
        if (!YFCCommon.isVoid(getOrgListEle)) {
            returnNode = GeneralUtils.extractAttribute(getOrgListOutDoc, "/OrganizationList/Organization/Extn/@ReturnLocation");
        }
        
        return returnNode;
    }
    
    public boolean checkD365Node(YFSEnvironment env, String shipNode, String enterprise) {
        
        String getOrgListInStr = String.format(GET_ORG_LIST_INPUT, shipNode, enterprise);
        Document getOrgListInDoc = GeneralUtils.convertToDocument(getOrgListInStr);
        Document getOrgListOutTemp = GeneralUtils.convertToDocument(GET_ORG_LIST_OUT_TEMPLATE);
        Document getOrgListOutDoc = invokeAPI(env, OMSConstants.API_GET_ORGANIZATION_LIST, getOrgListInDoc, getOrgListOutTemp);
        YFCElement getOrgListEle = YFCDocument.getDocumentFor(getOrgListOutDoc).getDocumentElement();
        boolean isD365Node = false;
        if (!YFCCommon.isVoid(getOrgListEle)) {
            
            String checkD365Node = GeneralUtils.extractAttribute(getOrgListOutDoc, "/OrganizationList/Organization/Extn/@IsD365Node");
            if ("Y".equalsIgnoreCase(checkD365Node)) {
                isD365Node = true;
            }
        }
        
        return isD365Node;
    }
    
    public boolean getRestrictRmaCreationVendorId(YFSEnvironment env, String entPriceCode, String commonCodeValue) {
        LOG.info("getRestrictRmaCreationVendorId----:: VendorID:: " + commonCodeValue);
        
        // Dropship new Vendor onboarding process to be configurable along with first
        // cry onboarding[CH-4256]
        String getCommonCodeListInputStr = String.format(GET_COMMON_CODE_ORGANISATION_CODE_INPUT, entPriceCode,
            RESTRICT_RMA_CREATION_VENDOR, commonCodeValue);
        Document getCommonCodeListOutDoc = invokeAPI(env, OMSConstants.API_GET_COMMON_CODE_LIST,
            GeneralUtils.convertToDocument(getCommonCodeListInputStr),
            GeneralUtils.convertToDocument(GET_COMMON_CODE_ORGANISATION_CODE_OUTPUT));
        String vendorId = GeneralUtils.extractAttribute(getCommonCodeListOutDoc,
            "/CommonCodeList/CommonCode/@CodeValue");
        
        boolean isValidVendorId = false;
        if (GeneralUtils.isValidString(vendorId)) {
            isValidVendorId = true;
        }
        
        LOG.info("getRestrictRmaCreationVendorId---- isvalidVendorId:: " + isValidVendorId);
        return isValidVendorId;
    }
    
    //CH-8761/CH-8764 If return node is store, send all returns to MPOS queues for configurable brands <<START>>
    public boolean doesQueueRoutingDoneForStoreMode(YFSEnvironment env, String entPriceCode, String commonCodeValue) {
        LOG.endTimer("TransactionDataUtils:doesQueueRoutingDoneForStoreMode");
        LOG.info("doesQueueRoutingDoneForStoreMode----:: brandName:: " + commonCodeValue);
        String getCommonCodeListInputStr = String.format(GET_COMMON_CODE_ORGANISATION_CODE_INPUT, entPriceCode,
            RETURN_TO_STORE, commonCodeValue);
        Document getCommonCodeListOutDoc = invokeAPI(env, OMSConstants.API_GET_COMMON_CODE_LIST,
            GeneralUtils.convertToDocument(getCommonCodeListInputStr),
            GeneralUtils.convertToDocument(GET_COMMON_CODE_ORGANISATION_CODE_OUTPUT));
        String brandName = GeneralUtils.extractAttribute(getCommonCodeListOutDoc,
            "/CommonCodeList/CommonCode/@CodeValue");
        
        boolean isValidBrand = false;
        if (GeneralUtils.isValidString(brandName)) {
            isValidBrand = true;
        }
        
        LOG.info("doesQueueRoutingDoneForStoreMode----:: isBrandName:: " + isValidBrand);
        LOG.endTimer("TransactionDataUtils:doesQueueRoutingDoneForStoreMode");
        return isValidBrand;
    }
    
    //CH-8761/CH-8764 If return node is store, send all returns to MPOS queues for configurable brands <<STOP>>
    //CH-8761/CH-8764 If return node is missing in return create xml, fetch the value from default nodes of RVP or RTO from extn_return_details <<START>>
    public boolean doesPickReturnNodeFromTable(YFSEnvironment env, String entPriceCode, String commonCodeValue) {
        LOG.endTimer("TransactionDataUtils:doesPickReturnNodeFromTable");
        LOG.info("doesPickReturnNodeFromTable----:: brandName:: " + commonCodeValue);
        String getCommonCodeListInputStr = String.format(GET_COMMON_CODE_ORGANISATION_CODE_INPUT, entPriceCode,
            RET_NODE_FROM_TABLE, commonCodeValue);
        Document getCommonCodeListOutDoc = invokeAPI(env, OMSConstants.API_GET_COMMON_CODE_LIST,
            GeneralUtils.convertToDocument(getCommonCodeListInputStr),
            GeneralUtils.convertToDocument(GET_COMMON_CODE_ORGANISATION_CODE_OUTPUT));
        String brandName = GeneralUtils.extractAttribute(getCommonCodeListOutDoc,
            "/CommonCodeList/CommonCode/@CodeValue");
        
        boolean isValidBrand = false;
        if (GeneralUtils.isValidString(brandName)) {
            isValidBrand = true;
        }
        
        LOG.info("doesPickReturnNodeFromTable----:: isBrandName:: " + isValidBrand);
        LOG.endTimer("TransactionDataUtils:doesPickReturnNodeFromTable");
        return isValidBrand;
    }
    
    public String getRvpNode(YFSEnvironment env, String entCode, String shipNodeSO) {
        LOG.beginTimer("TransactionDataUtils:getRvpNode");
        Document getExtnReturnNodeDetails = null;
        Document getExtnReturnNodeDetailsInp = GeneralUtils
            .convertToDocument(String.format(GET_EXTN_NODE_DETAILS_INPUT, entCode, shipNodeSO));
        LOG.verbose("getExtnReturnNodeDetails Input : " + GeneralUtils.convertDocToString(getExtnReturnNodeDetailsInp));
        
        getExtnReturnNodeDetails = invokeService(env, OMSConstants.SERVICE_GET_RETURN_NODE_DETAILS, getExtnReturnNodeDetailsInp);
        LOG.verbose("getExtnReturnNodeDetails Output : " + GeneralUtils.convertDocToString(getExtnReturnNodeDetails));
        String rvpNode = GeneralUtils.extractAttribute(getExtnReturnNodeDetails, "/ReturnNodeDetailsList/ReturnNodeDetails/@RvpNode");
        LOG.verbose("rvpNode : " + rvpNode);
        LOG.endTimer("TransactionDataUtils:getRvpNode");
        return rvpNode;
    }
    
    public String getRtoNode(YFSEnvironment env, String entCode, String shipNodeSO) {
        LOG.beginTimer("TransactionDataUtils:getRtoNode");
        Document getExtnReturnNodeDetails = null;
        Document getExtnReturnNodeDetailsInp = GeneralUtils
            .convertToDocument(String.format(GET_EXTN_NODE_DETAILS_INPUT, entCode, shipNodeSO));
        LOG.verbose("getExtnReturnNodeDetails Input : " + GeneralUtils.convertDocToString(getExtnReturnNodeDetailsInp));
        
        getExtnReturnNodeDetails = invokeService(env, OMSConstants.SERVICE_GET_RETURN_NODE_DETAILS, getExtnReturnNodeDetailsInp);
        LOG.verbose("getExtnReturnNodeDetails Output : " + GeneralUtils.convertDocToString(getExtnReturnNodeDetails));
        String rtoNode = GeneralUtils.extractAttribute(getExtnReturnNodeDetails, "/ReturnNodeDetailsList/ReturnNodeDetails/@RtoNode");
        LOG.verbose("rtoNode : " + rtoNode);
        LOG.endTimer("TransactionDataUtils:getRtoNode");
        return rtoNode;
    }
    
    //CH-8761/CH-8764 If return node is missing in return create xml, fetch the value from default nodes of RVP or RTO from extn_return_details <<STOP>>
    //Dropship new Vendor onboarding process to be configurable along with first cry onboarding[CH-4256]
    public boolean getUpdateShipnodeNullVendorId(YFSEnvironment env, String entPriceCode,
        String codeType, String commonCodeValue) {
        LOG.info("getUpdateShipnodeNullVendorId----:: VendorID:: " + commonCodeValue);
        String getCommonCodeListInputStr = String
            .format(GET_COMMON_CODE_ORGANISATION_CODE_INPUT, entPriceCode, codeType, commonCodeValue);
        Document getCommonCodeListOutDoc = invokeAPI(env, OMSConstants.API_GET_COMMON_CODE_LIST,
            GeneralUtils.convertToDocument(getCommonCodeListInputStr),
            GeneralUtils.convertToDocument(GET_COMMON_CODE_ORGANISATION_CODE_OUTPUT));
        String vendorId = GeneralUtils.extractAttribute(getCommonCodeListOutDoc,
            "/CommonCodeList/CommonCode/@CodeValue");
        
        boolean isValidVendorId = false;
        if (GeneralUtils.isValidString(vendorId)) {
            isValidVendorId = true;
        }
        
        LOG.info("getUpdateShipnodeNullVendorId----:: updateNullShipnode:: " + isValidVendorId);
        return isValidVendorId;
    }
    
    public String getNPickAndShortPickCancellationDate(YFSEnvironment env, String entPriceCode) {
        LOG.beginTimer("getNPickAndShortPickCancellationDate----:: entPriceCode:: " + entPriceCode);
        
        // Dropship new Vendor onboarding process to be configurable along with first
        // cry onboarding[CH-4256]
        String getCommonCodeListInputStr = String.format(GET_COMMON_CODE_ORGANISATION_CODE_INPUT, entPriceCode,
            SF_NP_CANCEL_DATE, "");
        Document getCommonCodeListOutDoc = invokeAPI(env, OMSConstants.API_GET_COMMON_CODE_LIST,
            GeneralUtils.convertToDocument(getCommonCodeListInputStr),
            // cry onboarding[CH-4256]
            GeneralUtils.convertToDocument(GET_COMMON_CODE_ORGANISATION_CODE_OUTPUT));
        String cancellDate = GeneralUtils.extractAttribute(getCommonCodeListOutDoc,
            "/CommonCodeList/CommonCode/@CodeValue");
        
        LOG.endTimer("getNPickAndShortPickCancellationDate----:: cancellDate:: " + cancellDate);
        return cancellDate;
    }
    
    //[CH-7167 CH-7168] Adding EntOrg in all the interfaces <<START>>
    public String getEntOrgFromVendorId(YFSEnvironment env, String enterpriseCode, String vendorID) {
        LOG.beginTimer("getEntOrgFromVendorId: Begin");
        MasterDataAPIUtils masterDataAPIUtils = new MasterDataAPIUtils();
        Document commonCodeDoc = masterDataAPIUtils.getCommonCodeByCodeValue(env, "DEFAULT", "VENDOR_ENT_ORG_MAP",
            vendorID);
        String entOrg = GeneralUtils.extractAttribute(commonCodeDoc,
            "/CommonCodeList/CommonCode/@CodeShortDescription");
        if (!GeneralUtils.isValidString(entOrg)) {
            entOrg = enterpriseCode;
        }
        
        LOG.endTimer("getEntOrgFromVendorId: End");
        return entOrg;
    }
    
    //[CH-7167 CH-7168] Adding EntOrg in all the interfaces <<STOP>>
    public boolean checkCancelOrderDate(YFSEnvironment env, String orderDate, String entCode) throws ParseException {
        LOG.beginTimer("checkCancelOrderDate");
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        String todayDate = new SimpleDateFormat("yyyy-MM-dd").format(Calendar.getInstance().getTime());
        LOG.info("orderDate----:: " + orderDate);
        LOG.info("todayDate----:: " + todayDate);
        
        Date date1 = format.parse(orderDate);
        Date date2 = format.parse(todayDate);
        long diff = date2.getTime() - date1.getTime();
        float days = (diff / (1000 * 60 * 60 * 24));
        LOG.info("Days : " + days);
        
        String cancellDate = getNPickAndShortPickCancellationDate(env, entCode);
        LOG.info("cancelDate : " + cancellDate);
        if (days > Integer.parseInt(cancellDate)) {
            return true;
        }
        
        LOG.endTimer("checkCancelOrderDate");
        return false;
    }
    
    //[CH-7500] changed for AutoCancel on Awaiting Release Changes
    public String getBackOrderedCancellationDate(YFSEnvironment env, String entPriceCode, String commonCode) {
        LOG.beginTimer("getBackOrderedCancellationDate----:: entPriceCode:: " + entPriceCode);
        String getCommonCodeListInputStr = String.format(COMMON_CODE_INPUT, entPriceCode, commonCode, "");
        Document getCommonCodeListOutDoc = invokeAPI(env, OMSConstants.API_GET_COMMON_CODE_LIST,
            GeneralUtils.convertToDocument(getCommonCodeListInputStr),
            GeneralUtils.convertToDocument(COMMON_CODE_OUTPUT));
        String cancellDate = GeneralUtils.extractAttribute(getCommonCodeListOutDoc,
            "/CommonCodeList/CommonCode/@CodeValue");
        
        LOG.endTimer("getCancellationDate----: cancellDate:" + cancellDate);
        return cancelDate;
    }
    
    //[CH-7500] AutoCancel on Awaiting Release Changes
    public boolean checkCancelOrderDateForStuckOrders(YFSEnvironment env, String orderDate, String entCode, String commonCode)
        throws ParseException {
        LOG.beginTimer("checkCancelOrderDateForStuckOrders");
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        String todayDate = new SimpleDateFormat("yyyy-MM-dd").format(Calendar.getInstance().getTime());
        
        LOG.info("orderDate----:: " + orderDate);
        LOG.info("todayDate----:: " + todayDate);
        
        Date date1 = format.parse(orderDate);
        Date date2 = format.parse(todayDate);
        long diff = date2.getTime() - date1.getTime();
        float days = (diff / (1000 * 60 * 60 * 24));
        LOG.info("Days --:: " + days);
        //[CH-7500] AutoCancel on Awaiting Release Changes
        String cancellDate = getCancellationDate(env, entCode, commonCode);
        LOG.info("cancelDate --:: " + cancellDate);
        if (days > Integer.parseInt(cancellDate)) {
            return true;
        }
        
        LOG.endTimer("checkCancelOrderDateForStuckOrders");
        return false;
    }
    
    //changes of Return creation for purged data [CH-3035] <<START>>
    public Document getCompleteOrderDetails(YFSEnvironment env, String orderNo, String entCode) {
        LOG.beginTimer("getCompleteOrderDetails");
        YFCDocument getCompleteOrderDetailsInDoc = YFCDocument.createDocument("Order");
        getCompleteOrderDetailsInDoc.getDocumentElement().setAttribute("OrderNo", orderNo);
        getCompleteOrderDetailsInDoc.getDocumentElement().setAttribute("EnterpriseCode", entCode);
        Document getCompleteOrderDetailsOutDoc = invokeAPI(env, "getCompleteOrderDetails",
            getCompleteOrderDetailsInDoc.getDocument(),
            GeneralUtils.convertToDocument(GET_COMPLETE_ORDER_DETAIL_OUT_TEMP));
        LOG.endTimer("getCompleteOrderDetails");
        return getCompleteOrderDetailsOutDoc;
    }
    
    //changes of Return creation for purged data [CH-3035] <<STOP>>
    //[CH-3272/CH-3269] On boarding of Jaypore - Domestic Flow
    public Document getOrderLineStatusListDoc(YFSEnvironment env, String enterpriseCode, String orderHeaderKey, String orderLineKey) {
        
        Document getOrderLineStatusListInput = GeneralUtils.convertToDocument(String.format(GET_ORDER_LINE_STATUS_LIST_INPUT_TEMPLATE, documentType, enterpriseCode,
            orderHeaderKey, orderLineKey));
        Document getOrderLineStatusListTemp = GeneralUtils.convertToDocument(GET_ORDER_LINE_STATUS_LIST_OUTPUT_TEMPLATE);
        
        Document getOrderLineStatusListDoc = invokeAPI(env, "getOrderLineStatusList", getOrderLineStatusListInput,
            getOrderLineStatusListTemp);
        
        LOG.endTimer("getOrderLineStatusList");
        return getOrderLineStatusListDoc;
    }
    
    //[CH-3272/CH-3269] On boarding of Jaypore - Domestic Flow
    public Document setHopsCount(YFSEnvironment env, Document getShipmentListOutDoc, String orderNo,
        String enterPriceCode, String docType, int hopsCountInt, Document changeOrderInDoc, String orderZone,
        YFCElement inEle, String status) {
        LOG.beginTimer("SOUpdatesProcessAPI : setHopsCount");
        LOG.verbose("Input Document for setHopsCount " + YFCDocument.getDocumentFor(getShipmentListOutDoc));
        LOG.beginTimer("SOUpdatesProcessAPI : setHopsCount");
        
        YFCElement getShipmentListOutEle = YFCDocument.getDocumentFor(getShipmentListOutDoc).getDocumentElement();
        
        Document getOrderListOutTemplate = GeneralUtils.convertToDocument(GET_ORDER_LIST_OUT_TEMP);
        String getOrderDetailsInDocAsText = String.format(GET_ORDER_LIST_IN_STR, orderNo, enterPriceCode);
        Document getOrderDetailsInDoc = invokeAPI(env, OMSConstants.API_GET_ORDER_LIST,
            GeneralUtils.convertToDocument(getOrderDetailsInDocAsText), getOrderListOutTemplate);
        YFCElement orderDetailsOutEle = YFCDocument.getDocumentFor(getOrderDetailsInDoc).getDocumentElement();
        YFCElement eleOrder = orderDetailsOutEle.getChildElement(OMSConstants.ORDER);
        YFCNodeList<YFCElement> orderLineOutList = eleOrder.getElementsByTagName(OMSConstants.ORDER_LINE);
        
        if (YFCCommon.isVoid(changeOrderInDoc)) {
            changeOrderInDoc = GeneralUtils.convertToDocument(
                String.format(REMOVE_SHIPNODE_IN_ORDER_STR, orderNo, enterPriceCode, docType));
        }
        
        //[CH-4723] adding logic for Orderline sourcing control should not be created for NE/SP messages
        LOG.verbose("setHopsCount : changeOrderInDoc Start " + YFCDocument.getDocumentFor(changeOrderInDoc));
        YFCElement changeOrderInEle = YFCDocument.getDocumentFor(changeOrderInDoc).getDocumentElement()
            .getChildElement("OrderLines");
        
        changeOrderInDoc.getDocumentElement().setAttribute("ModificationReasonCode", "Stock not available");
        YFCDocument.getDocumentFor(changeOrderInDoc).getDocumentElement().setAttribute("ModificationReasonCode",
            "Stock not available");
        YFCNodeList<YFCElement> orderLineList = null;
        env.setTxnObject("ModificationReasonCode", "WillPick/ShortPick - StockOut");
        if (orderLinesEle.hasChildNodes()) {
            orderLineList = orderLinesEle.getElementsByTagName("OrderLine");
        }
        
        String dgbRuleId = "";
        if (!YFCCommon.isVoid(orderZone)) {
            
            PFRLStoreUpdateProcessAPI updateObj = new PFRLStoreUpdateProcessAPI();
            dgbRuleId = updateObj.getDgbZone(env, orderZone);
        }
        
        YFCNodeList<YFCElement> shipmentLineInList = inEle.getElementsByTagName("ShipmentLine");
        
        YFCNodeList<YFCElement> shipmentLineListOutEle = getShipmentListOutEle.getElementsByTagName("ShipmentLine");
        
        for (YFCElement eachShipmentLine : shipmentLineListOutEle) {
            
            String orderLineKey = eachShipmentLine.getAttribute("OrderLineKey");
            YFCElement eachOrderLineEle = eachShipmentLine.getChildElement("OrderLine");
            String shipmentLineNo = eachShipmentLine.getAttribute("ShipmentLineNo");
            double shipmentOrderedQty = GeneralUtils.convertToDouble(eachShipmentLine.getAttribute("Quantity"), 0);
            GeneralUtils.extractNode(orderDetailsOutDoc, dgRuleId);
            LOG.verbose("shipmentOrderedQty ::: " + shipmentOrderedQty);
            
            YFCElement orderLineEle = null;
            
            double origOrdQty = 0;
            for (YFCElement orderLine : orderLineOutList) {
                if (orderLineKey.equalsIgnoreCase(orderLine.getAttribute(OMSConstants.ORDER_LINE_KEY))) {
                    origOrdQty = GeneralUtils.convertToDouble(orderLine.getAttribute("OrderedQty"), 0);
                    break;
                }
            }
            LOG.verbose("order line Quantity :::: " + origOrdQty);
            for (YFCElement eachInShipmentLine : shipmentLineInList) {
                
                String shipmentLineNoIn = eachInShipmentLine.getAttribute("ShipmentLineNo");
                if (shipmentLineNo.equalsIgnoreCase(shipmentLineNoIn)) {
                    double orderedQty = 0;
                    double invoiceQty = 0;
                    double packedQty = 0;
                    double backOrderedQty = 0;
                    boolean billedQtyExists = true;
                    if ("Y".equalsIgnoreCase(status)) {
                        orderedQty = GeneralUtils.convertToDouble(eachInShipmentLine.getAttribute("OrderedQuantity"),
                            0);
                        //[CH-4420] code changes for SA buy fix for limiting the number of hops to 4
                        invoiceQty = GeneralUtils.convertToDouble(eachInShipmentLine.getAttribute("PackedQuantity"), 0);
                    } else {
                        invoiceQty = GeneralUtils.convertToDouble(eachInShipmentLine.getAttribute("OrderedQuantity"),
                            0);
                    }
                    if (!YFCCommon.isVoid(eachShipmentLine.getAttribute("BilledQuantity"))) {
                        invoiceQty = GeneralUtils.convertToDouble(eachInShipmentLine.getAttribute("BilledQuantity"),
                            0);
                    } else {
                        billedQtyExists = false;
                    }
                    
                    /*
                     * if (invoiceQty == 0) { invoiceQty = orderedQty; }
                     */
                    if (billedQtyExists) {
                        backOrderedQty = orderedQty - invoiceQty;
                    } else {
                        backOrderedQty = shipmentOrderedQty - orderedQty;
                    }
                    
                    LOG.info("orderedQty :::: " + orderedQty);
                    LOG.info("invoiceQty :::: " + invoiceQty);
                    LOG.info("backOrderedQty ::: " + backOrderedQty);
                    if (backOrderedQty > 0.00) {
                        if (YFCCommon.isVoid(orderLineList)) {
                            orderLineEle = orderLinesEle.createChild("OrderLine");
                            orderLineEle.setAttribute("OrderLineKey", orderLineKey);
                            orderLineEle.setAttribute("PrimeLineNo", eachShipmentLine.getAttribute("PrimeLineNo"));
                            orderLineEle.setAttribute("SubLineNo", "1");
                            orderLineEle.setAttribute("Action", "MODIFY");
                        }
                        double assignStoreCount = GeneralUtils.convertToDouble(
                            eachOrderLineEle.getChildElement("Extn").getAttribute("AssignStoreCount"), 0);
                        int providedHopsCount = (int) assignStoreCount;
                        LOG.verbose("providedHopsCount :: " + providedHopsCount);
                        LOG.verbose("hopsCountInt :: " + hopsCountInt);
                        if (!YFCCommon.isVoid(hopsCountInt) && providedHopsCount >= hopsCountInt) {
                            orderLineEle.setAttribute("DistributionRuleId", dgbRuleId);
                        }
                        orderLineEle.setAttribute("OrderedQty", origOrdQty - backOrderedQty);
                        orderLineEle.setAttribute("Action", "Cancel");
                        
                        YFCElement orderLineTranQuantity = orderLineEle.createChild("OrderLineTranQuantity");
                        orderLineTranQuantity.setAttribute("Action", "Cancel");
                        //[CH-4304] code changes for Cancellation Bug Fix
                        //env.setTxnObject("QuantityCancelOnMRPSP","Y");
                        orderLineTranQuantity.setAttribute("OrderedQty",
                            origOrdQty - backOrderedQty);
                    } else {
                        orderLineEle.setAttribute("Action", "MODIFY");
                        assignStoreCount = assignStoreCount + 1;
                        orderLineEle.createChild("Extn").setAttribute("AssignStoreCount", assignStoreCount);
                    }
                    for (YFCElement changeOrderLineEle : orderLineList) {
                        if (orderLineKey.equalsIgnoreCase(changeOrderLineEle.getAttribute("OrderLineKey"))) {
                            LOG.info("orderLine matches :::: ");
                            changeOrderLineEle.setAttribute("Action", "MODIFY");
                            changeOrderLineEle.setAttribute("PrimeLineNo",
                                eachShipmentLine.getAttribute("PrimeLineNo"));
                            double assignStoreCount = GeneralUtils.convertToDouble(
                                eachOrderLineEle.getChildElement("Extn").getAttribute("AssignStoreCount"),
                                0);
                            int providedHopsCount = (int) assignStoreCount;
                            LOG.verbose("providedHopsCount :: " + providedHopsCount);
                            LOG.verbose("hopsCountInt :: " + hopsCountInt);
                            if (!YFCCommon.isVoid(hopsCountInt) && providedHopsCount >= hopsCountInt) {
                                changeOrderLineEle.setAttribute("OrderedQty", origOrdQty - backOrderedQty);
                                changeOrderLineEle.removeAttribute("Action");
                                changeOrderLineEle.setAttribute("DistributionRuleId", dgbRuleId);
                                if (changeOrderLineEle.getChildElement("OrderLineTranQuantity") == null) {
                                    YFCElement orderLineTranQuantity = changeOrderLineEle
                                        .createChild("OrderLineTranQuantity");
                                    orderLineTranQuantity.setAttribute("Action", "Cancel");
                                    //[CH-4304] code changes for Cancellation Bug Fix
                                    //env.setTxnObject("QuantityCancelOnMRPSP","Y");
                                    orderLineTranQuantity.setAttribute("OrderedQty",
                                        origOrdQty - backOrderedQty);
                                }
                            } else {
                                changeOrderLineEle.setAttribute("OrderedQty", origOrdQty - backOrderedQty);
                                changeOrderLineEle.getChildElement("OrderLineTranQuantity")
                                    .setAttribute("OrderedQty", origOrdQty - backOrderedQty);
                            }
                            
                        } else {
                            assignStoreCount = providedHopsCount + 1;
                            changeOrderLineEle.createChild("Extn").setAttribute("AssignStoreCount",
                                assignStoreCount);
                        }
                    }
                }
            }
            LOG.info("changeOrderLineEle ::: " + changeOrderLineEle.getString());
        }
        
        LOG.info("setHopsCount : changeOrderInDoc Final " + YFCDocument.getDocumentFor(changeOrderInDoc));
        LOG.endTimer("SOUpdatesProcessAPI : setHopsCount");
        return changeOrderInDoc;
    }
    
    public void cancelWholeShipment(YFSEnvironment env, Document nilPickInputDoc, String enterPriceCode) {
        LOG.beginTimer("CANCEL WHOLE SHIPMENT START");
        String shipmentNo = GeneralUtils.extractAttribute(nilPickInputDoc, "/Shipment/@ShipmentNo");
        String shipNode = GeneralUtils.extractAttribute(nilPickInputDoc, "/Shipment/@ShipNode");
        Document cancelShipmentInDoc = GeneralUtils.convertToDocument(String.format(CANCEL_CHANGE_SHIPMENT_INPUT,
            OMSConstants.YES_INDICATOR, OMSConstants.SHIPMENT_CANCEL_ACTION, shipmentNo, shipNode, enterPriceCode));
        invokeAPI(env, OMSConstants.API_CHANGE_SHIPMENT, cancelShipmentInDoc);
        LOG.endTimer("CANCEL WHOLE SHIPMENT ENDS");
    }
    
    public void sendShipmentStatusUpdatesToFlamingo(YFSEnvironment env, YFCElement inEle, String sellerId,
        String invoiceNo, String shipNode, String shipmentNo, String status, String statusRemarks) {
        
        if (StringUtils.isNotEmpty(sellerId)) {
            LOG.info("Preparing Msg for sending to Flamingo with status " + status);
            YFCElement shipmentLineListEle = outShipmentLineMsgEle.createChild(OMSConstants.SHIPMENT_LINES);
            GET_SHIP_LINE_LIST_OUT_FLAMINGO_TEMP);
            YFCNodeList<YFCElement> getShipmentLineList = getShipmentLineList.getElementsByTagName(OMSConstants.SHIPMENT_LINE);
            HashMap<String, String> shipmentLineMap = new HashMap<String, String>();
            for (YFCElement eachShipmentLine : getShipmentLineList) {
                shipmentLineMap.put(eachShipmentLine.getAttribute("ShipmentLineNo"), eachShipmentLine);
            }
            
            YFCDocument shipmentHeader = getShipmentHeader(inEle, shipNode, shipmentNo, status, statusRemarks,
                invoiceNo);
            YFCNodeList<YFCElement> shipmentLineList = inEle.getElementsByTagName(OMSConstants.SHIPMENT_LINE);
            for (YFCElement eachShipmentLine : shipmentLineList) {
                YFCDocument outShipmentMapDoc = shipmentHeader.getCopy();
                YFCElement outShipmentMapDocEle = outShipmentMapDoc.getDocumentElement()
                    .getChildElement(OMSConstants.SHIPMENT_LINES);
                String shipmentLineNo = eachShipmentLine.getAttribute("ShipmentLineNo");
                if (shipmentLineMap.containsKey(shipmentLineNo)) {
                    YFCElement outShipmentLineMsgEle = outShipmentMapDocEle.createChild(OMSConstants.SHIPMENT_LINE);
                    outShipmentLineMsgEle.setAttribute("BilledQuantity",
                        eachShipmentLine.getAttribute("BilledQuantity"));
                    outShipmentLineMsgEle.setAttribute(OMSConstants.ITEM_ID,
                        eachShipmentLine.getAttribute(OMSConstants.ITEM_ID));
                    outShipmentLineMsgEle.setAttribute("OrderedQuantity",
                        eachShipmentLine.getAttribute("OrderedQuantity"));
                    outShipmentLineMsgEle.setAttribute("ShipmentLineNo", shipmentLineNo);
                    YFCElement extnOutMsgEle = outShipmentLineMsgEle.createChild(OMSConstants.EXTN);
                    YFCElement extnInvoiceInfoListOutMsgEle = extnOutMsgEle.createChild("ExtnInvoiceInfoList");
                    YFCElement shipmentLineMap = shipmentLineMap.get(shipmentLineNo);
                    YFCNodeList<YFCElement> shipmentLineMapInfoList = shipmentLineMapEle
                        .getElementsByTagName("EXTNInvoiceInfo");
                    
                    for (YFCElement eachExtnInvoiceInfo : shipmentLineMapInfoList) {
                        if (eachExtnInvoiceInfo != null && !eachExtnInvoiceInfo.getAttributes().isEmpty()) {
                            extnInvoiceInfoListOutMsgEle.createChild("EXTNInvoiceInfo")
                                .setAttributes(eachExtnInvoiceInfo.getAttributes());
                        }
                    }
                    
                    YFCElement outOrderLineMsgEle = outShipmentLineMsgEle.createChild(OMSConstants.ORDER_LINE);
                    YFCElement orderLineEle = shipmentLineMapEle.getChildElement(OMSConstants.ORDER_LINE);
                    outOrderLineMsgEle.setAttribute(OMSConstants.PRIME_LINE_NO,
                        orderLineEle.getAttribute(OMSConstants.PRIME_LINE_NO));
                    if (orderLineEle.getChildElement(OMSConstants.EXTN) != null
                        && !orderLineEle.getChildElement(OMSConstants.EXTN).getAttributes().isEmpty()) {
                        outOrderLineMsgEle.createChild(OMSConstants.EXTN)
                            .setAttributes(orderLineEle.getChildElement(OMSConstants.EXTN).getAttributes());
                    }
                }
            }
            
            LOG.verbose("Message Sent To Flamingo is :: " + GeneralUtils.convertDocToString(outShipmentMsgDoc));
            invokeService(env, OMSConstants.SERVICE_SHIPMENT_UPDATES_TO_FLAMINGO, outShipmentMsgDoc.getDocument());
        }
    }
    
    private YFCDocument getShipmentHeader(YFCElement inputDoc, String shipNode, String shipmentNo, String status,
        String statusRemarks, String invoiceNo) {
        
        YFCDocument shipmentHeaderDoc = YFCDocument.createDocument(OMSConstants.SHIPMENT);
        YFCElement shipmentHeaderEle = shipmentHeaderDoc.getDocumentElement();
        shipmentHeaderEle.setAttribute(OMSConstants.ENT_CODE, inputDoc.getAttribute(OMSConstants.ENT_CODE));
        shipmentHeaderEle.setAttribute(OMSConstants.ORDER_NO, inputDoc.getAttribute(OMSConstants.ORDER_NO));
        shipmentHeaderEle.setAttribute(OMSConstants.SHIP_NODE, shipNode);
        shipmentHeaderEle.setAttribute(OMSConstants.SHIPMENT_NO, shipmentNo);
        shipmentHeaderEle.setAttribute(OMSConstants.TRACK_NO, inputDoc.getAttribute(OMSConstants.TRACK_NO));
        shipmentHeaderEle.setAttribute(OMSConstants.STATUS, status);
        shipmentHeaderEle.setAttribute("StatusRemarks", statusRemarks);
        YFCElement inputDocExtnEle = inputDoc.getChildElement(OMSConstants.EXTN);
        YFCElement shipmentHeaderExtnEle = shipmentHeaderEle.createChild(OMSConstants.EXTN);
        shipmentHeaderExtnEle.setAttribute("DeliveryNo", inputDocExtnEle.getAttribute("DeliveryNo"));
        shipmentHeaderExtnEle.setAttribute(OMSConstants.INVOICE_NO, invoiceNo);
        shipmentHeaderExtnEle.setAttribute("PBInvoiceNo", "");
        shipmentHeaderExtnEle.setAttribute("FMSOrderNo", "");
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        shipmentHeaderExtnEle.setAttribute("SalesCreationDate", timestamp.toString());
        shipmentHeaderExtnEle.setAttribute("DeliveryCreationDate", timestamp.toString());
        if (status.equals(OMSConstants.STATUS_SHIPPED)) {
            shipmentHeaderExtnEle.setAttribute("TripDate", inputDocExtnEle.getAttribute("TripDate"));
            shipmentHeaderExtnEle.setAttribute("TripSheetNo", inputDocExtnEle.getAttribute("TripSheetNo"));
        }
        shipmentHeaderEle.createChild(OMSConstants.SHIPMENT_LINES);
        
        return shipmentHeaderDoc;
    }
    
    public YFCElement getShipmentLineListOutputfile(YFSEnvironment env, String shipmentNo, String inputTemplate,
        String outputTemplate) {
        
        Document getShipmentLineInDoc = GeneralUtils.convertToDocument(String.format(inputTemplate, shipmentNo));
        Document getShipmentLineListOutDoc = invokeAPI(env, "getShipmentLineList", getShipmentLineInDoc,
            GeneralUtils.convertToDocument(outputTemplate));
        
        return YFCDocument.getDocumentFor(getShipmentLineListOutDoc).getDocumentElement();
    }
    
    public Document getHopsCount(YFSEnvironment env, String enterPriceCode, String commonCodeType,
        String commonCodeValue) {
        
        LOG.beginTimer("SOUpdatesProcessAPI : getHopsCount");
        String getCommonCodeListInputStr = String.format(GET_TYPE_OF_ORDER_INPUT, enterPriceCode, commonCodeType,
            commonCodeValue);
        LOG.verbose("getCommonCodeListInputStr :: " + getCommonCodeListInputStr);
        Document getCommonCodeListOutDoc = invokeAPI(env, OMSConstants.API_GET_COMMON_CODE_LIST,
            GeneralUtils.convertToDocument(getCommonCodeListInputStr),
            GeneralUtils.convertToDocument(GET_TYPE_OF_ORDER_OUTPUT));
        LOG.verbose("getCommonCodeListOutDoc is :: " + GeneralUtils.convertDocToString(getCommonCodeListOutDoc));
        LOG.endTimer("SOUpdatesProcessAPI : getHopsCount");
        return getCommonCodeListOutDoc;
    }
    
    public void createTaskQrecordForBackOrderCancellines(YFSEnvironment env, Document inputDoc, String shipmentNo,
        String entryType) {
        
        LOG.beginTimer("createTaskQrecordForBackOrderCancellines");
        YFCElement inEle = YFCDocument.getDocumentFor(inputDoc).getDocumentElement();
        String enterPriceCode = inEle.getAttribute(OMSConstants.ENT_CODE);
        String orderNo = inEle.getAttribute(OMSConstants.ORDER_NO);
        
        YFCDocument taskQInDoc = YFCDocument.createDocument("Order");
        YFCElement taskQInDocEle = taskQInDoc.getDocumentElement();
        taskQInDocEle.setAttribute("EntryType", entryType);
        taskQInDocEle.setAttribute(OMSConstants.ENT_CODE, enterPriceCode);
        taskQInDocEle.setAttribute(OMSConstants.ORDER_NO, orderNo);
        YFCElement shipmentLineListOutEle = getShipmentLineListOutputfile(env, shipmentNo, GET_SHIP_LINE_LIST_IN_STR,
            GET_SHIP_LINE_LIST_OUT_STR);
        YFCElement inputDocEle = YFCDocument.getDocumentFor(inputDoc).getDocumentElement();
        if (getShipmentLineListOutEle.hasChildNodes()) {
            YFCNodeList<YFCElement> getShipmentLineListOutEleList = getShipmentLineListOutEle
                .getElementsByTagName("ShipmentLine");
            YFCNodeList<YFCElement> inputDocListOutEle = inputDocEle.getElementsByTagName("ShipmentLine");
            YFCElement orderLinesEle = taskQInDocEle.createChild("OrderLines");
            if (getShipmentLineListOutEle != null) {
                for (YFCElement shipmentLine : getShipmentLineListOutEleList) {
                    String orderLineKey = shipmentLine.getAttribute("OrderLineKey");
                    for (YFCElement inputDocLineEle : inputDocListOutEle) {
                        if (shipmentLine.getAttribute("ShipmentLineNo")
                            .equalsIgnoreCase(inputDocLineEle.getAttribute("ShipmentLineNo"))) {
                            YFCElement orderLineEle = orderLinesEle.createChild("OrderLine");
                            orderLineEle.setAttribute("OrderLineKey", orderLineKey);
                        }
                    }
                }
            }
        }
        
        LOG.info("Input to CancelBackOrderTaskQRecordInsert : " + taskQInDoc);
        invokeService(env, "CancelBackOrderTaskQRecordInsert", taskQInDoc.getDocument());
        LOG.endTimer("createTaskQrecordForBackOrderCancellines");
    }
    
    public void cancelledOrderDetails(YFSEnvironment env, Document cancelledOrderDetailsInDoc, String enterPriceCode) {
        
        YFCDocument yfcCancelledOrderDetailsInDoc = YFCDocument.getDocumentFor(cancelledOrderDetailsInDoc);
        LOG.verbose("Inside cancelled class: " + yfcCancelledOrderDetailsInDoc);
        YFCElement extnCancelledOrderDetailsEle = yfcCancelledOrderDetailsInDoc.getDocumentElement();
        String shipmentNo = yfcCancelledOrderDetailsInDoc.getDocumentElement().getAttribute("ShipmentNo");
        String shipNode = yfcCancelledOrderDetailsInDoc.getDocumentElement().getAttribute("ShipNode");
        String orderNo = yfcCancelledOrderDetailsInDoc.getDocumentElement().getAttribute("OrderNo");
        String documentType = OMSConstants.DOCUMENT_TYPE_SO;
        
        Document getShipmentListOutDoc = callGetShipmentList(env, shipmentNo, enterPriceCode, documentType);
        
        LOG.verbose("getShipmentListOutDoc for Short Pick Process: "
            + YFCDocument.getDocumentFor(getShipmentListOutDoc));
        
        // cancel data update
        Document outDoc = null;
        YFCDocument extnCancelledOrderDetailDoc = YFCDocument.createDocument("ExtnCancelledOrderDetail");
        YFCElement extnCancelledOrderDetailEle = extnCancelledOrderDetailDoc.getDocumentElement();
        extnCancelledOrderDetailEle.setAttribute("OrderNo", orderNo);
        extnCancelledOrderDetailEle.setAttribute("DocumentType", documentType);
        extnCancelledOrderDetailEle.setAttribute("ShipNode", shipNode);
        extnCancelledOrderDetailEle.setAttribute("ShipmentNo", shipmentNo);
        String shipmentKey = GeneralUtils.extractAttribute(getShipmentListOutDoc, "/Shipments/Shipment/@ShipmentKey");
        extnCancelledOrderDetailEle.setAttribute("ShipmentKey", shipmentKey);
        // CH-6297 Changing/Adding suitable cancel reason and remarks
        String cancellationReason = "Dropship/MP Cancellation";
        String cancellationRemarks = "Auto Cancelled on Nil pick";
        extnCancelledOrderDetailEle.setAttribute("CancellationReason", cancellationReason);
        extnCancelledOrderDetailEle.setAttribute("CancellationRemarks", cancellationRemarks);
        
        // CH-6298 Cancel reason and remarks update to dropship
        env.setTxnObject("CancellationReason", cancellationReason);
        env.setTxnObject("CancellationRemarks", cancellationRemarks);
        
        YFCNodeList<YFCElement> shipmentLineList = yfcCancelledOrderDetailsInDoc.getElementsByTagName("ShipmentLine");
        for (YFCElement eachShipmentLine : shipmentLineList) {
            String itemID = eachShipmentLine.getAttribute("ItemID");
            String orderHdrKey = GeneralUtils.extractAttribute(getShipmentListOutDoc,
                "/Shipments/Shipment/ShipmentLines/ShipmentLine/@OrderHeaderKey");
            extnCancelledOrderDetailEle.setAttribute("OrderHeaderKey", orderHdrKey);
            extnCancelledOrderDetailEle.setAttribute("ItemID", itemID);
            
            String cancelQuantity = GeneralUtils.extractAttribute(getShipmentListOutDoc,
                "/Shipments/Shipment/ShipmentLines/ShipmentLine/OrderLine/@OriginalOrderedQty");
            double doubleCancelQuantity = Double.parseDouble(cancelQuantity);
            int cancelledQuantity = (int) doubleCancelQuantity;
            extnCancelledOrderDetailEle.setAttribute("CancellationQty", cancelledQuantity);
            LOG.verbose("cancellationQty is :: " + cancelledQuantity);
            LOG.verbose("extnCancelledOrderDetailEle is :: " + extnCancelledOrderDetailEle);
            
            // To Store data of cancelled order
            outDoc = extnCancelledOrderDetailDoc.getDocument();
            invokeService(env, OMSConstants.SERVICE_CANCELLED_ORDER_DETAIL_DB, outDoc);
        }
    }
    
    public Document callGetShipmentList(YFSEnvironment env, String shipmentNo, String enterPriceCode,
        String documentType) {
        LOG.info("Inside getShipmentList api");
        String getShipmentListInStr = String.format(OMSConstants.GET_SHIP_LIST_IN_STR, shipmentNo, enterPriceCode,
            documentType);
        // CH-5780 MFL_SOAC (LSP Name) not getting Captured in Sterling from Flamingo
        Document outDoc = invokeAPI(env, OMSConstants.API_GET_SHIPMENT_LIST,
            GeneralUtils.convertToDocument(getShipmentListInStr),
            GeneralUtils.convertToDocument(OMSConstants.GET_SHIP_LIST_OUT_DOC));
        
        return outDoc;
    }
    
    public Document changeOrderForRandSP(YFSEnvironment env, Document inputDoc, Document getShipmentListOutDoc,
        String shipmentNo, String enterPriceCode, String documentType, String updateFrom,
        String statusUpdate, Document changeOrderInDoc, String ordertype, String entrytype,
        String isHyperlocalOrder, String isHyperlocalLine, boolean isExpressDel) {
        LOG.beginTimer("SOUpdatesProcessAPI : cancelOrderForRandSP");
        //[CH-4422] code changes for SA bug fix for NP
        if ("Y".equalsIgnoreCase(isHyperlocalOrder)) {
            if (!YFCCommon.isVoid(isHyperlocalLine) && "Y".equalsIgnoreCase(isHyperlocalLine) && isExpressDel) {
                if (YFCCommon.isVoid(changeOrderInDoc)) {
                    changeOrderInDoc = GeneralUtils.convertToDocument(
                        String.format(REMOVE_SHIPNODE_IN_ORDER_STR, no, enterPriceCode, documentType));
                }
            }
            //[CH-4723] added log for orderline sourcing control should not be created for NE/SP messages
            LOG.verbose("changeOrderInDoc : " + changeOrderInDoc);
            Element changeOrderInEle = changeOrderInDoc.getDocumentElement();
            changeOrderInEle.setAttribute("ModificationReasonCode", "Stock not available");
            changeOrderInEle.setAttribute("SelectMethod", "WAIT");
            env.setTxnObject("ModificationReasonCode", "WillPick/ShortPick - StockOut");
            //CH-5154 PT-1 orders are not available in source table(Hyperlocal cancellation due to NP/SP)
            env.setTxnObject("ModificationReason", "HyperLocalCancellation");
            env.setTxnObject("QuantityCancelOnMRPSP", "Y");
            YFCElement orderLinesEle = YFCDocument.getDocumentFor(changeOrderInDoc).getDocumentElement()
                .getChildElement("OrderLines");
            
            YFCNodeList<YFCElement> orderLineList = null;
            
            if (orderLinesEle.hasChildNodes()) {
                orderLineList = orderLinesEle.getElementsByTagName("OrderLine");
            }
            YFCElement getShipmentLineListOutEle = getShipmentLineListOutputfile(env, shipmentNo, GET_SHIP_LINE_LIST_IN_STR,
                GET_SHIP_LINE_LIST_OUT_STR);
            YFCElement inputDocEle = YFCDocument.getDocumentFor(inputDoc).getDocumentElement();
            String status = inputDocEle.getAttribute("Status");
            if (getShipmentLineListOutEle.hasChildNodes()) {
                YFCNodeList<YFCElement> getShipmentLineListOutEleList = getShipmentLineListOutEle
                    .getElementsByTagName("ShipmentLine");
                YFCNodeList<YFCElement> inputDocListOutEle = inputDocEle.getElementsByTagName("ShipmentLine");
                if (getShipmentLineListOutEle != null) {
                    for (YFCElement shipmentLineEle : getShipmentLineListOutEleList) {
                        String orderLineKey = shipmentLineEle.getAttribute("OrderLineKey");
                        for (YFCElement inputDocLineEle : inputDocListOutEle) {
                            if (shipmentLineEle.getAttribute("ShipmentLineNo")
                                .equalsIgnoreCase(inputDocLineEle.getAttribute("ShipmentLineNo"))) {
                                String quantity = "";
                                //Express Delivery changes for TC
                                if ("SAPUpdate".equalsIgnoreCase(updateFrom) && isExpressDel) {
                                    quantity = inputDocLineEle.getAttribute("BilledQuantity");
                                } else if (isExpressDel) {
                                    LOG.verbose("Express Delivery Quantity Logic execution");
                                    YFCDocument inDoc = YFCDocument.createDocument("OrderLine");
                                    inDoc.getDocumentElement().setAttribute("OrderLineKey", orderLineKey);
                                    Document getOrderLineListOutTemp = GeneralUtils
                                        .convertToDocument(GET_ORDR_LINE_LIST_OUT_TEMP);
                                    Document orderLineListDoc = invokeGetOrderLineList(env, inDoc.getDocument(),
                                        getOrderLineListOutTemp);
                                    String currentOrderLineQty = GeneralUtils.extractAttribute(orderLineListDoc,
                                        "/OrderLineList/OrderLine/@OrderedQty");
                                    String cancelledOrderLineQty = inputDocLineEle.getAttribute("OrderedQuantity");
                                    quantity = String.valueOf(Double.parseDouble(currentOrderLineQty)
                                        - Double.parseDouble(cancelledOrderLineQty));
                                }
                                //[CH-4422] code changes for SA bug fix for NP <<START>>
                                else if ("Y".equalsIgnoreCase(status)) {
                                    quantity = inputDocLineEle.getAttribute("PackedQuantity");
                                }
                                //[CH-4422] code changes for SA bug fix for NP <<STOP>>
                                else {
                                    quantity = inputDocLineEle.getAttribute("ShortedQuantity");
                                }
                                YFCElement orderLineEle = null;
                                
                                if (YFCCommon.isVoid(orderLineList)) {
                                    orderLineEle = orderLinesEle.createChild("OrderLine");
                                    orderLineEle.setAttribute("OrderLineKey", orderLineKey);
                                    orderLineEle.setAttribute("PrimeLineNo",
                                        shipmentLineEle.getAttribute("PrimeLineNo"));
                                    orderLineEle.setAttribute("SubLineNo", "1");
                                    orderLineEle.setAttribute("OrderedQty", Double.parseDouble(quantity));
                                    YFCElement orderLineTranQuantity = orderLineEle
                                        .createChild("OrderLineTranQuantity");
                                    orderLineTranQuantity.setAttribute("Action", "Cancel");
                                    orderLineTranQuantity.setAttribute("OrderedQty", Double.parseDouble(quantity));
                                } else {
                                    for (YFCElement changeOrderLineEle : orderLineList) {
                                        String changeOrderLineKey = changeOrderLineEle.getAttribute("OrderLineKey");
                                        if (changeOrderLineKey.equalsIgnoreCase(orderLineKey)) {
                                            changeOrderLineEle.setAttribute("OrderedQty", Double.parseDouble(quantity));
                                            YFCElement orderLineTranQuantity = changeOrderLineEle
                                                .getChildElement("OrderLineTranQuantity");
                                            orderLineTranQuantity
                                                .createChild("OrderLineTranQuantity");
                                            orderLineTranQuantity.setAttribute("Action", "Cancel");
                                            orderLineTranQuantity.setAttribute("OrderedQty",
                                                Double.parseDouble(quantity));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        YFCDocument changeOrderInDocu = YFCDocument.getDocumentFor(changeOrderInDoc);
        LOG.verbose("changeOrderInDocu :: " + changeOrderInDocu);
        //invokeAPI(env, "changeOrder", changeOrderDoc);
        
        LOG.endTimer("SOUpdatesProcessAPI : cancelOrderForRandSP");
        
        return changeOrderInDoc;
    }
    
    public Document applyHoldMethod(YFSEnvironment env, Document getShipmentListOutDoc, String orderNo,
        String enterPriceCode, String documentType, int hopsCountInt, Document changeOrderInDoc) {
        LOG.beginTimer("SOUpdatesProcessAPI : applyHoldMethod");
        LOG.verbose("Input Document for applyHoldMethod :: " + YFCDocument.getDocumentFor(getShipmentListOutDoc));
        String isPutHold = "No";
        YFCElement getShipmentListOutEle = YFCDocument.getDocumentFor(getShipmentListOutDoc).getDocumentElement();
        
        YFCElement applyHoldOrderLinesEle = null;
        
        YFCNodeList<YFCElement> shipmentLineList = getShipmentListOutEle.getElementsByTagName("ShipmentLine");
        for (YFCElement eachShipmentLine : shipmentLineList) {
            YFCElement eachOrderLineEle = eachShipmentLine.getChildElement("OrderLine");
            double assignStoreCount = GeneralUtils
                .convertToDouble(eachOrderLineEle.getChildElement("Extn").getAttribute("AssignStoreCount"), 0);
            int providedHopsCount = (int) assignStoreCount;
            if ((!YFCCommon.isVoid(hopsCountInt) && providedHopsCount >= hopsCountInt)) {
                // add hold
                isPutHold = "Yes";
            }
        }
        LOG.verbose("isPutHold : " + isPutHold);
        if ("YES".equalsIgnoreCase(isPutHold)) {
            if (YFCCommon.isVoid(changeOrderInDoc)) {
                
                String applyHoldStr = String.format(
                    "<Order OrderNo='%s' EnterpriseCode='%s' DocumentType='%s' Action='MODIFY'> <OrderHoldTypes> <OrderHoldType ReasonText='Order reached max Scheduled' Status='1100' HoldType='ORDER_HOPS_HOLD'/> </OrderHoldTypes> </Order>",
                    orderNo, enterPriceCode, documentType);
                changeOrderInDoc = GeneralUtils.convertToDocument(applyHoldStr);
            } else {
                YFCElement changeOrderInEle = YFCDocument.getDocumentFor(changeOrderInDoc).getDocumentElement();
                YFCElement orderHoldEle = changeOrderInEle.createChild("OrderHoldTypes");
                YFCElement orderHoldTypeEle = orderHoldEle.createChild("OrderHoldType");
                orderHoldTypeEle.setAttribute("ReasonText", "Order reached max Scheduled");
                orderHoldTypeEle.setAttribute("Status", "1100");
                orderHoldTypeEle.setAttribute("HoldType", "ORDER_HOPS_HOLD");
            }
        }
        
        LOG.endTimer("SOUpdatesProcessAPI : applyHoldMethod");
        return changeOrderInDoc;
    }
    
    public YFCDocument awbRequestHeader(YFSEnvironment env, String shipmentNo, String trackingNo) {
        YFCDocument newAWBRequestDoc = YFCDocument.createDocument("SalesOrder");
        YFCElement newAWBRequestEle = newAWBRequestDoc.getDocumentElement();
        YFCElement awbRequestShipmentEle = newAWBRequestEle.createChild("Shipment");
        awbRequestShipmentEle.setAttribute("ShipmentNo", shipmentNo);
        awbRequestShipmentEle.setAttribute("TrackingNo", trackingNo);
        awbRequestShipmentEle.createChild("ShipmentLines");
        return newAWBRequestDoc;
    }
    
    public YFCElement getShipmentLineElements(YFCElement changeShipmentInputElement, double quantity, String shipmentLineNo,
        String itemID) {
        LOG.beginTimer("processSAPUpdate:getShipmentLineElements");
        LOG.info("Input to the method get shipment line elements : " + changeShipmentInputElement.toString());
        YFCElement changeShipmentLinesEle = changeShipmentInputElement.getChildElement("ShipmentLines")
            .createChild("ShipmentLine");
        changeShipmentLinesEle.setAttribute("Quantity", quantity);
        changeShipmentLinesEle.setAttribute("ItemID", itemID);
        changeShipmentLinesEle.setAttribute("ShipmentLineNo", shipmentLineNo);
        LOG.info("Output from the method get shipment line elements : " + changeShipmentInputElement.toString());
        LOG.endTimer("processSAPUpdate:getShipmentLineElements");
        return changeShipmentLinesEle;
    }
    
    //[CH-4455/CH-4456]code changes for tag loop<<START>>
    public YFCElement getShipmentLineElementsWithExtn(YFCElement changeShipmentInputElement, YFCElement ShipmentLineExtnEle,
        double quantity, String shipmentLineNo, String itemID) {
        LOG.beginTimer("processSAPUpdate:getShipmentLineElements");
        LOG.info("Input to the method get shipment line elements : " + changeShipmentInputElement.toString());
        YFCElement changeShipmentLinesEle = changeShipmentInputElement.getChildElement("ShipmentLines")
            .createChild("ShipmentLine");
        changeShipmentLinesEle.setAttribute("Quantity", quantity);
        changeShipmentLinesEle.setAttribute("ItemID", itemID);
        changeShipmentLinesEle.setAttribute("ShipmentLineNo", shipmentLineNo);
        if (!ShipmentLineExtnEle.getAttributes().isEmpty()) {
            changeShipmentLinesEle.createChild("Extn").setAttributes(ShipmentLineExtnEle.getAttributes());
        }
        
        LOG.info("Output from the method get shipment line elements : " + changeShipmentInputElement.toString());
        LOG.endTimer("processSAPUpdate:getShipmentLineElements");
        return changeShipmentLinesEle;
    }
    //[CH-4455/CH-4456]code changes for tag loop<<STOP>>
    public Document getChangeShipmentStatus(YFSEnvironment env, String enterPriceCode, String shipmentNo, String shipNode,
        String transactionAcknowledged, String baseDropStatus) {
        String changeShipmentStatus = String.format(CHANGE_SHIPMENT_STATUS_INPUT, shipmentNo, shipNode, enterPriceCode,
            transactionAcknowledged, baseDropStatus);
        Document changeShipmentStatusInDoc = GeneralUtils.convertToDocument(changeShipmentStatus);
        LOG.info("Input to change shipment status : " + GeneralUtils.convertDocToString(changeShipmentStatusInDoc));
        return changeShipmentStatusInDoc;
    }
    
    public YFCDocument getConfirmShipmentHeader(YFSEnvironment env, String documentType, String enterpriseCode,
        String shipmentNo, String shipNode) {
        LOG.beginTimer("SOUpdatesProcessAPI:getConfirmShipmentHeader");
        String confirmShipmentInputXML = String.format(SHIPMENT_INPUT, documentType, enterpriseCode, shipmentNo,
            shipNode);
        YFCDocument confirmShipmentInputDoc = YFCDocument.getDocumentFor(confirmShipmentInputXML);
        confirmShipmentInputDoc.getDocumentElement().createChild("ShipmentLines");
        LOG.info("Input to confirm shipment : " + GeneralUtils.convertDocToString(confirmShipmentInputDoc));
        LOG.endTimer("SOUpdatesProcessAPI:getConfirmShipmentHeader");
        return confirmShipmentInputDoc;
    }
    
    public YFCDocument getChangeShipmentHeader(YFSEnvironment env, String enterPriceCode, String shipmentNo,
        String shipNode) {
        String changeShipmentInputXML = String.format(CHANGE_SHIPMENT_INPUT, OMSConstants.YES_INDICATOR, enterPriceCode,
            shipmentNo, shipNode);
        YFCDocument changeShipmentInputDoc = YFCDocument.getDocumentFor(changeShipmentInputXML);
        changeShipmentInputDoc.getDocumentElement().createChild("ShipmentLines");
        LOG.info("Input to change shipment : " + GeneralUtils.convertDocToString(changeShipmentInputDoc));
        return changeShipmentInputDoc;
    }
    
    public YFCElement newAWBRequestToLSP(YFSEnvironment env, Document getShipmentListOutDoc,
        YFCElement awbRequestInputElement, String shipmentLineNo, double invoiceQty) {
        LOG.beginTimer("SOUpdatesProcessAPI:newAWBRequestToLSP");
        YFCElement awbRequestShipmentLineEle = awbRequestInputElement.getChildElement("Shipment")
            .getChildElement("ShipmentLines").createChild("ShipmentLine");
        YFCElement awbRequestOrderLineEle = awbRequestShipmentLineEle.createChild("OrderLine");
        String originalOrderedQty = GeneralUtils.extractAttribute(getShipmentListOutDoc,
            String.format(ORIGINAL_ORDERED_QUANTITY_XPATH, shipmentLineNo));
        String orderItemID = GeneralUtils.extractAttribute(getShipmentListOutDoc,
            String.format(ITEM_ID_XPATH, shipmentLineNo));
        String primeLineNo = GeneralUtils.extractAttribute(getShipmentListOutDoc,
            String.format(PRIME_LINE_NO_XPATH, shipmentLineNo));
        String subLineNo = GeneralUtils.extractAttribute(getShipmentListOutDoc,
            String.format(SUB_LINE_NO_XPATH, shipmentLineNo));
        awbRequestOrderLineEle.setAttribute("OriginalOrderedQty", originalOrderedQty);
        awbRequestOrderLineEle.setAttribute("PrimeLineNo", primeLineNo);
        awbRequestOrderLineEle.setAttribute("SubLineNo", subLineNo);
        awbRequestOrderLineEle.setAttribute("OrderedQty", invoiceQty);
        YFCElement awbRequestExtnEle = awbRequestOrderLineEle.createChild("Extn");
        awbRequestExtnEle.setAttribute("OrderItemID", orderItemID);
        LOG.verbose("awbRequestOrderLineEle is : ");
        LOG.endTimer("SOUpdatesProcessAPI:newAWBRequestToLSP");
        LOG.verbose("Input to the Request : " + awbRequestOrderLineEle.toString());
        return awbRequestInputElement;
    }
    
    public Document getShipmentList(YFSEnvironment env, String shipmentNo, String shipNode, String enterPriceCode) {
        Document getShipmentListInDoc =
            GeneralUtils.convertToDocument(String.format(GET_SHIPMENT_DETAILS_INPUT, shipmentNo, enterPriceCode, shipNode));
        
        //Express Delivery changes for TC added IsExpressDel='Y' in Template
        Document getShipmentListOutTemplate = GeneralUtils.convertToDocument(
            "<Shipments> <Shipment OrderNo='' Status='' ShipNode='' TrackingNo='' ShipmentKey=''> <Extn InvoiceNo='' CustomerCode='' TypeOfOrder=''"
            + " IsExpressDel='Y'/> <ShipmentLines> <ShipmentLine OrderLineKey='' OriginalQuantity='' Quantity=''> <Extn />"
            + " <OrderLine SubLineNo='' PrimeLineNo='' FulfillmentType='' OrderedQty='' LineType='' OrderHeaderKey='' ShipNode=''> <Extn /> <Order"
            + " OrderDate='' OrderHeaderKey='' OrderType='' EntryType='' VendorID=''> <Extn /> </Order> </ShipmentLine> </ShipmentLines> <ShipmentCharges/> </Shipment> </Shipments>");
        Document getShipmentListOutDoc = invokeAPI(env, OMSConstants.API_GET_SHIPMENT_LIST, getShipmentListInDoc,
            getShipmentListOutTemplate);
        return getShipmentListOutDoc;
    }
    
    public Document applySourcing(Document changeOrderInDoc, String shipNode, String enterPriceCode,
        String orderNo, String documentType, Document getShipmentListOutDoc, YFCElement inEle, String status) {
        
        YFCElement getShipmentListOutEle = YFCDocument.getDocumentFor(getShipmentListOutDoc).getDocumentElement();
        
        // validating the changeorder doc has value or null
        if (YFCCommon.isVoid(changeOrderInDoc)) {
            changeOrderInDoc = GeneralUtils.convertToDocument(
                String.format(REMOVE_SHIPNODE_IN_ORDER_STR, orderNo, enterPriceCode, documentType));
        }
        
        YFCElement orderLinesEle = YFCDocument.getDocumentFor(changeOrderInDoc).getDocumentElement()
            .getChildElement("OrderLines");
        
        YFCNodeList<YFCElement> orderLineList = null;
        if (orderLinesEle.hasChildNodes()) {
            orderLineList = orderLinesEle.getElementsByTagName("OrderLine");
        }
        
        YFCNodeList<YFCElement> shipmentLineInList = inEle.getElementsByTagName("ShipmentLine");
        
        YFCNodeList<YFCElement> shipmentLineListOutEle = getShipmentListOutEle.getElementsByTagName("ShipmentLine");
        for (YFCElement eachShipmentLine : shipmentLineListOutEle) {
            
            String orderLineKey = eachShipmentLine.getAttribute("OrderLineKey");
            String shipmentLineNo = eachShipmentLine.getAttribute("ShipmentLineNo");
            YFCElement orderLineEle = null;
            
            for (YFCElement eachInShipmentLine : shipmentLineInList) {
                // added to find out the short pick and nil pick case
                double orderedQty = 0;
                double invoiceQty = 0;
                double packedQty = 0;
                
                if ("SP".equalsIgnoreCase(status)) {
                    orderedQty = GeneralUtils.convertToDouble(eachInShipmentLine.getAttribute("OrderedQuantity"), 0);
                    invoiceQty = GeneralUtils.convertToDouble(eachInShipmentLine.getAttribute("BilledQuantity"), 0);
                } else if ("Y".equalsIgnoreCase(status)) {
                    orderedQty = GeneralUtils.convertToDouble(eachInShipmentLine.getAttribute("OrderedQuantity"), 0);
                    packedQty = GeneralUtils.convertToDouble(eachInShipmentLine.getAttribute("PackedQuantity"), 0);
                }
                
                String shipmentLineNoIn = eachInShipmentLine.getAttribute("ShipmentLineNo");
                
                if (shipmentLineNo.equalsIgnoreCase(shipmentLineNoIn)) {
                    
                    if (YFCCommon.isVoid(orderLineList)) {
                        orderLineEle = orderLinesEle.createChild("OrderLine");
                        orderLineEle.setAttribute("OrderLineKey", orderLineKey);
                        orderLineEle.setAttribute("PrimeLineNo", eachShipmentLine.getAttribute("PrimeLineNo"));
                        orderLineEle.setAttribute("SubLineNo", "1");
                        
                        if (("SP".equalsIgnoreCase(status) && (invoiceQty < orderedQty))
                            || ("Y".equalsIgnoreCase(status) && (orderedQty != packedQty))
                            || "NP".equalsIgnoreCase(status) || "SA".equalsIgnoreCase(status)) {
                            YFCElement olSourcingCntrls = orderLineEle.createChild("OrderLineSourcingControls");
                            YFCElement olSourcingCntrl = olSourcingCntrls.createChild("OrderLineSourcingCntrl");
                            olSourcingCntrl.setAttribute("Mode", shipNode);
                            olSourcingCntrl.setAttribute("SuppressSourcing", "Y");
                            olSourcingCntrl.setAttribute("ReasonText", "WH Rejected");
                        }
                    } else {
                        for (YFCElement changeOrderLineEle : orderLineList) {
                            String changeOrderLineKey = changeOrderLineEle.getAttribute("OrderLineKey");
                            if (changeOrderLineKey.equalsIgnoreCase(orderLineKey)) {
                                if (("SP".equalsIgnoreCase(status) && (invoiceQty < orderedQty))
                                    || ("Y".equalsIgnoreCase(status) && (orderedQty != packedQty))
                                    || "NP".equalsIgnoreCase(status) || "SA".equalsIgnoreCase(status)) {
                                    YFCElement olSourcingCntrls = changeOrderLineEle
                                        .createChild("OrderLineSourcingControls");
                                    YFCElement olSourcingCntrl = olSourcingCntrls.createChild("OrderLineSourcingCntrl");
                                    olSourcingCntrl.setAttribute("Mode", shipNode);
                                    olSourcingCntrl.setAttribute("SuppressSourcing", "Y");
                                    olSourcingCntrl.setAttribute("ReasonText", "WH Rejected");
                                }
                            }
                        }
                    }
                }
            }
        }
        
        return changeOrderInDoc;
    }
    
    //CH-5040/CH-5041 Auto Zero SOH Feature <<Start>>
    public Document invokeAdjustInventory(YFSEnvironment env, Document inputDoc) {
        
        Document outDoc = invokeAPI(env, OMSConstants.API_ADJUST_INVENTORY, inputDoc);
        return outDoc;
    }
    
    //Added For PFRL-S4 Inventory Sync
    public Document invokeGetInventorySupply(YFSEnvironment env, String itemID, String shipNode, String organisationcode) {
        Document getInventorySupplyDoc = GeneralUtils
            .convertToDocument(String.format(GET_INV_SUPPLY_INPUT_TEMPLATE, itemID, shipNode, organisationcode));
        Document getInventorySupplyTemp = GeneralUtils.convertToDocument(GET_INV_SUPPLY_TEMP_TEMPLATE);
        Document outDoc = invokeAPI(env, OMSConstants.API_GET_INVENTORY_SUPPLY, getInventorySupplyDoc, getInventorySupplyTemp);
        return outDoc;
    }
    
    public void RaiseAlert(YFSEnvironment env, String orderNo, String entCode, String message) {
        LOG.beginTimer("RaiseAlert");
        YFCDocument createExceptionInDoc = YFCDocument.getDocumentFor(OMSConstants.AUTO_ZERO_SOH_FAIL_ALERT);
        YFCElement createExceptionInEle = createExceptionInDoc.getDocumentElement();
        createExceptionInEle.setAttribute(OMSConstants.ORDER_NO, orderNo);
        createExceptionInEle.setAttribute(OMSConstants.ENT_CODE, entCode);
        String shipmentNo = (String) env.getTxnObject("FlamingoShipmentNo");
        if (GeneralUtils.isValidString(shipmentNo)) {
            createExceptionInEle.setAttribute("ShipmentNo", shipmentNo);
        }
        createExceptionInEle.setAttribute("InboxAddnlData", message);
        LOG.info("Input for exception :: " + GeneralUtils.convertDocToString(createExceptionInDoc));
        invokeAPI(env, OMSConstants.API_CREATE_EXCEPTION, createExceptionInDoc.getDocument());
        LOG.endTimer("RaiseAlert");
    }
    //CH-5040/CH-5041 Auto Zero SOH Feature <<Stop>>
}