/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPBankAccount;
import org.compiere.model.MBPGroup;
import org.compiere.model.MBPartner;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MInvoiceExt;
import org.compiere.model.MCharge;
import org.compiere.model.MConversionRate;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MQuery;
import org.compiere.model.MRequisition;
import org.compiere.model.MRfQ;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.sysnova.model.X_T_BillTaxDeduction;
import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_Bill_MR;
import org.sysnova.model.X_T_MPF_Registration;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.webui.factory.BillChecking;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Div;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.adempiere.util.Callback;

public class WBillChecking extends BillChecking  implements IFormController, EventListener<Event>,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WBillChecking.class);

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList challanList = new ArrayList();
	private ArrayList mrList = new ArrayList();
	private ArrayList invList = new ArrayList();

	
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	String trxName = "WBillChecking"; 
	private int AD_Org_ID = 0;

	private String info = "";

	//====================== Design / Color Palette ======================
	// Muted, low-saturation pastel palette - easy on the eyes for a form that
	// stays open/scrolled through for a while, while still color-coding sections.
	private static final String FONT    = "Inter,'Rethink Sans',sans-serif";
	private static final String PAGE_BG = "#eef1f5";
	private static final String CARD_BG = "#fdfdfc";
	private static final String DARK    = "#3f4a5a";
	private static final String DTEXT   = "#eef1f5";
	private static final String BDR     = "#e3e7ed";

	private static final String C_HEADER  = "#6b7fb0"; // Bill / PO info        - dusty blue
	private static final String C_BILL    = "#4f9b95"; // Bill checking summary - muted teal
	private static final String C_ISSUE   = "#6f9c6f"; // Add New MR/Service Invoice - sage green
	private static final String C_RECEIVE = "#c3974f"; // Challan / Service Invoice list - soft ochre
	private static final String C_CHECK   = "#8b7bb0"; // Bill checking detail  - dusty lavender
	private static final String C_ADV     = "#5b93ac"; // Advance allocation    - soft slate blue
	private static final String C_FORWARD = "#8a94a3"; // Approval / forward    - warm grey

	// Light background tint per section, paired 1-1 with the accent colors above.
	private static final String T_HEADER  = "#eef1f8";
	private static final String T_BILL    = "#eaf5f4";
	private static final String T_ISSUE   = "#eef5ee";
	private static final String T_RECEIVE = "#faf3e8";
	private static final String T_CHECK   = "#f2f0f8";
	private static final String T_ADV     = "#eef4f7";
	private static final String T_FORWARD = "#f1f2f4";

	private static final String RCV_HDR =
		"font-weight:700;color:" + DTEXT + ";font-family:" + FONT +
		";font-size:12px;text-transform:uppercase;letter-spacing:.3px;";

	/** Look of the single outer panel that holds every section (one white card, one shadow). */
	private static String panelStyle() {
		return "background:" + CARD_BG + ";width:100%;box-sizing:border-box;" +
			"border-radius:12px;box-shadow:0 1px 6px rgba(0,0,0,.10);padding:16px;";
	}

	/** Look of a section nested inside the single panel: tinted background, colored accent edge. */
	private static String sectionStyle(String accent, String tint) {
		return "width:100%;box-sizing:border-box;background:" + tint + ";" +
			"border-radius:8px;margin:0 0 12px 0;padding:8px 10px;" +
			"border:none;border-left:5px solid " + accent + ";";
	}

	/** Section caption/legend look matching the card's accent color. */
	private static String captionStyle(String accent) {
		return "font-family:" + FONT + ";font-weight:700;color:" + accent + ";" +
			"font-size:13px;text-transform:uppercase;letter-spacing:.4px;";
	}

	//====================== Groupbox And Panel ======================
	
	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();
	private Groupbox grpbillCheck = new Groupbox();
	private Groupbox grpForward = new Groupbox();

	private Groupbox grpIssuePanel = new Groupbox();
	private Groupbox grpReceivePanel = new Groupbox();

	private Groupbox grpAdvPanel = new Groupbox();
	Grid advLayout = new Grid();
	Rows advRows = advLayout.newRows();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Grid productLayout1 = new Grid();
	Rows productRows1 = productLayout1.newRows();
	
	Grid forwardLayout = new Grid();
	Rows forwardRows = forwardLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row productColRow1 = null;
	
	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();

	Row issueProductRow = null;
	Row issueProductColRow = null;
	Row forwardRow = null;
	Row advRow = null;

	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();
	
	Row rcvProductRow = null;
	Row rcvProductColRow = null;

	Panel parameterPanel = new Panel();
	Panel billPanel = new Panel();
	Panel billCheckPanel = new Panel();
	Panel forwardPanel = new Panel();
	Panel advPanel = new Panel();

	Panel issueDataListPanel = new Panel();
	Panel rcvDataListPanel = new Panel();

	//============================ Header Part PO Info============================
	//private Label purchaseNoLabel = new Label("PO No");
	//private Textbox purchaseNoField= new Textbox();

	private Label pOrgLabel = new Label("Org");
	private Label pOrgField = new Label();
	
	private Label bpLabel = new Label("Supplier");
	private Label bpField = new Label();
	
	private Label dateOrderLabel = new Label("PO Date");
	private Label dateOrderField = new Label();
	
	private Label poTotalLabel = new Label("PO Value");
	private Label poTotalField = new Label();
	
	//============================ Header Part Bill Submission Info============================
	private Label billNoLabel = new Label("Bill No");
	//private Textbox billNoField= new Textbox();
	private Listbox billNoField= new Listbox();

	private Label purchaseNoLabel = new Label("PO No");
	private Listbox purchaseNoField= new Listbox();
	
	/*added by priyanka*/
	private Label invoiceNoLabel = new Label("Invoice No");
	private Listbox invoiceNoField= new Listbox();
	//private Textbox invoiceNoField= new Textbox();

	/*private Label supplierChallanLabel = new Label("Supplier Challan");
	private Listbox supplierChallanField = new Listbox();
	
	private Label vatDeductionLabel = new Label("VAT Deduction");
	private Listbox vatDeductionField = new Listbox();
	
	private Label taxDeductionLabel = new Label("Tax Deduction");
	private Listbox taxDeductionField = new Listbox();*/
	
	private Label submittedByLabel = new Label("Received By");
	private Label submittedByField = new Label();
	
	private Label billAmountLabel = new Label("Bill Value");
	private WNumberEditor billAmountField = new WNumberEditor();
	
	//private Label confirmLabel = new Label("Confirm");
	//private Checkbox confirmField = new Checkbox();
	
	private Label billSubmitDateLabel = new Label("Submission Date");
	private WDateEditor billSubmitDateField = new WDateEditor();
	
	private Label expectedPayDateLabel = new Label("Expected Payment Date");
	private WDateEditor  expectedPayDateField = new WDateEditor();
		
	//============================ Header Part Bill Submission Info============================
	private Label rfqLabel = new Label("RFQ");
	private Label rfqField= new Label();
	
	private Label rfqCommentLabel = new Label("Comment");
	private Textbox rfqCommentField= new Textbox();

	private Label reqLabel = new Label("Requisition");
	private Label reqField= new Label();
	
	private Label reqCommentLabel = new Label("Comment");
	private Textbox reqCommentField= new Textbox();
	
	private Label poLabel = new Label("PO");
	private Label poField= new Label();
	
	private Label supplierVatChallanLabel = new Label("Supplier Vat Challan");
	private Listbox supplierVatChallanField = new Listbox();
	
	private Label supplierVatChallanCommentLabel = new Label("Comment");
	private Textbox supplierVatChallanCommentField= new Textbox();
	
	private Label vatDeductionLabel = new Label("VAT Deduction"); //at Source (Without Vat Challan)
	private Listbox vatDeductionField = new Listbox();
	
	private Label vatDeductionCommentLabel = new Label("Comment");
	private Textbox vatDeductionCommentField= new Textbox();
	
	private Label sdeductedVatAmountLabel = new Label("Deducted VAT Amount (System Value)");
	private WNumberEditor sdeductedVatAmountField = new WNumberEditor();
	
	private Label deductedVatAmountLabel = new Label("Deducted VAT Amount (Manual)");
	private WNumberEditor deductedVatAmountField = new WNumberEditor();
	
	private Label taxDeductionLabel = new Label("Tax Deduction");//at Source at Suppliers End
	private Listbox taxDeductionField = new Listbox();
	
	private Label taxDeductionCommentLabel = new Label("Comment");
	private Textbox taxDeductionCommentField= new Textbox();
	
	private Label deductedTaxAmountLabel = new Label("Deducted TAX Amount (Manual)");
	private WNumberEditor deductedTaxAmountField = new WNumberEditor();
	
	private Label sdeductedTaxAmountLabel = new Label("Deducted TAX Amount (System Value)");
	private WNumberEditor sdeductedTaxAmountField = new WNumberEditor();
	
	private Label advanceDeductionLabel = new Label("Advance Deduction From Partner Ledger");
	private Listbox advanceDeductionField = new Listbox();
	
	private Label advanceDeductionCommentLabel = new Label("Comment");
	private Textbox advanceDeductionCommentField= new Textbox();
	
	private Label deductedAdvanceAmountLabel = new Label("Deducted Advance Amount");
	private WNumberEditor deductedAdvanceAmountField = new WNumberEditor();
	
	private Label otherDeductionLabel = new Label("Other Deduction");
	private Listbox otherDeductionField = new Listbox();
	
	private Label otherDeductionCommentLabel = new Label("Comment");
	private Textbox otherDeductionCommentField= new Textbox();
	
	private Label otherdeductedAmountLabel = new Label("Other Deduction Amount");
	private WNumberEditor otherdeductedAmountField = new WNumberEditor();
	
	private Label invTaxDeductionLabel = new Label("Tax Deduction From Invoice");
	private Listbox invTaxDeductionField = new Listbox();
	
	private Label invTaxDeductionCommentLabel = new Label("Comment");
	private Textbox invTaxDeductionCommentField= new Textbox();
	
	private Label invTaxdeductedAmountLabel = new Label("Deducted Tax Amount From Invoice");
	private WNumberEditor invTaxdeductedAmountField = new WNumberEditor();
	
	private Button allocateButton=new Button("Allocate");
	private Button completeSaveButton=new Button("Complete (Forward)");


	//============================ Header Part Challan Info============================

	private Label invLabel = new Label("Service Invoice No");
	private Listbox invField = new Listbox();
	
	private Label mrLabel = new Label("MR/Challan");
	private Listbox mrField = new Listbox();
	
	private Button addMRButton=new Button("Add MR");
	private Button addInvButton=new Button("Add Invoice");

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	
	private Label forwardToLabel = new Label("Forward To");
	private Listbox forwardToField = new Listbox();
	
	private Label actualBillAmtLabel = new Label("Actual Bill Amount");
	private Label actualBillAmtField = new Label();
	
	private Label vatChargeLabel = new Label("Product"); //Charge
	private Listbox vatChargeField = new Listbox();
	
	private Label taxChargeLabel = new Label("Product"); //Charge
	private Listbox taxChargeField = new Listbox();
	
	private Label advChargeLabel = new Label("Charge");
	private Listbox advChargeField = new Listbox();
	
	private Label otherChargeLabel = new Label("Product"); //Charge
	private Listbox otherChargeField = new Listbox();
	
	private Label partialAllocationLabel = new Label("Partial Allocation");
	private Checkbox partialAllocationField = new Checkbox();
	
	private Label furtherQueryCheckLabel = new Label("Waiting For Queries");
	private Checkbox furtherQueryCheckField= new Checkbox();
	
	private Label furtherQueryCommentLabel = new Label("Comment");
	private Textbox furtherQueryCommentField= new Textbox();
	
	private Label rejectLabel = new Label("Reject");
	private Checkbox rejectField= new Checkbox();
	
	private Label rejectCommentLabel = new Label("Reject Comment");
	private Textbox rejectCommentField= new Textbox();
	
	private Label cashPayLabel = new Label("Payment Type");
	//Checkbox cashSelectionField  = new Checkbox();
	Listbox cashSelectionField  = new Listbox();
	int paymentType_ID = 0;
	
	Button addTaxAmtBtn = new Button("Add Manual Tax Deduction With Section");
	ArrayList taxAmtList =new ArrayList();
	
	private Label mushakLabel = new Label("Mushak 6.3");
	private Textbox mushakField= new Textbox();
	
	private Label challanIssueDateLabel = new Label("Challan Issue Date");
	private WDateEditor challanIssueDateField = new WDateEditor();
	
	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	String versionNo = "v 2.1 2010/12/23"; 
	int C_Order_ID = 0;
	int T_Bill_Checking_ID=0;
	int c_rfq_id=0;
	int req_id=0;
	int AD_User_ID=0;
	int forwardTo_ID=0;

	int supplierVatChallanCheck_ID = 0;
	int vatDeductionCheck_ID = 0;
	int taxDeductionCheck_ID = 0;
	int advanceDeductionCheck_ID = 0;
	int otherDeductionCheck_ID = 0;
	int invTaxDeductionCheck_ID = 0;
	int vat_Charge_ID = 0;
	int tax_Charge_ID = 0;
	int adv_Charge_ID = 0;
	int other_Charge_ID = 0;

	int orgID = 0;
	int C_Invoice_ID = 0;
	Boolean isComplete=false;
	
	//=====================Added on 13-05-2019 for attachment
	
	Button attachmentBtn=null;
	
	//===================Added on 2019-10-06 for Security Deposit ==========
	private Label securityDepositLabel = new Label("Security Deposit");
	private WNumberEditor securityDepositField = new WNumberEditor();
	
	private Label securityDepositChargeLabel = new Label("Product"); //Charge
	private Listbox securityDepositChargeField = new Listbox();
	int securityDeposit_Charge_ID = 0;
	
	//====Added by Shusmita on 2024-09-23 for advance payment charge selection
	private Label advPayChargeLabel = new Label("Advance Payment Charge");
	private Listbox advPayChargeField = new Listbox();
	int advPayCharge_ID=0;
	//===End
	
 	
	
	public WBillChecking() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			/*if (StatusID == 0) {
				String sms = "Don't Login with * Organization.";
				//FDialog.warn(m_WindowNo, sms, "Error");
				//return;
			} 
			else 
			{*/
				createSelectionPanel();
				createMainPanel();
			//}
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}


	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception
	 *             if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		//billSubmitDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {
				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				}
			}
		}
		
		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);

	} // dynParameter
	

	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {

		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();

		// The ADForm/Window itself renders its children inside a fixed-height content
		// pane (sclass "adform-content"); setting overflow on the Window's own style
		// does not reach that pane, so nothing actually scrolled. Instead we append a
		// single root Div as the ONLY child of the form: it gets a real height from
		// its parent content pane and scrolls its own content (panel + footer),
		// which is what makes the Save button reachable.
		Div root = new Div();
		root.setStyle("box-sizing:border-box;width:100%;height:100%;" +
			"overflow-y:auto;overflow-x:hidden;padding:14px;background:" + PAGE_BG + ";" +
			"font-family:" + FONT + ";");
		form.appendChild(root);

		// Every section lives inside ONE wrapping div (one white card, one shadow)
		// instead of each being its own separate card, so it reads as a single panel.
		Div panel = new Div();
		panel.setStyle(panelStyle());
		root.appendChild(panel);

		grpHeaderPanel.setStyle(sectionStyle(C_HEADER, T_HEADER));
		panel.appendChild(grpHeaderPanel);

		grpbillInfo.setStyle(sectionStyle(C_BILL, T_BILL));
		panel.appendChild(grpbillInfo);

		grpIssuePanel.setStyle(sectionStyle(C_ISSUE, T_ISSUE));
		panel.appendChild(grpIssuePanel);

		grpReceivePanel.setStyle(sectionStyle(C_RECEIVE, T_RECEIVE));
		panel.appendChild(grpReceivePanel);

		grpbillCheck.setStyle(sectionStyle(C_CHECK, T_CHECK));
		panel.appendChild(grpbillCheck);

		grpAdvPanel.setStyle(sectionStyle(C_ADV, T_ADV));
		panel.appendChild(grpAdvPanel);

		grpForward.setStyle(sectionStyle(C_FORWARD, T_FORWARD) + "margin-bottom:0;");
		panel.appendChild(grpForward);

		// Confirmation bar sits AFTER (below) the single panel, not inside it, but
		// still inside the scrollable root so it's always reachable by scrolling down.
		Div footerBar = new Div();
		footerBar.setStyle("display:flex;justify-content:flex-end;align-items:center;" +
			"gap:12px;padding:14px 6px 4px;");

		confirmPanel.setStyle("display:inline-flex;align-items:center;gap:10px;");

		Button confirmOkBtn = confirmPanel.getButton(ConfirmPanel.A_OK);
		if (confirmOkBtn != null) {
			confirmOkBtn.setLabel("Save");
			confirmOkBtn.setStyle("height:34px;padding:0 22px;border-radius:7px;border:none;" +
				"background:" + C_ISSUE + ";color:#fff;font-family:" + FONT + ";" +
				"font-weight:700;font-size:13px;cursor:pointer;");
		}
		Button confirmCancelBtn = confirmPanel.getButton(ConfirmPanel.A_CANCEL);
		if (confirmCancelBtn != null) {
			confirmCancelBtn.setLabel("Cancel");
			confirmCancelBtn.setStyle("height:34px;padding:0 22px;border-radius:7px;border:none;" +
				"background:#dc2626;color:#fff;" +
				"font-family:" + FONT + ";font-weight:700;font-size:13px;cursor:pointer;");
		}
		
		footerBar.appendChild(confirmPanel);
		
		completeSaveButton.setStyle("height:34px;padding:0 24px;border-radius:7px;border:none;" +
			"background:" + C_HEADER + ";color:#fff;font-family:" + FONT + ";" +
			"font-weight:700;font-size:13px;cursor:pointer;");
		footerBar.appendChild(completeSaveButton);
		completeSaveButton.addActionListener(this);
	
		
		root.appendChild(footerBar);

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
				//addProductLines();
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);
		
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Bill Info");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpHeaderPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		parameterPanel.setStyle("font-family:" + FONT + ";font-size:13px;padding:8px 10px;");
		row1 = rows.newRow();
		
		row1.appendCellChild(billNoLabel.rightAlign(),2);
		row1.appendCellChild(billNoField,3);
		//billNoField.addEventListener(Events.ON_CHANGE, this);
		//billNoField.addEventListener(Events.ON_OK, this);
		billNoField.addActionListener(this);
		billNoField.setRows(1);
		billNoField.setMold("select");
		KeyNamePair[] billNoFieldKeyNamePair = getBillofLoginUser();
		
		for (int i = 0; i < billNoFieldKeyNamePair.length; i++)
		{
			billNoField.appendItem(billNoFieldKeyNamePair[i].getName(), billNoFieldKeyNamePair[i]);
		}
		billNoField.setWidth("100%");
		billNoLabel.setStyle("font-weight:bold");

		row1.appendCellChild(purchaseNoLabel.rightAlign(),2);
		row1.appendCellChild(purchaseNoField,2);
		purchaseNoLabel.setStyle("font-weight:bold");
		purchaseNoField.addActionListener(this);
		purchaseNoField.setRows(1);
		purchaseNoField.setMold("select");
		KeyNamePair[] purchaseNoFieldKeyNamePair = getBillPO("");
		
		for (int i = 0; i < purchaseNoFieldKeyNamePair.length; i++)
		{
			purchaseNoField.appendItem(purchaseNoFieldKeyNamePair[i].getName(), purchaseNoFieldKeyNamePair[i]);
		}
		purchaseNoField.setEnabled(false);
		
		/*added by priyanka*/
		/*row1.appendChild(invoiceNoLabel.rightAlign());
		row1.appendChild(invoiceNoField);*/
		invoiceNoLabel.setStyle("font-weight:bold");
		invoiceNoField.addActionListener(this);
		invoiceNoField.setRows(1);
		invoiceNoField.setMold("select");
		KeyNamePair[] invoiceNoFieldKeyNamePair = getBillInv("");
		
		for (int i = 0; i < invoiceNoFieldKeyNamePair.length; i++)
		{
			invoiceNoField.appendItem(invoiceNoFieldKeyNamePair[i].getName(), invoiceNoFieldKeyNamePair[i]);
		}
		//row1.appendChild(invoiceNoLabel.rightAlign());
		//row1.appendChild(invoiceNoField);
		invoiceNoLabel.setStyle("font-weight:bold");
		invoiceNoField.addEventListener(Events.ON_CHANGE, this);
		invoiceNoField.addEventListener(Events.ON_OK, this);
		
		
		row1.appendCellChild(billSubmitDateLabel.rightAlign(),4);
		row1.appendCellChild(billSubmitDateField.getComponent(),3);
		billSubmitDateField.setReadWrite(false);
		billSubmitDateLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(expectedPayDateLabel.rightAlign(),5);
		row1.appendCellChild(expectedPayDateField.getComponent(),3);
		expectedPayDateField.setReadWrite(false);
		expectedPayDateLabel.setStyle("font-weight:bold");

		row1.appendCellChild(submittedByLabel.rightAlign(),3);
		row1.appendCellChild(submittedByField,2);
		submittedByLabel.setStyle("font-weight:bold");

		row1.appendCellChild(billAmountLabel.rightAlign(),2);
		row1.appendCellChild(billAmountField.getComponent(),2);
		billAmountField.setReadWrite(false);
		billAmountLabel.setStyle("font-weight:bold");

		caption.setStyle(captionStyle(C_HEADER));
		grpHeaderPanel.appendChild(caption);

		Caption title = new Caption("Bill Checking");
		title.setStyle(captionStyle(C_BILL));
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);

		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("width:100%;padding:6px 4px;box-sizing:border-box;");
		billPanel.appendChild(productLayout);
		
		productColRow = productRows.newRow();
		//productColRow.setSpans("1,1,1,1,2");

		productColRow.setStyle("background:#f8fafc;");
		
		productColRow.appendCellChild(cashPayLabel.rightAlign(),2);
		cashPayLabel.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(cashSelectionField,2);
		//cashSelectionField.setSelected(false);
		//cashSelectionField.addActionListener(this);	
		
		cashSelectionField.setRows(1);
		cashSelectionField.setMold("select");
		cashSelectionField.setStyle("width:90px");
		KeyNamePair[] cashSelectionFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Cash"));
		list11.add(new KeyNamePair(2, "Bank/Cheque"));
		list11.add(new KeyNamePair(3, "Invoice Financing")); //===blocked on 2021-04-12
		list11.add(new KeyNamePair(7, "Invoice Financing WHT-Bank")); //===added on 12-09-2021
		list11.add(new KeyNamePair(4, "RTGS Supplier")); //===Added on 2021-04-03 by Shusmita //Changed to Supplier on 2021-07-01 by Shusmita
		list11.add(new KeyNamePair(6, "RTGS Custom Duty")); //===Added on 2021-07-01 by Shusmita
		list11.add(new KeyNamePair(5, "BEFTN"));  //===Added on 2021-04-05 by Shusmita

		
        KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
        list11.toArray(retValue11);
        cashSelectionFieldPair=retValue11;

		for (int i = 0; i < cashSelectionFieldPair.length; i++)
		{
			cashSelectionField.appendItem(cashSelectionFieldPair[i].getName(), cashSelectionFieldPair[i]);
		}
		cashSelectionField.addActionListener(this);
		
		productColRow.appendCellChild(rfqLabel.rightAlign(),1);
		rfqLabel.addEventListener(Events.ON_CLICK, this);
		rfqLabel.setStyle("cursor: pointer; text-decoration: underline");
		
		productColRow.appendCellChild(rfqField,1);
		//rfqField.setReadonly(true);
		rfqField.setStyle("font-weight:bold;color:blue");

		/*productColRow.appendChild(rfqButton);
		String tooltiptext="Press this button to open Requisition window for details.";
		rfqButton.setTooltiptext(tooltiptext);
		rfqButton.addActionListener(this);*/
		
		productColRow.appendCellChild(rfqCommentLabel.rightAlign(),2);
		productColRow.appendCellChild(rfqCommentField,3);
		rfqCommentField.setWidth("200px");

		//productColRow = productRows.newRow();
		//productColRow.setSpans("1,1,1,1,2");
		
		productColRow.appendCellChild(reqLabel.rightAlign(),2);
		reqLabel.addEventListener(Events.ON_CLICK, this);
		reqLabel.setStyle("cursor: pointer; text-decoration: underline");
		
		productColRow.appendCellChild(reqField,1);
		//reqField.setReadonly(true);
		reqField.setStyle("font-weight:bold;color:blue");
		

		/*productColRow.appendChild(reqButton);
		String reqtooltiptext="Press this button to open Requisition window for details.";
		reqButton.setTooltiptext(reqtooltiptext);
		reqButton.addActionListener(this);*/
		
		productColRow.appendCellChild(reqCommentLabel.rightAlign(),2);
		productColRow.appendCellChild(reqCommentField,3);
		reqCommentField.setWidth("200px");
		
		//productColRow = productRows.newRow();
	//	productColRow.setSpans("1,3");
		
		productColRow.appendCellChild(poLabel.rightAlign(),1);
		poLabel.addEventListener(Events.ON_CLICK, this);
		poLabel.setStyle("cursor: pointer; text-decoration: underline");
		
		productColRow.appendCellChild(poField,1);
		//poField.setReadonly(true);
		poField.setStyle("font-weight:bold;color:blue");

		/*productColRow.appendChild(poButton);
		String potooltiptext="Press this button to open Purchase Order window for details.";
		poButton.setTooltiptext(potooltiptext);
		poButton.addActionListener(this);*/
				
		Caption title1 = new Caption("Add New MR/Service Invoice");
		title1.setStyle(captionStyle(C_ISSUE));
		grpIssuePanel.getChildren().clear();
		grpIssuePanel.appendChild(title1);

		grpIssuePanel.appendChild(issueDataListPanel);
		grpIssuePanel.appendChild(issueProductLayout);
		
		issueProductColRow =  issueProductRows.newRow();
		
		issueProductColRow.appendCellChild(mrLabel.rightAlign(),1);
		issueProductColRow.appendCellChild(mrField,1);
		mrField.addActionListener(this);
		
		mrField.setRows(1);
		mrField.setMold("select");
		mrField.setWidth("100px");
		/*KeyNamePair[] mrFieldKeyNamePair = getPOMR(0);
		
		for (int i = 0; i < mrFieldKeyNamePair.length; i++)
		{
			mrField.appendItem(mrFieldKeyNamePair[i].getName(), mrFieldKeyNamePair[i]);
		}*/
		
		issueProductColRow.appendCellChild(addMRButton,1);
		addMRButton.addActionListener(this);
		addMRButton.setStyle("height:30px;padding:0 12px;border-radius:6px;border:none;" +
			"background:" + C_ISSUE + ";color:#fff;font-weight:600;font-size:12px;cursor:pointer;");
		
		issueProductColRow.appendCellChild(invLabel.rightAlign(),1);
		issueProductColRow.appendCellChild(invField,1);
		invField.addActionListener(this);
		
		invField.setRows(1);
		invField.setMold("select");
		KeyNamePair[] invFieldKeyNamePair = getPOInv(0);
		
		for (int i = 0; i < invFieldKeyNamePair.length; i++)
		{
			invField.appendItem(invFieldKeyNamePair[i].getName(), invFieldKeyNamePair[i]);
		}
		
		issueProductColRow.appendCellChild(addInvButton,1);
		addInvButton.addActionListener(this);
		addInvButton.setStyle("height:30px;padding:0 12px;border-radius:6px;border:none;" +
			"background:" + C_ISSUE + ";color:#fff;font-weight:600;font-size:12px;cursor:pointer;");
		
		//====Added by Shusmita on 2024-09-23 for advance payment charge selection
		issueProductColRow.appendCellChild(advPayChargeLabel.rightAlign(),2);
		issueProductColRow.appendCellChild(advPayChargeField,2);
		advPayChargeField.addActionListener(this);
		advPayChargeField.setWidth("98%");
		
		advPayChargeField.setRows(1);
		advPayChargeField.setMold("select");
		KeyNamePair[] advPayChargeFieldKeyNamePair = getAdvCharge();
		
		for (int i = 0; i < advPayChargeFieldKeyNamePair.length; i++)
		{
			advPayChargeField.appendItem(advPayChargeFieldKeyNamePair[i].getName(), advPayChargeFieldKeyNamePair[i]);
		}
		//====End on 2024-09-23 for advance payment charge selection
		
		attachmentBtn = new Button("Attachment");
		attachmentBtn.setTooltiptext("Press For Attachment.");
		attachmentBtn.addEventListener(Events.ON_CLICK, this);
		attachmentBtn.setImage(ThemeManager.getThemeResource("images/Attachment24.png"));
		attachmentBtn.setStyle("height:30px;width:130px;border-radius:6px;border:1px solid " + BDR +
			";background:#fff;font-size:12px;font-weight:700;color:" + C_ISSUE + ";cursor:pointer;");
		issueProductColRow.appendCellChild(attachmentBtn,1);

		//=================+Checking Part =====

		Caption title2 = new Caption("Bill Checking");
		title2.setStyle(captionStyle(C_CHECK));
		grpbillCheck.getChildren().clear();
		grpbillCheck.appendChild(title2);

		grpbillCheck.appendChild(billCheckPanel);
		billCheckPanel.setStyle("width:100%;padding:6px 4px;box-sizing:border-box;");
		billCheckPanel.appendChild(productLayout1);
		
		productColRow1 = productRows1.newRow();
		

		/*productColRow1.appendChild(allocateButton);
		String tooltiptext="Press this button to allocate invoice with advance payment.";
		allocateButton.setTooltiptext(tooltiptext);
		allocateButton.addActionListener(this);
		allocateButton.setWidth("150px");
		allocateButton.setStyle("font-weight:bold;color:blue");;*/
		
		//============Added by Shusmita on 2019-08-27========
		//productColRow1.setSpans("2,2,1,5");
		//productColRow1.setSpans("1,1,1,1,1,2,1,2");
		productColRow1.appendCellChild(rejectLabel.rightAlign(),1);
		productColRow1.appendCellChild(rejectField,1);
		rejectField.addActionListener(this);
		
		productColRow1.appendCellChild(rejectCommentLabel.rightAlign(),3);
		productColRow1.appendCellChild(rejectCommentField,3);
		rejectCommentField.setEnabled(false);
		rejectCommentField.setWidth("98%");

		//============End by Shusmita on 2019-08-27========
		
		productColRow1.appendCellChild(supplierVatChallanLabel.rightAlign(),3);
		productColRow1.appendCellChild(supplierVatChallanField,2);
		
		supplierVatChallanField.setRows(1);
		supplierVatChallanField.setMold("select");
		supplierVatChallanField.setStyle("width:98%");
		KeyNamePair[] supplierChallanPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, "Checked"));
		list1.add(new KeyNamePair(2, "Not Applicable"));
		list1.add(new KeyNamePair(3, "Not Submitted"));

        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        supplierChallanPair=retValue1;

		for (int i = 0; i < supplierChallanPair.length; i++)
		{
			supplierVatChallanField.appendItem(supplierChallanPair[i].getName(), supplierChallanPair[i]);
		}
		supplierVatChallanField.addActionListener(this);
		
		productColRow1.appendCellChild(supplierVatChallanCommentLabel.rightAlign(),2);
		productColRow1.appendCellChild(supplierVatChallanCommentField,3);
		supplierVatChallanCommentField.setWidth("98%");
		
		productColRow1.appendCellChild(mushakLabel.rightAlign(),2);
		productColRow1.appendCellChild(mushakField,2);
		mushakField.setEnabled(false);
		mushakField.setWidth("98%");
		
		productColRow1.appendCellChild(challanIssueDateLabel.rightAlign(),3);
		productColRow1.appendCellChild(challanIssueDateField.getComponent(),3);
		challanIssueDateField.setReadWrite(false);

		productColRow1 = productRows1.newRow();
		//productColRow1.setSpans("1,1,1,1,1,2,1,2");

		productColRow1.appendCellChild(vatDeductionLabel.rightAlign(),2);
		vatDeductionLabel.setTooltiptext("VAT Deduction at Source (Without Vat Challan)");
		productColRow1.appendCellChild(vatDeductionField,2);
		       
		vatDeductionField.setRows(1);
		vatDeductionField.setMold("select");
		vatDeductionField.setStyle("width:98%");
		ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
		list2.add (new KeyNamePair(-1, "-Select-"));
		list2.add(new KeyNamePair(1, "Applicable")); //Yes
		list2.add(new KeyNamePair(2, "Not Applicable"));
		list2.add(new KeyNamePair(3, "Additional VAT")); //=====Added on 19-01-2019

        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
        list2.toArray(retValue2);
		KeyNamePair[] vatDeductionPair = null ;
		vatDeductionPair=retValue2;

		for (int i = 0; i < vatDeductionPair.length; i++)
		{
			vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
		}
		vatDeductionField.addActionListener(this);
		
		productColRow1.appendCellChild(sdeductedVatAmountLabel.rightAlign(),5);
		productColRow1.appendCellChild(sdeductedVatAmountField.getComponent(),2);
		sdeductedVatAmountField.setReadWrite(false);;
		sdeductedVatAmountField.addValueChangeListener(this);
		
		productColRow1.appendCellChild(deductedVatAmountLabel.rightAlign(),4);
		productColRow1.appendCellChild(deductedVatAmountField.getComponent(),2);
		deductedVatAmountField.addValueChangeListener(this);
		
		productColRow1.appendCellChild(vatChargeLabel.rightAlign(),1);
		productColRow1.appendCellChild(vatChargeField,3);
		vatChargeField.setRows(1);
		vatChargeField.setMold("select");
		vatChargeField.setStyle("width:98%");
		
		KeyNamePair[] vatChargeFieldPair = getVatCharge(); //getCharge("VAT");

		for (int i = 0; i < vatChargeFieldPair.length; i++)
		{
			vatChargeField.appendItem(vatChargeFieldPair[i].getName(), vatChargeFieldPair[i]);
		}
		vatChargeField.addActionListener(this);		

		productColRow1.appendCellChild(vatDeductionCommentLabel.rightAlign(),1);
		productColRow1.appendCellChild(vatDeductionCommentField,3);
		vatDeductionCommentField.setWidth("98%");

		productColRow1 = productRows1.newRow();
		
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Applicable"));//Yes
		list.add(new KeyNamePair(2, "Not Applicable"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
		
		productColRow1.appendCellChild(taxDeductionLabel.rightAlign(),2);
		taxDeductionLabel.setTooltiptext("Tax Deduction at Source at Suppliers End");
		productColRow1.appendCellChild(taxDeductionField,2);
		
		taxDeductionField.setRows(1);
		taxDeductionField.setMold("select");
		taxDeductionField.setStyle("width:98%");
		KeyNamePair[] taxDeductionPair = null ;
		taxDeductionPair=retValue;

		for (int i = 0; i < taxDeductionPair.length; i++)
		{
			taxDeductionField.appendItem(taxDeductionPair[i].getName(), taxDeductionPair[i]);
		}
		taxDeductionField.addActionListener(this);

		productColRow1.appendCellChild(sdeductedTaxAmountLabel.rightAlign(),5);
		productColRow1.appendCellChild(sdeductedTaxAmountField.getComponent(),2);
		sdeductedTaxAmountField.setReadWrite(false);;
		sdeductedTaxAmountField.addValueChangeListener(this);
				
		addTaxAmtBtn.setTooltiptext("Press this button add section wise TAX.");
		addTaxAmtBtn.addEventListener(Events.ON_CLICK, this);
		addTaxAmtBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		addTaxAmtBtn.setStyle("height:30px;width:98%;border-radius:6px;border:1px solid " + BDR +
			";background:#fff;font-size:12px;font-weight:700;color:" + C_CHECK + ";cursor:pointer;");
		productColRow1.appendCellChild(addTaxAmtBtn,6);
		addTaxAmtBtn.addActionListener(this);

		productColRow1.appendCellChild(deductedTaxAmountLabel.rightAlign(),4);
		productColRow1.appendCellChild(deductedTaxAmountField.getComponent(),2);
		deductedTaxAmountField.addValueChangeListener(this);
		deductedTaxAmountField.setReadWrite(false);
		
		/*productColRow1.appendCellChild(taxChargeLabel.rightAlign(),1);
		productColRow1.appendCellChild(taxChargeField,3);
		taxChargeField.setRows(1);
		taxChargeField.setMold("select");
		taxChargeField.setStyle("width:98%");
		KeyNamePair[] taxChargeFieldPair = getTaxCharge();//getCharge("TAX");

		for (int i = 0; i < taxChargeFieldPair.length; i++)
		{
			taxChargeField.appendItem(taxChargeFieldPair[i].getName(), taxChargeFieldPair[i]);
		}
		taxChargeField.addActionListener(this);*/

		productColRow1.appendCellChild(taxDeductionCommentLabel.rightAlign(),1);
		productColRow1.appendCellChild(taxDeductionCommentField,3);
		taxDeductionCommentField.setWidth("98%");

		//productColRow1 = productRows1.newRow();
		//productColRow1.setSpans("1,3,1,1,1,5");

	/*	productColRow1.appendChild(advanceDeductionLabel.rightAlign());
		productColRow1.appendChild(advanceDeductionField);
		
		advanceDeductionField.setRows(1);
		advanceDeductionField.setMold("select");
		advanceDeductionField.setStyle("width:80px");
		KeyNamePair[] ataxDeductionPair = null ;
		ataxDeductionPair=retValue;

		for (int i = 0; i < ataxDeductionPair.length; i++)
		{
			advanceDeductionField.appendItem(ataxDeductionPair[i].getName(), ataxDeductionPair[i]);
		}
		advanceDeductionField.addActionListener(this);

		productColRow1.appendChild(deductedAdvanceAmountLabel.rightAlign());
		productColRow1.appendChild(deductedAdvanceAmountField.getComponent());
		deductedAdvanceAmountField.setReadWrite(false);;
		deductedAdvanceAmountField.addValueChangeListener(this);*/
		
		/*productColRow1.appendChild(advChargeLabel.rightAlign());
		productColRow1.appendChild(advChargeField);
		advChargeField.setRows(1);
		advChargeField.setMold("select");
		advChargeField.setStyle("width:120px");
		KeyNamePair[] advChargeFieldPair = getCharge();

		for (int i = 0; i < advChargeFieldPair.length; i++)
		{
			advChargeField.appendItem(advChargeFieldPair[i].getName(), advChargeFieldPair[i]);
		}
		advChargeField.addActionListener(this);*/

	/*	productColRow1.appendChild(advanceDeductionCommentLabel.rightAlign());
		productColRow1.appendChild(advanceDeductionCommentField);
		advanceDeductionCommentField.setWidth("200px");*/

		productColRow1 = productRows1.newRow();
		//productColRow1.setSpans("1,1,1,1,1,2,1,2");

		productColRow1.appendCellChild(otherDeductionLabel.rightAlign(),2);
		productColRow1.appendCellChild(otherDeductionField,2);
		
		otherDeductionField.setRows(1);
		otherDeductionField.setMold("select");
		otherDeductionField.setStyle("width:98%");
		KeyNamePair[] otherDeductionPair = null ;
		otherDeductionPair=retValue;

		for (int i = 0; i < otherDeductionPair.length; i++)
		{
			otherDeductionField.appendItem(otherDeductionPair[i].getName(), otherDeductionPair[i]);
		}
		otherDeductionField.addActionListener(this);

		productColRow1.appendCellChild(otherdeductedAmountLabel.rightAlign(),4);
		productColRow1.appendCellChild(otherdeductedAmountField.getComponent(),2);
		otherdeductedAmountField.addValueChangeListener(this);
		
		productColRow1.appendCellChild(otherChargeLabel.rightAlign(),2);
		productColRow1.appendCellChild(otherChargeField,5);
		otherChargeField.setRows(1);
		otherChargeField.setMold("select");
		otherChargeField.setStyle("width:98%");
		KeyNamePair[] otherChargeFieldPair = getCharge("deduction");

		for (int i = 0; i < otherChargeFieldPair.length; i++)
		{
			otherChargeField.appendItem(otherChargeFieldPair[i].getName(), otherChargeFieldPair[i]);
		}
		otherChargeField.addActionListener(this);
		
		productColRow1.appendCellChild(otherDeductionCommentLabel.rightAlign(),2);
		productColRow1.appendCellChild(otherDeductionCommentField,5);
		otherDeductionCommentField.setWidth("98%");

		/*productColRow = productRows.newRow();
		productColRow1.setSpans("1,1,1,1,1,3");

		productColRow.appendChild(invTaxDeductionLabel.rightAlign());
		productColRow.appendChild(invTaxDeductionField);
		
		invTaxDeductionField.setRows(1);
		invTaxDeductionField.setMold("select");
		invTaxDeductionField.setStyle("width:100px");
		KeyNamePair[] onvTaxDeductionPair = null ;
		onvTaxDeductionPair=retValue;

		for (int i = 0; i < onvTaxDeductionPair.length; i++)
		{
			invTaxDeductionField.appendItem(onvTaxDeductionPair[i].getName(), onvTaxDeductionPair[i]);
		}
		invTaxDeductionField.addActionListener(this);

		productColRow.appendChild(invTaxdeductedAmountLabel.rightAlign());
		productColRow.appendChild(invTaxdeductedAmountField.getComponent());
		
		productColRow.appendChild(invTaxDeductionCommentLabel.rightAlign());
		productColRow.appendChild(invTaxDeductionCommentField);
		invTaxDeductionCommentField.setWidth("300px");*/
		
		Caption title4 = new Caption("Advance Allocation");
		title4.setStyle(captionStyle(C_ADV));
		grpAdvPanel.getChildren().clear();
		grpAdvPanel.appendChild(title4);

		grpAdvPanel.appendChild(forwardPanel);
		grpAdvPanel.appendChild(advLayout);
		
		advRow =  advRows.newRow();
		
		advRow.appendCellChild(partialAllocationLabel.rightAlign(),3);
		advRow.appendCellChild(partialAllocationField,1);

		advRow.appendCellChild(allocateButton,3);
		String tooltiptext1="Press this button to allocate invoice with advance payment.";
		allocateButton.setTooltiptext(tooltiptext1);
		allocateButton.addActionListener(this);
		allocateButton.setWidth("90px");
		allocateButton.setStyle("height:30px;border-radius:6px;border:none;" +
			"background:" + C_ADV + ";color:#fff;font-weight:700;font-size:12px;cursor:pointer;");
		
		advRow.appendCellChild(advanceDeductionLabel.rightAlign(),6);
		advRow.appendCellChild(advanceDeductionField,2);
		
		advanceDeductionField.setRows(1);
		advanceDeductionField.setMold("select");
		advanceDeductionField.setStyle("width:66px");
		KeyNamePair[] ataxDeductionPair = null ;
		ataxDeductionPair=retValue;

		for (int i = 0; i < ataxDeductionPair.length; i++)
		{
			advanceDeductionField.appendItem(ataxDeductionPair[i].getName(), ataxDeductionPair[i]);
		}
		advanceDeductionField.addActionListener(this);

		advRow.appendCellChild(deductedAdvanceAmountLabel.rightAlign(),4);
		advRow.appendCellChild(deductedAdvanceAmountField.getComponent(),2);
		deductedAdvanceAmountField.setReadWrite(false);;
		deductedAdvanceAmountField.addValueChangeListener(this);

		advRow.appendCellChild(advanceDeductionCommentLabel.rightAlign(),2);
		advRow.appendCellChild(advanceDeductionCommentField,4);
		advanceDeductionCommentField.setWidth("200px");
		
		Caption title3 = new Caption("Approval");
		title3.setStyle(captionStyle(C_FORWARD));
		grpForward.getChildren().clear();
		grpForward.appendChild(title3);

		grpForward.appendChild(forwardPanel);
		grpForward.appendChild(forwardLayout);
		
		forwardRow =  forwardRows.newRow();
		
		forwardRow.appendCellChild(forwardToLabel.rightAlign(),2);
		forwardRow.appendCellChild(forwardToField,2);
		forwardToField.setRows(1);
		forwardToField.setMold("select");
		forwardToField.setStyle("width:98%");
		/*KeyNamePair[] forwardToPair = getForward(Env.ZERO); ;

		for (int i = 0; i < forwardToPair.length; i++)
		{
			forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
		}*/
		forwardToField.addActionListener(this);
		
		forwardRow.appendCellChild(furtherQueryCheckLabel.rightAlign(),3);
		forwardRow.appendCellChild(furtherQueryCheckField,1);
		furtherQueryCheckField.addActionListener(this);
		
		forwardRow.appendCellChild(furtherQueryCommentLabel.rightAlign(),1);
		forwardRow.appendCellChild(furtherQueryCommentField,2);
		furtherQueryCommentField.setEnabled(false);
		furtherQueryCommentField.setWidth("98%");
		
		forwardRow.appendCellChild(securityDepositLabel,2);
		forwardRow.appendCellChild(securityDepositField.getComponent(),2);
		securityDepositField.addValueChangeListener(this);
		securityDepositField.setValue(Env.ZERO);
		
		forwardRow.appendCellChild(securityDepositChargeLabel.rightAlign(),1);
		forwardRow.appendCellChild(securityDepositChargeField,2);
		securityDepositChargeField.setRows(1);
		securityDepositChargeField.setMold("select");
		securityDepositChargeField.setStyle("width:98%");
		KeyNamePair[] securityDepositChargeFieldPair = getCharge("deduction");

		for (int i = 0; i < securityDepositChargeFieldPair.length; i++)
		{
			securityDepositChargeField.appendItem(securityDepositChargeFieldPair[i].getName(), securityDepositChargeFieldPair[i]);
		}
		securityDepositChargeField.addActionListener(this);
		
		forwardRow.appendCellChild(actualBillAmtLabel.rightAlign(),2);
		forwardRow.appendCellChild(actualBillAmtField,2);
		//actualBillAmtLabel.setStyle("font-weight:bold");
		//actualBillAmtField.setStyle("font-weight:bold;color:blue; font-size: 20px;");
		actualBillAmtField.setStyle(AMOUNT_STYLE);

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel
	
	//===Added by Shusmita on 2024-09-23
	private KeyNamePair[] getAdvCharge()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = " Select C_Charge_ID,name from C_Charge "
				+ " where isActive='Y' and isadvance = 'Y' and ad_client_id="+AD_Client_ID
				+" order by name "; 

		return DB.getKeyNamePairs(sql,true);
	}
	
	

	private BigDecimal getAdvancePayment()
	{
		//ArrayList payList=new ArrayList();
		BigDecimal payAmt=Env.ZERO;
		
		String sql = "Select sum(payAmt) from C_Payment "
				+ " where docstatus in ('CO','CL') and isAllocated='N' and C_Order_ID = "+C_Order_ID
				;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){	
				if(rs.getBigDecimal(1) != null)
					payAmt=rs.getBigDecimal(1);
				//payList.add(C_Payment_ID);
			}
			/*rs.close();
			pstmt.close();*/
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return payAmt;
	}

	private KeyNamePair[] getCharge(String name)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		// === isActive='Y is added == Changed by shusmita on 29-08-2019  to_tsvector('simple',name)@@ to_tsquery('simple','"+name.toLowerCase()+"') "+"
		//String sql = " Select C_Charge_ID,name from C_Charge where isActive='Y' and to_tsvector('simple',name)@@ to_tsquery('simple','"+name.toLowerCase()+"') "+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
		String sql = "";
		if(name.equals("deduction")){
			//sql = " Select C_Charge_ID,name from C_Charge where isActive='Y' and ad_client_id="+AD_Client_ID+" order by name "; 

			sql = " Select M_Product_ID,name from M_Product where producttype='S' and isActive='Y' and ad_client_id="+AD_Client_ID+" order by name "; 
		}
		else{
			//sql = " Select C_Charge_ID,name from C_Charge where isActive='Y' and to_tsvector('simple',name)@@ to_tsquery('simple','"+name.toLowerCase()+"') "+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'

			sql = " Select M_Product_ID,name from M_Product where isActive='Y' and to_tsvector('simple',name)@@ to_tsquery('simple','"+name.toLowerCase()+"') "+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
		}
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getBillofLoginUser ()
	{
		int LoginUser_ID=Env.getAD_User_ID(Env.getCtx());
		String sql = " Select T_Bill_Checking_ID,b.documentno||' - '||bill_number||(case  when billType like 'Advance%'  then '[Advance Payment]' when billType like 'MPF%' then '['||billType||']' when billType like 'Supplier%' then '[Supplier Payment]' else '' end ) "
				+ " ||' ['||(case when b.C_Order_ID is not null and b.C_Order_ID > 0 then bp.value ||'-'||bp.name "
				+ " when b.C_Invoice_ID is not null and b.C_Invoice_ID > 0 then ibp.value ||'-'|| ibp.name when b.C_BPartner_ID > 0 then  bbp.value ||'-'|| bbp.name else '' end) ||']['||split_part(E_Payment_date::text,' ',1)||']' "
				+ " || (case when b.docstatus='NA' then '[ For Correction ]' else '' end)  as bpname "
				+ " from T_Bill_Checking b "
				+ " left join C_Order o on (o.C_Order_ID = b.C_Order_ID)"
				+ " left join C_BPartner bp on (bp.C_BPartner_ID=o.C_BPartner_ID)"
				+ " left join C_Invoice i on (i.C_Invoice_ID = b.C_Invoice_ID)"
				+ " left join C_BPartner ibp on (ibp.C_BPartner_ID=i.C_BPartner_ID)"
				+ " left join C_BPartner bbp on (bbp.C_BPartner_ID=b.C_BPartner_ID)"
				+ " where b.docstatus in ('NA','DR') and reSubmit='N' " //and checked_date is  null "
				+ " and Checked_By_ID = "+LoginUser_ID
				 +" order by E_Payment_date,bill_number";;

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getBillPO (String bill_no)
	{
		String sql = " Select po.C_Order_ID,po.documentno "
				+ " from T_Bill_Checking bc"
				+ " join C_Order po on (po.C_Order_ID=bc.C_Order_ID)"
				+ " Where bc.isActive='Y'"
				//+ " and bc.bill_number='"+bill_no+"'"
				+ " and bc.T_Bill_Checking_ID="+T_Bill_Checking_ID
				+ " order by po.documentno ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getBillInv (String bill_no)
	{
		/*String sql = " Select po.C_Invoice_ID,po.documentno "
				+ " from T_Bill_Checking bc"
				+ " join C_Invoice po on (po.C_Invoice_ID=bc.C_Invoice_ID)"
				+ " Where bc.isActive='Y'"
				//+ " and bc.bill_number='"+bill_no+"'"
				+ " and bc.T_Bill_Checking_ID="+T_Bill_Checking_ID
				+ " order by po.documentno ";*/
		String sql = " Select C_Invoice_ID,documentno || '['||grandtotal||']'"
				+ " from C_Invoice i"
				+" join C_Doctype dt on (dt.C_Doctype_ID=i.C_Doctype_ID) "
				+ " Where isPaid='N' and docstatus in ('CO','CL') and dt.docbasetype='API' and (C_Order_ID is null or C_Order_ID <= 0 )"
				+ " and C_BPartner_ID= (Select C_BPartner_ID from T_Bill_Checking where T_Bill_Checking_ID= "+T_Bill_Checking_ID+") "
				+"	and C_Invoice_ID not in (Select bm.C_Invoice_ID from T_Bill_Checking bc,T_Bill_MR bm "
				+ " where bc.T_Bill_Checking_ID=bm.T_Bill_Checking_ID and bc.T_Bill_Checking_ID!="+T_Bill_Checking_ID
				+ " and bc.C_BPartner_ID=(Select C_BPartner_ID from T_Bill_Checking where T_Bill_Checking_ID= "+T_Bill_Checking_ID+") " 
				+" and bc.docstatus != 'IN' and bm.C_Invoice_ID is not null"
				+ "	and (case when bc.docstatus in ('CO','CL') and bc.ispaymentcreated='Y' then false else true end)"  //===added on 2020-01-22
				+ ") " 
				+ " and i.AD_Org_ID= (Select AD_Org_ID from T_Bill_Checking where T_Bill_Checking_ID= "+T_Bill_Checking_ID+") " //======Added by shusmita on 05-08-2019
				+ " order by documentno ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	
	
	private KeyNamePair[] getPOInv (int order_id)
	{
		String sql = " Select distinct inv.C_Invoice_ID,inv.documentno||' - '||inv.grandtotal as docno"
				+ " from C_Order po"
				+ " join C_Invoice inv on (po.C_Order_ID=inv.C_Order_ID)"
				+ " join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)"
				+"  join C_Doctype dt on (dt.C_Doctype_ID=inv.C_Doctype_ID) "
				+ " Where inv.docstatus in ('CO','CL') and inv.ispaid='N' and dt.docbasetype='API' and po.C_Order_ID="+order_id
				+ " and invl.M_InoutLine_ID is null "
				+"	and inv.C_Invoice_ID not in (Select bm.C_Invoice_ID from T_Bill_Checking bc,T_Bill_MR bm where bc.T_Bill_Checking_ID=bm.T_Bill_Checking_ID and bc.T_Bill_Checking_ID!="+T_Bill_Checking_ID+" and bc.C_Order_ID="+order_id 
				+" and bc.docstatus != 'IN' and bm.C_Invoice_ID is not null"
				+ " and (case when bc.docstatus in ('CO','CL') and bc.ispaymentcreated='Y' then false else true end)"  //===added on 2020-01-22\n" + 
				+") "
				+ " order by docno ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getForward (BigDecimal billAmount)
	{
		String sql = "";
		//if(billAmount.compareTo(Env.ZERO) > 0){
			sql = " Select usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else (bp.value||'-'||bp.name||'-'||(case when jb.name is not null then jb.name else '' end)) end as supervisor"
					+ " from T_DocWiseSupervisor ds"
					+ " join AD_User usr on (usr.AD_User_ID = ds.supervisor_id)"
					+ " join C_Doctype dt on (ds.C_Doctype_ID=dt.C_Doctype_ID) "
					+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
					+ " left join HR_Employee emp on (emp.C_BPartner_ID=bp.C_BPartner_ID)"
					+ " left join HR_Job jb on (emp.HR_Job_ID=jb.HR_Job_ID) "
					+ " where ((limit_minamt is null and limit_maxamt is null) or ( "+billAmount+" between limit_minamt and limit_maxamt))"
					+ " and ds.isActive='Y' and dt.name like 'Bill Checking'"
					+ " and ds.ad_user_id= "+AD_User_ID
					;
					//+ " order by po.documentno ";
		//}
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getPOMR (int order_id)
	{
		String sql = " Select distinct io.M_InOut_ID,io.documentno||' - '||io.trackingno||' - '||inv.grandtotal as docno "
				+ " from C_Order po"
				+ " join M_InOut io on (po.C_Order_ID=io.C_Order_ID)"
				+ " join M_InOutLine iol on (iol.M_InOut_ID=io.M_InOut_ID)"
				+ " join C_InvoiceLine invl on (invl.M_InOutLine_ID=iol.M_InOutLine_ID)"
				+ " join C_Invoice inv on (invl.C_Invoice_ID=inv.C_Invoice_ID)"
				+ " Where po.C_Order_ID="+order_id +" and  io.C_Order_ID="+order_id +" and  inv.C_Order_ID="+order_id +" and io.docstatus in ('CO','CL') and inv.docstatus in ('CO','CL') and inv.ispaid='N' "
				+"	and inv.C_Invoice_ID not in (Select bm.C_Invoice_ID from T_Bill_Checking bc,T_Bill_MR bm where bc.T_Bill_Checking_ID=bm.T_Bill_Checking_ID  and bc.T_Bill_Checking_ID!="+T_Bill_Checking_ID+" and bc.C_Order_ID="+order_id +" and bc.docstatus != 'IN' and bm.C_Invoice_ID is not null "
				+ " and (case when bc.docstatus in ('CO','CL') and bc.ispaymentcreated='Y' then false else true end)" //===added on 2020-07-15
				+ " )"  
				+ " order by docno ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private ArrayList getBillMR()
	{
		ArrayList billMRList=new ArrayList();
		int bill_mr_id=0;
		
		String sql = "Select T_Bill_MR_ID from T_Bill_MR "
				+ " where isActive='Y' and T_Bill_Checking_ID = "+T_Bill_Checking_ID
				;

		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){	
				bill_mr_id=rs.getInt(1);
				billMRList.add(bill_mr_id);
			}
			//rs.close();
			//pstmt.close();
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return billMRList;
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e
	 *            event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();
		
		/*added by priyanka*/
		if(source == invoiceNoField)
		{
			C_Invoice_ID=0;
			ListItem listitemproduct = invoiceNoField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				C_Invoice_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			if(C_Invoice_ID > 0){
				addReceiveLines();
				addDisplay("",0,C_Invoice_ID,0);
			}
			/*String inv_no=invoiceNoField.getValue();
			if(inv_no != null)
			{
				String sql=" Select C_Invoice_ID from C_Invoice " +
						" where documentno='"+inv_no+"'" +
						" And isSoTrx='N' and docstatus in ('CO','CL')";
				
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
			
						C_Invoice_ID=rs.getInt(1);
					}
					rs.close();
					pstmt.close();
				} catch (SQLException e1) {
					log.log(Level.SEVERE, sql.toString(), e1);
				}
				
				if(C_Invoice_ID <= 0){
					FDialog.error(m_WindowNo, form, "Error","Enter valid invoice no.");
					return;
				}
				addDisplay("",0,C_Invoice_ID,0);
			}*/
		}
		else if(source == billNoField){
			taxAmtList.clear();
			T_Bill_Checking_ID=0;
			C_Order_ID=0;
			C_Invoice_ID=0;
			
			supplierVatChallanCheck_ID=0;
			vatDeductionCheck_ID =0;			
			taxDeductionCheck_ID =0; 
			advanceDeductionCheck_ID =0; 
			otherDeductionCheck_ID =0; 

			bpField.setValue("");
			billSubmitDateField.setValue("");
			billAmountField.setValue(null);
			actualBillAmtField.setValue(null);
			expectedPayDateField.setValue(null);
			rfqField.setValue("");
			rfqCommentField.setValue("");
			reqField.setValue("");
			rfqCommentField.setValue("");
			supplierVatChallanField.setValue(null);
			supplierVatChallanCommentField.setValue("");
			vatDeductionField.setValue(null);
			vatDeductionCommentField.setValue("");
			deductedVatAmountField.setValue("0.0");
			taxDeductionField.setValue(null);
			taxDeductionCommentField.setValue("");
			deductedTaxAmountField.setValue("0.0");
			advanceDeductionField.setValue(null);
			advanceDeductionCommentField.setValue("");
			deductedAdvanceAmountField.setValue("0.0");
			sdeductedTaxAmountField.setValue("0.0");
			sdeductedVatAmountField.setValue("0.0");
			sdeductedTaxAmountLabel.setValue("Deducted TAX Amount (System Value: 0.00)");
			sdeductedVatAmountLabel.setValue("Deducted VAT Amount (System Value: 0.00)");
			otherDeductionField.setValue(null);
			otherDeductionCommentField.setValue("");
			otherdeductedAmountField.setValue(Env.ZERO);
			vat_Charge_ID=0;
			vatChargeField.setValue(null);
			tax_Charge_ID=0;
			taxChargeField.setValue(null);
			other_Charge_ID=0;
			otherChargeField.setValue(null);			
			invoiceNoField.setValue("");
			poField.setValue("");
			
			submittedByField.setValue("");;
			otherdeductedAmountField.setReadWrite(true);
			otherDeductionCommentLabel.setStyle("color:black");
			advanceDeductionCommentLabel.setStyle("color:black");
			//deductedTaxAmountField.setReadWrite(true);
			taxDeductionCommentLabel.setStyle("color:black");
			deductedVatAmountField.setReadWrite(true);
			vatDeductionCommentLabel.setStyle("color:black");
			supplierVatChallanCommentLabel.setStyle("color:black");
			
			furtherQueryCheckField.setChecked(false);
			furtherQueryCommentField.setValue("");
			furtherQueryCommentField.setEnabled(false);
			
			vatDeductionField.setValue(null);
			taxDeductionField.setSelectedIndex(-1);
			supplierVatChallanField.setSelectedIndex(-1);
			vatDeductionCommentField.setValue("");
			taxDeductionCommentField.setValue("");	
			supplierVatChallanCommentField.setValue("");
			supplierVatChallanCheck_ID=0;
			vatDeductionCheck_ID =0;			
			taxDeductionCheck_ID =0;	
			advanceDeductionCheck_ID =0; 
			advanceDeductionField.setSelectedIndex(-1);
			advanceDeductionCommentField.setValue("");
			vatChargeField.setEnabled(true);
			taxChargeField.setEnabled(true);
			
			purchaseNoField.removeAllItems();
			invoiceNoField.removeAllItems();
			invField.removeAllItems();
			mrField.removeAllItems();
			cashSelectionField.setValue(null) ; //setSelected(false); //===close on 2020
			paymentType_ID=0;
			
			mushakField.setValue("");
			challanIssueDateField.setValue(null);
			
			ListItem listitemproduct = billNoField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				T_Bill_Checking_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			/*String bill_no=billNoField.getValue();
			int bill_check_id=0;
			String sql=" Select T_Bill_Checking_ID from T_Bill_Checking " +
					" where bill_number='"+bill_no+"'" ;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
		
					bill_check_id=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql.toString(), e1);
			}
			
			if(bill_check_id <= 0){
				FDialog.error(m_WindowNo, form, "Error","This bill number does not exist.");
				return;
			}*/
			KeyNamePair[] purchaseNoFieldKeyNamePair = getBillPO("");
			
			for (int i = 0; i < purchaseNoFieldKeyNamePair.length; i++)
			{
				purchaseNoField.appendItem(purchaseNoFieldKeyNamePair[i].getName(), purchaseNoFieldKeyNamePair[i]);
				if(purchaseNoFieldKeyNamePair!=null && purchaseNoFieldKeyNamePair.length ==2 && i==1)
				{	
					purchaseNoField.setSelectedIndex(i);
					C_Order_ID=purchaseNoFieldKeyNamePair[i].getKey();
				}
			}
			
			if(C_Order_ID > 0){
				invLabel.setValue("Invoice No ");	
			}
			else{
				invLabel.setValue("Service Invoice No");
			}
			
			addReceiveLines();
			if(T_Bill_Checking_ID > 0){
				X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
				//cashSelectionField.setSelected(billCheck.IsCash()); //===close on 23-03-2020
				
				mushakField.setValue(billCheck.getmushak());
				challanIssueDateField.setValue(billCheck.getchallanIssueDate());
				
				if(billCheck.getBill_Payment_Type() != null && !billCheck.getBill_Payment_Type().equals("")) {
					cashSelectionField.setValue(billCheck.getBill_Payment_Type());//====Added on 2022-06-14 by Shusmita
					if(billCheck.getBill_Payment_Type().equals("Cash")) {
						//cashSelectionField.setSelectedIndex(1);
						paymentType_ID=1;
					}
					else if(billCheck.getBill_Payment_Type().equals("Bank/Cheque")) {
						//cashSelectionField.setSelectedIndex(2);
						paymentType_ID=2;
					}
					else if(billCheck.getBill_Payment_Type().equals("Invoice Financing")) {
						//cashSelectionField.setSelectedIndex(3);
						paymentType_ID=3;
					}
					//===Added on 2021-04-03 by Shusmita
					else if(billCheck.getBill_Payment_Type().equals("RTGS") || billCheck.getBill_Payment_Type().equals("RTGS Supplier")) {
						//cashSelectionField.setSelectedIndex(4);
						paymentType_ID=4;
					}
					//======Added on 2021-07-01===
					else if(billCheck.getBill_Payment_Type().equals("RTGS Custom Duty")) {
						//cashSelectionField.setSelectedIndex(4);
						paymentType_ID=6;
					}
					else if(billCheck.getBill_Payment_Type().equals("BEFTN")) {
						//cashSelectionField.setSelectedIndex(5);
						paymentType_ID=5;
					}
					//=====Added on 2021-09-12
					else if(billCheck.getBill_Payment_Type().equals("Invoice Financing WHT-Bank")) {
						//cashSelectionField.setSelectedIndex(7);
						paymentType_ID=7;
					}
					
				}
				else {
					if(billCheck.IsCash()) {
						cashSelectionField.setSelectedIndex(1);
						paymentType_ID=1;
					}
					else {
						cashSelectionField.setSelectedIndex(2);
						paymentType_ID=2;
					}
					
				}
				
				
				if(billCheck.isAdvancePayment() == false && (billCheck.getbillType() == null || !billCheck.getbillType().contains("MPF Payment"))){
					
					if(C_Order_ID <= 0){ //=============newly added after going live on 2019-07-03
						KeyNamePair[] invoiceNoFieldKeyNamePair = getBillInv("");
						
						for (int i = 0; i < invoiceNoFieldKeyNamePair.length; i++)
						{
							invoiceNoField.appendItem(invoiceNoFieldKeyNamePair[i].getName(), invoiceNoFieldKeyNamePair[i]);
							invField.appendItem(invoiceNoFieldKeyNamePair[i].getName(), invoiceNoFieldKeyNamePair[i]);
							/*if(invoiceNoFieldKeyNamePair!=null && invoiceNoFieldKeyNamePair.length ==2 && i==1)
							{	
								invoiceNoField.setSelectedIndex(i);
								C_Invoice_ID=invoiceNoFieldKeyNamePair[i].getKey();
							}*/
						}
					}
		
					if(C_Order_ID > 0){
						KeyNamePair[] invFieldKeyNamePair = getPOInv(C_Order_ID);
						
						for (int i = 0; i < invFieldKeyNamePair.length; i++)
						{
							invField.appendItem(invFieldKeyNamePair[i].getName(), invFieldKeyNamePair[i]);
						}
					}
					if(C_Order_ID > 0){
						KeyNamePair[] mrFieldKeyNamePair = getPOMR(C_Order_ID);;
						
						for (int i = 0; i < mrFieldKeyNamePair.length; i++)
						{
							mrField.appendItem(mrFieldKeyNamePair[i].getName(), mrFieldKeyNamePair[i]);
						}
						MOrder po=new MOrder (Env.getCtx(),C_Order_ID,null);
						poField.setValue(po.getDocumentNo());
					}
				}
				else{
					vatDeductionField.setValue("Not Applicable");
					taxDeductionField.setSelectedIndex(2);
					supplierVatChallanField.setSelectedIndex(2);
					vatDeductionCommentField.setValue("No Need For Advance Payment");
					taxDeductionCommentField.setValue("No Need For Advance Payment");	
					supplierVatChallanCommentField.setValue("No Need For Advance Payment");
					supplierVatChallanCheck_ID=2;
					vatDeductionCheck_ID =2;			
					taxDeductionCheck_ID =2;	
					advanceDeductionCheck_ID =2; 
					advanceDeductionField.setSelectedIndex(2);
					advanceDeductionCommentField.setValue("No Need For Advance Payment");
					vatChargeField.setEnabled(false);
					taxChargeField.setEnabled(false);
				}
				
			}
			
			//==================
			if(T_Bill_Checking_ID > 0){
				X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
				MInvoice inv=new MInvoice(Env.getCtx(),billCheck.getC_Invoice_ID(),null);
				C_Invoice_ID=billCheck.getC_Invoice_ID();
				if(C_Invoice_ID > 0){
					invoiceNoField.setValue(inv.getDocumentNo()+"["+inv.getGrandTotal()+"]");					
				}
				
				MBPartner bp=new MBPartner(Env.getCtx(),inv.getC_BPartner_ID(),null);
				MOrg org=new MOrg (Env.getCtx(),inv.getAD_Org_ID(),null);
				
				bpField.setValue(bp.getValue()+"-"+bp.getName());
				billSubmitDateField.setValue(billCheck.getB_Submit_date());
				billAmountField.setValue(""+billCheck.getAmount());
				expectedPayDateField.setValue(billCheck.getE_Payment_date());
				partialAllocationField.setSelected(billCheck.ispartialAdvAllocation());
				
				if(billCheck.getSubmitted_By_ID() > 0){
					MUser usr=new MUser(Env.getCtx(),billCheck.getSubmitted_By_ID(),null);
					submittedByField.setValue(""+usr.getName());
				}

				if(billCheck.getC_RfQ_ID() > 0){
					MRfQ rfq=new MRfQ(Env.getCtx(),billCheck.getC_RfQ_ID(),null);
					rfqField.setValue(rfq.getDocumentNo());
				}
				rfqCommentField.setValue(billCheck.getRfqcmnt());

				if(billCheck.getM_Requisition_ID() > 0){
					MRequisition req=new MRequisition(Env.getCtx(),billCheck.getM_Requisition_ID(),null);
					reqField.setValue(req.getDocumentNo());
				}
				rfqCommentField.setValue(billCheck.getPRCmnt());
				if(billCheck.getS_Challan() != null){
					if(billCheck.getS_Challan().equals("C")) {
						supplierVatChallanCheck_ID=1;
						supplierVatChallanField.setSelectedIndex(1);
						supplierVatChallanCommentLabel.setStyle("color:black");
						vatDeductionField.removeAllItems();
						ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
						list2.add (new KeyNamePair(-1, "-Select-"));
						//list2.add(new KeyNamePair(1, "Yes"));
						list2.add(new KeyNamePair(2, "Not Applicable"));
						list2.add(new KeyNamePair(3, "Additional VAT")); //=====Added on 19-01-2019

				        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
				        list2.toArray(retValue2);
						KeyNamePair[] vatDeductionPair = null ;
						vatDeductionPair=retValue2;

						for (int i = 0; i < vatDeductionPair.length; i++)
						{
							vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
						}
					}
					if(billCheck.getS_Challan().equals("NA")) {
						supplierVatChallanCheck_ID=2;
						supplierVatChallanField.setSelectedIndex(2);
						supplierVatChallanCommentLabel.setStyle("color:red");
						vatDeductionField.removeAllItems();
						ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
						list2.add (new KeyNamePair(-1, "-Select-"));
						//list2.add(new KeyNamePair(1, "Applicable")); //Yes
						list2.add(new KeyNamePair(2, "Not Applicable"));
						//list2.add(new KeyNamePair(3, "Additional VAT")); //=====Added on 19-01-2019

				        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
				        list2.toArray(retValue2);
						KeyNamePair[] vatDeductionPair = null ;
						vatDeductionPair=retValue2;

						for (int i = 0; i < vatDeductionPair.length; i++)
						{
							vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
						}
					}
					if(billCheck.getS_Challan().equals("NS")) {
						supplierVatChallanCheck_ID=3;
						supplierVatChallanField.setSelectedIndex(3);
						supplierVatChallanCommentLabel.setStyle("color:red");
						vatDeductionField.removeAllItems();
						ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
						list2.add (new KeyNamePair(-1, "-Select-"));
						list2.add(new KeyNamePair(1, "Applicable")); //Yes
						list2.add(new KeyNamePair(2, "Not Applicable"));
						//list2.add(new KeyNamePair(3, "Additional VAT")); //=====Added on 19-01-2019

				        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
				        list2.toArray(retValue2);
						KeyNamePair[] vatDeductionPair = null ;
						vatDeductionPair=retValue2;

						for (int i = 0; i < vatDeductionPair.length; i++)
						{
							vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
						}
					}
				}
				if(billCheck.getSCcmnt() != null)
					supplierVatChallanCommentField.setValue(billCheck.getSCcmnt());
				
				if(billCheck.getBill_Vat_Deduction() != null){
					if(billCheck.getBill_Vat_Deduction().equals("Y")){
						vatDeductionCheck_ID =1;			
						vatDeductionField.setSelectedIndex(1);
						deductedVatAmountField.setReadWrite(true);
						vatDeductionCommentLabel.setStyle("color:black");
						vatChargeField.setEnabled(true);
					}
					if(billCheck.getBill_Vat_Deduction().equals("NA")){
						vatDeductionCheck_ID =2;
						//vatDeductionField.setSelectedIndex(2);
						if(billCheck.getS_Challan() != null && (billCheck.getS_Challan().equals("C") || billCheck.getS_Challan().equals("NS")) ) 
							vatDeductionField.setSelectedIndex(1);
						if(billCheck.getS_Challan() != null && (billCheck.getS_Challan().equals("NS")) ) 
							vatDeductionField.setSelectedIndex(2);
						if(billCheck.getS_Challan() != null && (billCheck.getS_Challan().equals("NA")) ) 
							vatDeductionField.setSelectedIndex(1);
						deductedVatAmountField.setReadWrite(false);
						vatDeductionCommentLabel.setStyle("color:red");
						
						vat_Charge_ID=0;
						vatChargeField.setValue(null);
						vatChargeField.setEnabled(false);
					}
					if(billCheck.getBill_Vat_Deduction().equals("AV")){
						vatDeductionCheck_ID =3;
						//vatDeductionField.setSelectedIndex(3);
						if(billCheck.getS_Challan() != null && billCheck.getS_Challan().equals("C")) 
							vatDeductionField.setSelectedIndex(2);
						if(billCheck.getS_Challan() != null && billCheck.getS_Challan().equals("NA")) 
							vatDeductionField.setSelectedIndex(3);
						deductedVatAmountField.setReadWrite(true);
						vatDeductionCommentLabel.setStyle("color:black");

					}
				}
				if(billCheck.getVatDedCmnt() != null)
					vatDeductionCommentField.setValue(billCheck.getVatDedCmnt());
				deductedVatAmountField.setValue(billCheck.getDeductedVatamnt());
				sdeductedVatAmountField.setValue(billCheck.getsDeductedVatAmount());

				if(billCheck.getBill_Tax_Deduction() != null){
					if(billCheck.getBill_Tax_Deduction().equals("Y")){
						taxDeductionCheck_ID =1; 
						taxDeductionField.setSelectedIndex(1);
						//deductedTaxAmountField.setReadWrite(true);
						taxDeductionCommentLabel.setStyle("color:black");
						taxChargeField.setEnabled(true);
					}
					if(billCheck.getBill_Tax_Deduction().equals("NA")){
						taxDeductionCheck_ID =2; 
						taxDeductionField.setSelectedIndex(2);
						deductedTaxAmountField.setReadWrite(false);
						taxDeductionCommentLabel.setStyle("color:red");
						
						tax_Charge_ID=0;
						taxChargeField.setValue(null);
						taxChargeField.setEnabled(false);
					}
				}	
				if(billCheck.getTaxDedcmnt() != null)
					taxDeductionCommentField.setValue(billCheck.getTaxDedcmnt());
				deductedTaxAmountField.setValue(billCheck.getDeductedTaxAmount());
				sdeductedTaxAmountField.setValue(billCheck.getsDeductedTaxAmount());
				
				if(billCheck.getAdvance_Deduction() != null){
					if(billCheck.getAdvance_Deduction().equals("Y")){
						advanceDeductionCheck_ID =1; 
						advanceDeductionField.setSelectedIndex(1);
						advanceDeductionCommentLabel.setStyle("color:black");
					}
					if(billCheck.getAdvance_Deduction().equals("NA")){
						advanceDeductionCheck_ID =2; 
						advanceDeductionField.setSelectedIndex(2);
						advanceDeductionCommentLabel.setStyle("color:red");
					}
				}

				advanceDeductionCommentField.setValue(billCheck.getAdDedcmnt());
				deductedAdvanceAmountField.setValue(billCheck.getDeductedAdvancedamount());
				
				if(billCheck.getPurchase_Deduction() != null){
					if(billCheck.getPurchase_Deduction().equals("Y")){
						otherDeductionCheck_ID =1; 
						otherDeductionField.setSelectedIndex(1);
						otherdeductedAmountField.setReadWrite(true);
						otherDeductionCommentLabel.setStyle("color:black");
						otherChargeField.setEnabled(true);
					}
					if(billCheck.getPurchase_Deduction().equals("NA")){
						otherDeductionCheck_ID =2;
						otherDeductionField.setSelectedIndex(2);
						otherdeductedAmountField.setReadWrite(false);
						otherDeductionCommentLabel.setStyle("color:red");
						
						other_Charge_ID=0;
						otherChargeField.setValue(null);
						otherChargeField.setEnabled(false);
					}
				}
				
				otherDeductionCommentField.setValue(billCheck.getPurDedcmnt());
				otherdeductedAmountField.setValue(billCheck.getPurchase_Amt());
				
				/*if(billCheck.getvat_Charge_ID() > 0){
					vat_Charge_ID=billCheck.getvat_Charge_ID();
					MCharge chrg=new MCharge(Env.getCtx(),billCheck.getvat_Charge_ID(),null);
					vatChargeField.setValue(chrg.getName());
				}
				if(billCheck.gettax_Charge_ID() > 0){
					tax_Charge_ID=billCheck.gettax_Charge_ID();
					MCharge chrg=new MCharge(Env.getCtx(),billCheck.gettax_Charge_ID(),null);
					taxChargeField.setValue(chrg.getName());
				}
				if(billCheck.getother_Charge_ID() > 0){
					other_Charge_ID=billCheck.getother_Charge_ID();
					MCharge chrg=new MCharge(Env.getCtx(),billCheck.getother_Charge_ID(),null);
					otherChargeField.setValue(chrg.getName());
				}*/
				
				if(billCheck.getvatProd_ID() > 0){
					vat_Charge_ID=billCheck.getvatProd_ID();
					MProduct chrg=new MProduct(Env.getCtx(),billCheck.getvatProd_ID(),null);
					vatChargeField.setValue(chrg.getName());
				}
				if(billCheck.gettaxProd_ID() > 0){
					tax_Charge_ID=billCheck.gettaxProd_ID();
					MProduct chrg=new MProduct(Env.getCtx(),billCheck.gettaxProd_ID(),null);
					taxChargeField.setValue(chrg.getName());
				}
				if(billCheck.getotherProd_ID() > 0){
					other_Charge_ID=billCheck.getotherProd_ID();
					MProduct chrg=new MProduct(Env.getCtx(),billCheck.getotherProd_ID(),null);
					otherChargeField.setValue(chrg.getName());
				}
				
				if(billCheck.supplierQueryCheck()){
					furtherQueryCheckField.setChecked(billCheck.supplierQueryCheck());
					furtherQueryCommentField.setValue(billCheck.getsupplierQuery());
					furtherQueryCommentField.setEnabled(true);
				}
				
				//==============Added by Shusmita on 2019-10-06
				securityDepositField.setValue(billCheck.getSD_Amount());
				/*if(billCheck.getSD_Charge_ID() > 0){
					securityDeposit_Charge_ID=billCheck.getSD_Charge_ID();
					MCharge chrg=new MCharge(Env.getCtx(),billCheck.getSD_Charge_ID(),null);
					securityDepositChargeField.setValue(chrg.getName());
				}*/
				if(billCheck.getSDProd_ID() > 0){
					securityDeposit_Charge_ID=billCheck.getSDProd_ID();
					MProduct chrg=new MProduct(Env.getCtx(),billCheck.getSDProd_ID(),null);
					securityDepositChargeField.setValue(chrg.getName());
				}
				//==============End by Shusmita on 2019-10-06
				
				//===Added by Shusmita on 2024-09-23
				if(billCheck.getadvPay_Charge_ID() > 0){
					advPayCharge_ID=billCheck.getadvPay_Charge_ID();
					MCharge chrg=new MCharge(Env.getCtx(),billCheck.getadvPay_Charge_ID(),null);
					advPayChargeField.setValue(chrg.getName());
				}
				//===End on 2024-09-23
				
				if(C_Order_ID > 0){
					PreparedStatement pstmt = null;
					ResultSet rs = null;
					
					String sql1 = " Select distinct r.c_rfq_id,r.documentno,mr.m_requisition_id,mr.documentno as reqno,o.c_order_id " +
							  " from c_order o " +
							 // " join c_invoice i on (o.c_order_id = i.c_order_id) " +
							  " left join c_rfqline rl on (o.c_order_id = rl.c_order_id) " +
							  " left join c_rfq r on (r.c_rfq_id = rl.c_rfq_id) " +
							  "	left join m_requisitionline mrl on (mrl.m_requisitionline_id = rl.m_requisitionline_id) " +
							  " left join m_requisition mr on (mr.m_requisition_id = mrl.m_requisition_id)  "+
							  " where o.c_order_id ="+C_Order_ID;
					try {
						pstmt = DB.prepareStatement(sql1.toString(), null);
						rs = pstmt.executeQuery();
						while (rs.next()) {
							c_rfq_id = rs.getInt(1);
							req_id = rs.getInt(3);
							rfqField.setValue(rs.getString(2));
							reqField.setValue(rs.getString(4));
	
						}
						//rs.close();
						//pstmt.close();
					} catch (SQLException e1) {
						log.log(Level.SEVERE, sql1.toString(), e1);
					}
					finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
				}
				
				ArrayList bill_mr=getBillMR();
				if(bill_mr != null && bill_mr.size() > 0){
					if(m_selectionList==null || m_selectionList.size() <= 0){
						addReceiveLines();
					}
					for(int i=0;i<bill_mr.size();i++){
						int T_Bill_MR_ID=(Integer)bill_mr.get(i);
						X_T_Bill_MR bmr=new X_T_Bill_MR(Env.getCtx(),T_Bill_MR_ID,null);
						String challan_no=bmr.getDocumentNo();
						int mr_id=bmr.getM_InOut_ID();
						int inv_id=bmr.getC_Invoice_ID();
						
						addDisplay(challan_no,mr_id,inv_id,T_Bill_MR_ID);
					}
					getActualBillAmt();					
				}
				
				if(billCheck.isAdvancePayment()){
					getActualBillAmt();	
				}
			}
			else{
				//FDialog.error(m_WindowNo, form, "Error","Enter valid bill no.");
				//return;
			}
			//====
			
			/*if(C_Order_ID > 0){
				
				if(T_Bill_Checking_ID > 0){
					X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
					MOrder ordr=new MOrder(Env.getCtx(),billCheck.getC_Order_ID(),null);
					
					MBPartner bp=new MBPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
					MOrg org=new MOrg (Env.getCtx(),ordr.getAD_Org_ID(),null);
					
					bpField.setValue(bp.getValue()+"-"+bp.getName());
					billSubmitDateField.setValue(billCheck.getB_Submit_date());
					billAmountField.setValue(""+billCheck.getAmount());
					expectedPayDateField.setValue(billCheck.getE_Payment_date());
					partialAllocationField.setSelected(billCheck.ispartialAdvAllocation());
					
					if(billCheck.getC_RfQ_ID() > 0){
						MRfQ rfq=new MRfQ(Env.getCtx(),billCheck.getC_RfQ_ID(),null);
						rfqField.setValue(rfq.getDocumentNo());
					}
					rfqCommentField.setValue(billCheck.getRfqcmnt());

					if(billCheck.getM_Requisition_ID() > 0){
						MRequisition req=new MRequisition(Env.getCtx(),billCheck.getM_Requisition_ID(),null);
						reqField.setValue(req.getDocumentNo());
					}
					rfqCommentField.setValue(billCheck.getPRCmnt());
					if(billCheck.getS_Challan() != null){
						if(billCheck.getS_Challan().equals("C")) {
							supplierVatChallanCheck_ID=1;
							supplierVatChallanField.setSelectedIndex(1);
						}
						if(billCheck.getS_Challan().equals("NA")) {
							supplierVatChallanCheck_ID=2;
							supplierVatChallanField.setSelectedIndex(2);
						}
					}
					supplierVatChallanCommentField.setValue(billCheck.getSCcmnt());
					
					if(billCheck.getBill_Vat_Deduction() != null){
						if(billCheck.getBill_Vat_Deduction().equals("Y")){
							vatDeductionCheck_ID =1;			
							vatDeductionField.setSelectedIndex(1);
						}
						if(billCheck.getBill_Vat_Deduction().equals("NA")){
							vatDeductionCheck_ID =2;
							vatDeductionField.setSelectedIndex(2);
						}
					}
					vatDeductionCommentField.setValue(billCheck.getVatDedCmnt());
					deductedVatAmountField.setValue(billCheck.getDeductedVatamnt());
					
					if(billCheck.getBill_Tax_Deduction() != null){
						if(billCheck.getBill_Tax_Deduction().equals("Y")){
							taxDeductionCheck_ID =1; 
							taxDeductionField.setSelectedIndex(1);
						}
						if(billCheck.getBill_Tax_Deduction().equals("NA")){
							taxDeductionCheck_ID =2; 
							taxDeductionField.setSelectedIndex(2);
						}
					}					
					taxDeductionCommentField.setValue(billCheck.getTaxDedcmnt());
					deductedTaxAmountField.setValue(billCheck.getDeductedTaxAmount());
					
					if(billCheck.getAdvance_Deduction() != null){
						if(billCheck.getAdvance_Deduction().equals("Y")){
							advanceDeductionCheck_ID =1; 
							advanceDeductionField.setSelectedIndex(1);
						}
						if(billCheck.getAdvance_Deduction().equals("NA")){
							advanceDeductionCheck_ID =2; 
							advanceDeductionField.setSelectedIndex(2);
						}
					}

					advanceDeductionCommentField.setValue(billCheck.getAdDedcmnt());
					deductedAdvanceAmountField.setValue(billCheck.getDeductedAdvancedamount());
					
					if(billCheck.getPurchase_Deduction() != null){
						if(billCheck.getPurchase_Deduction().equals("Y")){
							otherDeductionCheck_ID =1; 
							otherDeductionField.setSelectedIndex(1);
						}
						if(billCheck.getPurchase_Deduction().equals("NA")){
							otherDeductionCheck_ID =2;
							otherDeductionField.setSelectedIndex(2);
						}
					}
					
					otherDeductionCommentField.setValue(billCheck.getPurDedcmnt());
					otherdeductedAmountField.setValue(billCheck.getPurchase_Amt());
					
					if(billCheck.getvat_Charge_ID() > 0){
						vat_Charge_ID=billCheck.getvat_Charge_ID();
						MCharge chrg=new MCharge(Env.getCtx(),billCheck.getvat_Charge_ID(),null);
						vatChargeField.setValue(chrg.getName());
					}
					if(billCheck.gettax_Charge_ID() > 0){
						tax_Charge_ID=billCheck.gettax_Charge_ID();
						MCharge chrg=new MCharge(Env.getCtx(),billCheck.gettax_Charge_ID(),null);
						taxChargeField.setValue(chrg.getName());
					}
					if(billCheck.getother_Charge_ID() > 0){
						other_Charge_ID=billCheck.getother_Charge_ID();
						MCharge chrg=new MCharge(Env.getCtx(),billCheck.getother_Charge_ID(),null);
						otherChargeField.setValue(chrg.getName());
					}
					
					String sql1 = " Select distinct r.c_rfq_id,r.documentno,mr.m_requisition_id,mr.documentno as reqno " +
							  " from c_order o " +
							 // " join c_invoice i on (o.c_order_id = i.c_order_id) " +
							  " left join c_rfqline rl on (o.c_order_id = rl.c_order_id) " +
							  " left join c_rfq r on (r.c_rfq_id = rl.c_rfq_id) " +
							  "	left join m_requisitionline mrl on (mrl.m_requisitionline_id = rl.m_requisitionline_id) " +
							  " left join m_requisition mr on (mr.m_requisition_id = mrl.m_requisition_id)  "+
							  " where o.c_order_id ="+C_Order_ID;
					try {
						PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next()) {
							c_rfq_id = rs.getInt(1);
							req_id = rs.getInt(3);
							rfqField.setValue(rs.getString(2));
							reqField.setValue(rs.getString(4));
	
						}
						rs.close();
						pstmt.close();
					} catch (SQLException e1) {
						log.log(Level.SEVERE, sql1.toString(), e1);
					}
				}
				else{
					FDialog.error(m_WindowNo, form, "Error","Enter valid bill no.");
					return;
				}
				ArrayList bill_mr=getBillMR();
				if(bill_mr != null && bill_mr.size() > 0){
					if(m_selectionList==null || m_selectionList.size() <= 0){
						addReceiveLines();
					}
					for(int i=0;i<bill_mr.size();i++){
						int T_Bill_MR_ID=(Integer)bill_mr.get(i);
						X_T_Bill_MR bmr=new X_T_Bill_MR(Env.getCtx(),T_Bill_MR_ID,null);
						String challan_no=bmr.getDocumentNo();
						int mr_id=bmr.getM_InOut_ID();
						int inv_id=bmr.getC_Invoice_ID();
						
						addDisplay(challan_no,mr_id,inv_id,T_Bill_MR_ID);
						getActualBillAmt();
					}
				}
			}
			
			if(C_Invoice_ID > 0)
			{
				
				if(T_Bill_Checking_ID > 0){
					X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
					MInvoice inv=new MInvoice(Env.getCtx(),billCheck.getC_Invoice_ID(),null);
					
					MBPartner bp=new MBPartner(Env.getCtx(),inv.getC_BPartner_ID(),null);
					MOrg org=new MOrg (Env.getCtx(),inv.getAD_Org_ID(),null);
					
					bpField.setValue(bp.getValue()+"-"+bp.getName());
					billSubmitDateField.setValue(billCheck.getB_Submit_date());
					billAmountField.setValue(""+billCheck.getAmount());
					expectedPayDateField.setValue(billCheck.getE_Payment_date());
					partialAllocationField.setSelected(billCheck.ispartialAdvAllocation());

					if(billCheck.getC_RfQ_ID() > 0){
						MRfQ rfq=new MRfQ(Env.getCtx(),billCheck.getC_RfQ_ID(),null);
						rfqField.setValue(rfq.getDocumentNo());
					}
					rfqCommentField.setValue(billCheck.getRfqcmnt());

					if(billCheck.getM_Requisition_ID() > 0){
						MRequisition req=new MRequisition(Env.getCtx(),billCheck.getM_Requisition_ID(),null);
						reqField.setValue(req.getDocumentNo());
					}
					rfqCommentField.setValue(billCheck.getPRCmnt());
					if(billCheck.getS_Challan() != null){
						if(billCheck.getS_Challan().equals("C")) {
							supplierVatChallanCheck_ID=1;
							supplierVatChallanField.setSelectedIndex(1);
						}
						if(billCheck.getS_Challan().equals("NA")) {
							supplierVatChallanCheck_ID=2;
							supplierVatChallanField.setSelectedIndex(2);
						}
					}
					supplierVatChallanCommentField.setValue(billCheck.getSCcmnt());
					
					if(billCheck.getBill_Vat_Deduction() != null){
						if(billCheck.getBill_Vat_Deduction().equals("Y")){
							vatDeductionCheck_ID =1;			
							vatDeductionField.setSelectedIndex(1);
						}
						if(billCheck.getBill_Vat_Deduction().equals("NA")){
							vatDeductionCheck_ID =2;
							vatDeductionField.setSelectedIndex(2);
						}
					}
					vatDeductionCommentField.setValue(billCheck.getVatDedCmnt());
					deductedVatAmountField.setValue(billCheck.getDeductedVatamnt());
					
					if(billCheck.getBill_Tax_Deduction() != null){
						if(billCheck.getBill_Tax_Deduction().equals("Y")){
							taxDeductionCheck_ID =1; 
							taxDeductionField.setSelectedIndex(1);
						}
						if(billCheck.getBill_Tax_Deduction().equals("NA")){
							taxDeductionCheck_ID =2; 
							taxDeductionField.setSelectedIndex(2);
						}
					}					
					taxDeductionCommentField.setValue(billCheck.getTaxDedcmnt());
					deductedTaxAmountField.setValue(billCheck.getDeductedTaxAmount());
					
					if(billCheck.getAdvance_Deduction() != null){
						if(billCheck.getAdvance_Deduction().equals("Y")){
							advanceDeductionCheck_ID =1; 
							advanceDeductionField.setSelectedIndex(1);
						}
						if(billCheck.getAdvance_Deduction().equals("NA")){
							advanceDeductionCheck_ID =2; 
							advanceDeductionField.setSelectedIndex(2);
						}
					}

					advanceDeductionCommentField.setValue(billCheck.getAdDedcmnt());
					deductedAdvanceAmountField.setValue(billCheck.getDeductedAdvancedamount());
					
					if(billCheck.getPurchase_Deduction() != null){
						if(billCheck.getPurchase_Deduction().equals("Y")){
							otherDeductionCheck_ID =1; 
							otherDeductionField.setSelectedIndex(1);
						}
						if(billCheck.getPurchase_Deduction().equals("NA")){
							otherDeductionCheck_ID =2;
							otherDeductionField.setSelectedIndex(2);
						}
					}
					
					otherDeductionCommentField.setValue(billCheck.getPurDedcmnt());
					otherdeductedAmountField.setValue(billCheck.getPurchase_Amt());
					
					if(billCheck.getvat_Charge_ID() > 0){
						vat_Charge_ID=billCheck.getvat_Charge_ID();
						MCharge chrg=new MCharge(Env.getCtx(),billCheck.getvat_Charge_ID(),null);
						vatChargeField.setValue(chrg.getName());
					}
					if(billCheck.gettax_Charge_ID() > 0){
						tax_Charge_ID=billCheck.gettax_Charge_ID();
						MCharge chrg=new MCharge(Env.getCtx(),billCheck.gettax_Charge_ID(),null);
						taxChargeField.setValue(chrg.getName());
					}
					if(billCheck.getother_Charge_ID() > 0){
						other_Charge_ID=billCheck.getother_Charge_ID();
						MCharge chrg=new MCharge(Env.getCtx(),billCheck.getother_Charge_ID(),null);
						otherChargeField.setValue(chrg.getName());
					}
					
					ArrayList bill_mr=getBillMR();
					if(bill_mr != null && bill_mr.size() > 0){
						if(m_selectionList==null || m_selectionList.size() <= 0){
							addReceiveLines();
						}
						for(int i=0;i<bill_mr.size();i++){
							int T_Bill_MR_ID=(Integer)bill_mr.get(i);
							X_T_Bill_MR bmr=new X_T_Bill_MR(Env.getCtx(),T_Bill_MR_ID,null);
							String challan_no=bmr.getDocumentNo();
							int mr_id=bmr.getM_InOut_ID();
							int inv_id=bmr.getC_Invoice_ID();
							
							addDisplay(challan_no,mr_id,inv_id,T_Bill_MR_ID);
						}
					}
				}
				else{
					FDialog.error(m_WindowNo, form, "Error","Enter valid bill no.");
					return;
				}
				
			}*/
		}
		else if(source == purchaseNoField){
			
			C_Order_ID=0;		
			T_Bill_Checking_ID=0;
			ListItem listitemproduct = purchaseNoField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				C_Order_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			addReceiveLines();
			invField.removeAllItems();
			KeyNamePair[] invFieldKeyNamePair = getPOInv(C_Order_ID);
			
			for (int i = 0; i < invFieldKeyNamePair.length; i++)
			{
				invField.appendItem(invFieldKeyNamePair[i].getName(), invFieldKeyNamePair[i]);
			}
			
			mrField.removeAllItems();
			KeyNamePair[] mrFieldKeyNamePair = getPOMR(C_Order_ID);
			
			for (int i = 0; i < mrFieldKeyNamePair.length; i++)
			{
				mrField.appendItem(mrFieldKeyNamePair[i].getName(), mrFieldKeyNamePair[i]);
			}
			
			MOrder po=new MOrder (Env.getCtx(),C_Order_ID,null);
			poField.setValue(po.getDocumentNo());
			
			if(C_Order_ID > 0){
				/*String bill_no=billNoField.getValue();
	
				String sql=" Select T_Bill_Checking_ID from T_Bill_Checking " +
						" where bill_number='"+bill_no+"' and C_Order_ID="+C_Order_ID ;
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
						T_Bill_Checking_ID=rs.getInt(1);
					}
					rs.close();
					pstmt.close();
				} catch (SQLException e1) {
					log.log(Level.SEVERE, sql.toString(), e1);
				}*/
				
				if(T_Bill_Checking_ID > 0){
					X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
					MOrder ordr=new MOrder(Env.getCtx(),billCheck.getC_Order_ID(),null);
					
					MBPartner bp=new MBPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
					MOrg org=new MOrg (Env.getCtx(),ordr.getAD_Org_ID(),null);
					
					bpField.setValue(bp.getValue()+"-"+bp.getName());
					billSubmitDateField.setValue(billCheck.getB_Submit_date());
					billAmountField.setValue(""+billCheck.getAmount());
					expectedPayDateField.setValue(billCheck.getE_Payment_date());
					
					/*if(billCheck.getC_RfQ_ID() > 0){
						MRfQ rfq=new MRfQ(Env.getCtx(),billCheck.getC_RfQ_ID(),null);
						rfqField.setValue(rfq.getDocumentNo());
					}
					rfqCommentField.setValue(billCheck.getRfqcmnt());

					if(billCheck.getM_Requisition_ID() > 0){
						MRequisition req=new MRequisition(Env.getCtx(),billCheck.getM_Requisition_ID(),null);
						reqField.setValue(req.getDocumentNo());
					}
					rfqCommentField.setValue(billCheck.getPRCmnt());
					if(billCheck.getS_Challan()=="C") supplierVatChallanField.setSelectedIndex(1);
					if(billCheck.getS_Challan()=="NA") supplierVatChallanField.setSelectedIndex(2);
					supplierVatChallanCommentField.setValue(billCheck.getSCcmnt());
					
					if(billCheck.getS_Challan()=="Y") vatDeductionField.setSelectedIndex(1);
					if(billCheck.getS_Challan()=="NA") vatDeductionField.setSelectedIndex(2);
					//vatDeductionField.setValue(billCheck.getBill_Vat_Deduction());
					vatDeductionCommentField.setValue(billCheck.getVatDedCmnt());
					deductedVatAmountField.setValue(billCheck.getDeductedVatamnt());
					
					if(billCheck.getS_Challan()=="Y") taxDeductionField.setSelectedIndex(1);
					if(billCheck.getS_Challan()=="NA") taxDeductionField.setSelectedIndex(2);
					//taxDeductionField.setValue(billCheck.getBill_Tax_Deduction());
					taxDeductionCommentField.setValue(billCheck.getTaxDedcmnt());
					deductedTaxAmountField.setValue(billCheck.getDeductedTaxAmount());
					
					if(billCheck.getS_Challan()=="Y") advanceDeductionField.setSelectedIndex(1);
					if(billCheck.getS_Challan()=="NA") advanceDeductionField.setSelectedIndex(2);
					//advanceDeductionField.setValue(billCheck.getAdvance_Deduction());
					advanceDeductionCommentField.setValue(billCheck.getAdDedcmnt());
					deductedAdvanceAmountField.setValue(billCheck.getDeductedAdvancedamount());
					
					if(billCheck.getS_Challan()=="Y") otherDeductionField.setSelectedIndex(1);
					if(billCheck.getS_Challan()=="NA") otherDeductionField.setSelectedIndex(2);
					//otherDeductionField.setValue(billCheck.getPurchase_Deduction());
					otherDeductionCommentField.setValue(billCheck.getPurDedcmnt());
					otherdeductedAmountField.setValue(billCheck.getPurchase_Amt());
					
					/*if(billCheck.getS_Challan()=="Y")  invTaxDeductionField.setSelectedIndex(1);
					if(billCheck.getS_Challan()=="NA") invTaxDeductionField.setSelectedIndex(2);
					//invTaxDeductionField.setValue(billCheck.getTD_Payment());
					invTaxDeductionCommentField.setValue(billCheck.getPaymentTaxDeducmnt());
					invTaxdeductedAmountField.setValue(billCheck.getTaxdeductPayment());*/
					
					PreparedStatement pstmt = null;
					ResultSet rs = null;
					
					String sql1 = " Select distinct r.c_rfq_id,r.documentno,mr.m_requisition_id,mr.documentno as reqno " +
							  " from c_order o " +
							 // " join c_invoice i on (o.c_order_id = i.c_order_id) " +
							  " left join c_rfqline rl on (o.c_order_id = rl.c_order_id) " +
							  " left join c_rfq r on (r.c_rfq_id = rl.c_rfq_id) " +
							  "	left join m_requisitionline mrl on (mrl.m_requisitionline_id = rl.m_requisitionline_id) " +
							  " left join m_requisition mr on (mr.m_requisition_id = mrl.m_requisition_id)  "+
							  " where o.c_order_id ="+C_Order_ID;
					try {
						pstmt = DB.prepareStatement(sql1.toString(), null);
						rs = pstmt.executeQuery();
						while (rs.next()) {
							c_rfq_id = rs.getInt(1);
							req_id = rs.getInt(3);
							rfqField.setValue(rs.getString(2));
							reqField.setValue(rs.getString(4));	
						}
						//rs.close();
						//pstmt.close();
					} catch (SQLException e1) {
						log.log(Level.SEVERE, sql1.toString(), e1);
					}
					finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
				}
				else{
					FDialog.error(m_WindowNo, form, "Error","Enter valid bill no.");
					return;
				}
				ArrayList bill_mr=getBillMR();
				if(bill_mr != null && bill_mr.size() > 0){
					if(m_selectionList==null || m_selectionList.size() <= 0){
						addReceiveLines();
					}
					for(int i=0;i<bill_mr.size();i++){
						int T_Bill_MR_ID=(Integer)bill_mr.get(i);
						X_T_Bill_MR bmr=new X_T_Bill_MR(Env.getCtx(),T_Bill_MR_ID,null);
						String challan_no=bmr.getDocumentNo();
						int mr_id=bmr.getM_InOut_ID();
						int inv_id=bmr.getC_Invoice_ID();
						
						addDisplay(challan_no,mr_id,inv_id,T_Bill_MR_ID);
					}
				}
			}
		}
		
		else if (source == addTaxAmtBtn) {
			
			if(T_Bill_Checking_ID <= 0)
				taxAmtList.clear();
			
			if(taxAmtList == null || taxAmtList.size() <= 0)
				taxAmtList=getBillSectionWiseTax(T_Bill_Checking_ID);
									
			WBillManualTaxDeduction ss= new WBillManualTaxDeduction(m_WindowNo,T_Bill_Checking_ID,taxAmtList);
			ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
					if(ss.getList() != null && ss.getList().size() > 0)
						taxAmtList=ss.getList();
					
					BigDecimal d_taxAmt=Env.ZERO;
					for(int i=0;i<taxAmtList.size();i++) {
						Vector line1=(Vector)taxAmtList.get(i);
						int p_charge_ID = (Integer)line1.get(0);
						String p_section_Name = (String)line1.get(1);
						int T_BillTaxDeduction_ID = (Integer)line1.get(2);
			        	BigDecimal p_taxAmt = (BigDecimal)line1.get(3);		
			        	d_taxAmt=d_taxAmt.add(p_taxAmt);
					}
					deductedTaxAmountField.setValue(d_taxAmt);
					getActualBillAmt();
				}
			});
		}

		else if(source == poLabel){ //poButton
			if(C_Order_ID > 0){
				MQuery query = new MQuery("C_Order");
				query.addRestriction("C_Order_ID", MQuery.EQUAL, C_Order_ID);
				query.setRecordCount(1);
				int AD_WindowNo =getAD_Window_ID("C_Order", false);
				AEnv.zoom (AD_WindowNo, query);
			}
		}
		else if(source == reqLabel){ //reqButton
			if(req_id > 0){
				MQuery query = new MQuery("M_Requisition");
				query.addRestriction("M_Requisition_ID", MQuery.EQUAL, req_id);
				query.setRecordCount(1);
				int AD_WindowNo =getAD_Window_ID("M_Requisition", true);
				AEnv.zoom (AD_WindowNo, query);
			}
		}
		else if(source == rfqLabel){
			if(c_rfq_id > 0){
				MQuery query = new MQuery("C_RfQ");
				query.addRestriction("C_RfQ_ID", MQuery.EQUAL, c_rfq_id);
				query.setRecordCount(1);
				int AD_WindowNo =getAD_Window_ID("C_RfQ", true);
				AEnv.zoom (AD_WindowNo, query);
			}
		}
		else if(source == allocateButton){
			
			WAllocationWithAdvPayment advPayment=	new WAllocationWithAdvPayment(m_WindowNo,C_Order_ID,invList,partialAllocationField.isChecked(),T_Bill_Checking_ID);
			
			advPayment.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
					advanceDeductionField.setSelectedIndex(1);
					advanceDeductionCheck_ID=1;
					if(advanceDeductionCheck_ID == 1) {				
						BigDecimal advAmt=getAdvanceAmount();
						deductedAdvanceAmountField.setValue(advAmt);
					}
					else{
						deductedAdvanceAmountField.setValue(Env.ZERO);
					}
					for (int j = 0; j < challanList.size(); j++)
					{
						Vector line =(Vector)challanList.get(j);
						//addDisplay1(line,cb);
						String challan_no=(String)line.get(0);
						int mr_id=(Integer)line.get(1);
						int inv_id=(Integer)line.get(2);
						int bill_MR_ID=(Integer)line.get(3);
						Checkbox ccb=(Checkbox)line.get(4);
						Label mrLabel=(Label)line.get(5);
						Label minvLabel=(Label)line.get(6);
						Textbox paidAmt = (Textbox)line.get(7);
						Checkbox icb=(Checkbox)line.get(8);
						Label unallocatedLabel=(Label)line.get(9);
						
						if(inv_id <= 0) continue;
						MInvoice minv=new MInvoice(Env.getCtx(),inv_id,null);

						BigDecimal unallocatedAmt=minv.getGrandTotal().subtract(getUnAllocatedAmount(inv_id));
				        unallocatedLabel.setValue(""+unallocatedAmt.setScale(2,BigDecimal.ROUND_DOWN)); //ROUND_HALF_UP));
				      
						String pAmt=paidAmt.getValue();
						
						BigDecimal payAmt=Env.ZERO;
						try{
							payAmt=new BigDecimal(pAmt);
							
						}catch (Exception e1) {
							payAmt=Env.ZERO;
						}
						
						if(payAmt.compareTo(unallocatedAmt) < 0 ){
							 paidAmt.setValue(""+payAmt);
						}
						else{
					        paidAmt.setValue(""+unallocatedAmt.setScale(2,BigDecimal.ROUND_DOWN)); //HALF_UP

						}
					}
					
					getActualBillAmt();
				}
			});
			
		/* 	new WAllocationWithAdvPayment(m_WindowNo,C_Order_ID,invList,partialAllocationField.isChecked(),T_Bill_Checking_ID);

		 	advanceDeductionField.setSelectedIndex(1);
			advanceDeductionCheck_ID=1;
			if(advanceDeductionCheck_ID == 1) {				
				BigDecimal advAmt=getAdvanceAmount();
				deductedAdvanceAmountField.setValue(advAmt);
			}
			else{
				deductedAdvanceAmountField.setValue(Env.ZERO);
			}
			for (int j = 0; j < challanList.size(); j++)
			{
				Vector line =(Vector)challanList.get(j);
				//addDisplay1(line,cb);
				String challan_no=(String)line.get(0);
				int mr_id=(Integer)line.get(1);
				int inv_id=(Integer)line.get(2);
				int bill_MR_ID=(Integer)line.get(3);
				Checkbox ccb=(Checkbox)line.get(4);
				Label mrLabel=(Label)line.get(5);
				Label minvLabel=(Label)line.get(6);
				Textbox paidAmt = (Textbox)line.get(7);
				Checkbox icb=(Checkbox)line.get(8);
				Label unallocatedLabel=(Label)line.get(9);
				
				if(inv_id <= 0) continue;
				MInvoice minv=new MInvoice(Env.getCtx(),inv_id,null);

				BigDecimal unallocatedAmt=minv.getGrandTotal().subtract(getUnAllocatedAmount(inv_id));
		        unallocatedLabel.setValue(""+unallocatedAmt.setScale(2,BigDecimal.ROUND_DOWN)); //ROUND_HALF_UP));
		      
				String pAmt=paidAmt.getValue();
				
				BigDecimal payAmt=Env.ZERO;
				try{
					payAmt=new BigDecimal(pAmt);
					
				}catch (Exception e1) {
					payAmt=Env.ZERO;
				}
				
				if(payAmt.compareTo(unallocatedAmt) < 0 ){
					 paidAmt.setValue(""+payAmt);
				}
				else{
			        paidAmt.setValue(""+unallocatedAmt.setScale(2,BigDecimal.ROUND_DOWN)); //HALF_UP

				}
			}
			
			getActualBillAmt();*/
		}
		else if(source == advanceDeductionField){
			advanceDeductionCheck_ID=0;								
			ListItem listitemproduct = advanceDeductionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				advanceDeductionCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			if(advanceDeductionCheck_ID == 1) {				
				BigDecimal advAmt=getAdvanceAmount();
				deductedAdvanceAmountField.setValue(advAmt);
				advanceDeductionCommentLabel.setStyle("color:black");

			}
			else{
				deductedAdvanceAmountField.setValue(Env.ZERO);
				advanceDeductionCommentLabel.setStyle("color:red");
			}
			getActualBillAmt();
		}
		else if(source == vatDeductionField){
			vatDeductionCheck_ID=0;								
			ListItem listitemproduct = vatDeductionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				vatDeductionCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			BigDecimal taxAmt=getVatAmt();
			sdeductedVatAmountField.setValue(taxAmt.negate());
			sdeductedVatAmountLabel.setValue("Deducted VAT Amount (System Value: "+TotalSystemVDS.negate().setScale(2, BigDecimal.ROUND_CEILING)+")");
						
			if(vatDeductionCheck_ID == 2){
				deductedVatAmountField.setReadWrite(false);
				vatDeductionCommentLabel.setStyle("color:red");
				vat_Charge_ID=0;
				vatChargeField.setValue(null);
				vatChargeField.setEnabled(false);
			}
			if(vatDeductionCheck_ID == 1) {
				deductedVatAmountField.setReadWrite(true);	
				vatChargeField.setEnabled(true);
				vatDeductionCommentLabel.setStyle("color:black");
			}
			if(vatDeductionCheck_ID == 3) {
				deductedVatAmountField.setReadWrite(true);	
				vatChargeField.setEnabled(true);
				vatDeductionCommentLabel.setStyle("color:black");
			}
			getActualBillAmt();
		}
		else if(source == taxDeductionField){
			taxDeductionCheck_ID=0;								
			ListItem listitemproduct = taxDeductionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				taxDeductionCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			BigDecimal taxAmt=getTaxAmt();
			sdeductedTaxAmountField.setValue(taxAmt.negate());
			sdeductedTaxAmountLabel.setValue("Deducted TAX Amount (System Value: "+TotalSystemTDS.negate().setScale(2, BigDecimal.ROUND_CEILING)+")");
			
			
			if(taxDeductionCheck_ID == 1) {
				//deductedTaxAmountField.setReadWrite(true);	
				taxDeductionCommentLabel.setStyle("color:black");
				taxChargeField.setEnabled(true);

			}
			else{
				deductedTaxAmountField.setReadWrite(false);	
				deductedTaxAmountField.setValue(Env.ZERO);	
				taxDeductionCommentLabel.setStyle("color:red");
				tax_Charge_ID=0;
				taxChargeField.setValue(null);
				taxChargeField.setEnabled(false);
			}
			getActualBillAmt();
		}
		else if(source == supplierVatChallanField){
			supplierVatChallanCheck_ID=0;								
			ListItem listitemproduct = supplierVatChallanField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				supplierVatChallanCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			if(supplierVatChallanCheck_ID == 1)
			{
				supplierVatChallanCommentLabel.setStyle("color:black");
				challanIssueDateField.setReadWrite(true);
				mushakField.setEnabled(true);

				vatDeductionField.removeAllItems();
				vatDeductionCheck_ID=0;
				ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
				list2.add (new KeyNamePair(-1, "-Select-"));
				//list2.add(new KeyNamePair(1, "Yes"));
				list2.add(new KeyNamePair(2, "Not Applicable"));
				list2.add(new KeyNamePair(3, "Additional VAT")); //=====Added on 19-01-2019

		        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
		        list2.toArray(retValue2);
				KeyNamePair[] vatDeductionPair = null ;
				vatDeductionPair=retValue2;

				for (int i = 0; i < vatDeductionPair.length; i++)
				{
					vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
				}
			
			}
			else{
				if(supplierVatChallanCheck_ID == 2)
				{
					supplierVatChallanCommentLabel.setStyle("color:red");
					vatDeductionField.removeAllItems();
					vatDeductionCheck_ID=0;
					ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
					list2.add (new KeyNamePair(-1, "-Select-"));
					//list2.add(new KeyNamePair(1, "Applicable"));//Yes
					list2.add(new KeyNamePair(2, "Not Applicable"));
					//list2.add(new KeyNamePair(3, "Additional VAT")); //=====Added on 19-01-2019
	
			        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
			        list2.toArray(retValue2);
					KeyNamePair[] vatDeductionPair = null ;
					vatDeductionPair=retValue2;
	
					for (int i = 0; i < vatDeductionPair.length; i++)
					{
						vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
					}
				}
				else
				{
					supplierVatChallanCommentLabel.setStyle("color:red");
					vatDeductionField.removeAllItems();
					vatDeductionCheck_ID=0;
					ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
					list2.add (new KeyNamePair(-1, "-Select-"));
					list2.add(new KeyNamePair(1, "Applicable"));//Yes
					list2.add(new KeyNamePair(2, "Not Applicable"));
					//list2.add(new KeyNamePair(3, "Additional VAT")); //=====Added on 19-01-2019

			        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
			        list2.toArray(retValue2);
					KeyNamePair[] vatDeductionPair = null ;
					vatDeductionPair=retValue2;

					for (int i = 0; i < vatDeductionPair.length; i++)
					{
						vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
					}
				
				}
			}
		}
		else if(source == otherDeductionField){
			otherDeductionCheck_ID=0;								
			ListItem listitemproduct = otherDeductionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				otherDeductionCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}

			if(otherDeductionCheck_ID == 1) {
				otherdeductedAmountField.setReadWrite(true);	
				otherChargeField.setEnabled(true);
				otherDeductionCommentLabel.setStyle("color:black");

			}
			else{
				otherdeductedAmountField.setReadWrite(false);
				otherdeductedAmountField.setValue(Env.ZERO);
				otherDeductionCommentLabel.setStyle("color:red");
				
				other_Charge_ID=0;
				otherChargeField.setValue(null);
				otherChargeField.setEnabled(false);
			}
			getActualBillAmt();
		}
		else if(source == invTaxDeductionField){
			invTaxDeductionCheck_ID=0;								
			ListItem listitemproduct = invTaxDeductionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				invTaxDeductionCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		
		else if(source == addInvButton){
			
			int invoice_ID=0;								
			ListItem listitemproduct = invField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				invoice_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			//=============added on 2019-09-24

			if(C_Order_ID <= 0){
				C_Invoice_ID=invoice_ID;
			}
			if(invoice_ID > 0){
				if(invList.contains(invoice_ID)){
					FDialog.error(m_WindowNo, form, "Error","Already added this invoice no.");
					return;				
				}
				
				MInvoiceExt minv=new MInvoiceExt(Env.getCtx(),invoice_ID,null);
				
				for(int i=0;i<m_selectionList.size();i++){
					
					Vector line=(Vector)challanList.get(i);
					
					String challan_no=(String)line.get(0);
					int mr_id=(Integer)line.get(1);
					int inv_id=(Integer)line.get(2);
					int bill_MR_ID=(Integer)line.get(3);
					Checkbox ccb=(Checkbox)line.get(4);
					Label mrLabel=(Label)line.get(5);
					Label minvLabel=(Label)line.get(6);
					Textbox paidAmt = (Textbox)line.get(7);
					MInvoice inv=new MInvoice(Env.getCtx(),inv_id,null);
					/**
					 * Rifat blocked 07 july 2022
					if(inv.Isinvoicefinancing() && !minv.Isinvoicefinancing()) {
						FDialog.error(m_WindowNo, form, "Error","All invoice added in this bill should be with invoice financing payment type.");
						return;					
					}
					*/
				}
				
				if(minv.Isinvoicefinancing()) {
					cashSelectionField.setValue("Invoice Financing WHT-Bank");	
					paymentType_ID=7;
				}
				
				if(m_selectionList==null || m_selectionList.size() <= 0){
					addReceiveLines();
				}
				addDisplay("",0,invoice_ID,0);
			}
			getActualBillAmt();
		}
		else if(source == addMRButton){
			int mr_ID=0;								
			ListItem listitemproduct = mrField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				mr_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			int inv_id=0;
			if(mr_ID > 0){
				if(mrList.contains(mr_ID)){
					FDialog.error(m_WindowNo, form, "Error","Already added this MR no.");
					return;
				}
				
				inv_id=getMRInv(mr_ID);
				MInvoiceExt minv=new MInvoiceExt(Env.getCtx(),inv_id,null);
				
				for(int i=0;i<m_selectionList.size();i++){
					
					Vector line=(Vector)challanList.get(i);
					
					String challan_no=(String)line.get(0);
					int mr_id=(Integer)line.get(1);
					int invoice_id=(Integer)line.get(2);
					int bill_MR_ID=(Integer)line.get(3);
					Checkbox ccb=(Checkbox)line.get(4);
					Label mrLabel=(Label)line.get(5);
					Label minvLabel=(Label)line.get(6);
					Textbox paidAmt = (Textbox)line.get(7);
					MInvoice inv=new MInvoice(Env.getCtx(),invoice_id,null);
					/**
					 * Rifat blocked 07 july 2022
					if(inv.Isinvoicefinancing() && !minv.Isinvoicefinancing()) {
						FDialog.error(m_WindowNo, form, "Error","All invoice added in this bill should be with invoice financing payment type.");
						return;					
					}
					*/
				}
				
				if(minv.Isinvoicefinancing()) {
					cashSelectionField.setValue("Invoice Financing WHT-Bank");	
					paymentType_ID=7;
				}
				
				if(m_selectionList==null || m_selectionList.size() <= 0){
					addReceiveLines();
				}
				
				MInOut io=new MInOut(Env.getCtx(),mr_ID,null);
				addDisplay(io.getTrackingNo(),mr_ID,inv_id,0);
			}
			getActualBillAmt();
		}
		else if(source == cashSelectionField){
			paymentType_ID=0;
			ListItem listitemproduct = cashSelectionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				paymentType_ID=Integer.valueOf( productFieldvalue+"").intValue();			
			}
			
			for(int i=0;i<m_selectionList.size();i++){
				
				Vector line=(Vector)challanList.get(i);
				
				String challan_no=(String)line.get(0);
				int mr_id=(Integer)line.get(1);
				int inv_id=(Integer)line.get(2);
				int bill_MR_ID=(Integer)line.get(3);
				Checkbox ccb=(Checkbox)line.get(4);
				Label mrLabel=(Label)line.get(5);
				Label minvLabel=(Label)line.get(6);
				Textbox paidAmt = (Textbox)line.get(7);
				MInvoiceExt inv=new MInvoiceExt(Env.getCtx(),inv_id,null);
				
				if(inv.Isinvoicefinancing() && paymentType_ID != 7) {
					FDialog.error(m_WindowNo, form, "Error","Bill Payment Type must be Invoice Financing WHT-Bank "
							+ " as invoice added in this bill with invoice financing payment type.");
					return;				
				}
			}
			
			if(paymentType_ID == 3 || paymentType_ID == 4 || paymentType_ID == 5 || paymentType_ID == 6 || paymentType_ID == 7 ){
				MBillChecking billCheck = new MBillChecking (Env.getCtx(),T_Bill_Checking_ID,null);
				//====blocked on 2021-04-04 by shusmita
				/*if(!billCheck.getbillType().equals("MPF Payment")) {
					FDialog.error(m_WindowNo, form, "Error","Please select another one. Invoice Financing option is only for MPF Payment.");
					paymentType_ID=0;
					cashSelectionField.setValue(null);
					return;
				}*/
				
//====Added on 2021-04-03 by Shusmita 
				
				MBPartner bp = new MBPartner (Env.getCtx(),billCheck.getC_BPartner_ID(),null);
				int bpBank_Acc_ID=getBPBankAcc(billCheck.getC_BPartner_ID());
				if(bpBank_Acc_ID > 0) {
					MBPBankAccount bpc = new MBPBankAccount(Env.getCtx(),bpBank_Acc_ID,null);
					
					if(bpc.getC_Bank_ID() <= 0) {
						FDialog.error(m_WindowNo, form, "Error"," BP Bank not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
						paymentType_ID=0;
						cashSelectionField.setValue(null);
						return;
					}
					
					if(bpc.getAccountNo()== null || bpc.getAccountNo().equals("")) {
						FDialog.error(m_WindowNo, form, "Error"," BP accountno not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
						paymentType_ID=0;
						cashSelectionField.setValue(null);
						return;
					}
					if(routingno == null || routingno.equals("") ) {
						FDialog.error(m_WindowNo, form, "Error"," BP routing no not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
						paymentType_ID=0;
						cashSelectionField.setValue(null);
						return;
					}
					else {
						if(routingno.length() != 9) {
							FDialog.error(m_WindowNo, form, "Error"," BP routing no must be 9 digit."
									+ " Invoice Financing/RTGS/BEFTN option can not be applicable. Routing No : "+routingno);
							paymentType_ID=0;
							cashSelectionField.setValue(null);
							return;
						}
					}
					if(bpc.getA_Street() == null || bpc.getA_Street().equals("")) {
						FDialog.error(m_WindowNo, form, "Error"," BP bank acc branch not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
						paymentType_ID=0;
						cashSelectionField.setValue(null);
						return;
					}
				}
				else {
					FDialog.error(m_WindowNo, form, "Error"," BP account info not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
					paymentType_ID=0;
					cashSelectionField.setValue(null);
					return;
				}
			}
		}
		else if(source == forwardToField){
			forwardTo_ID=0;								
			ListItem listitemproduct = forwardToField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				forwardTo_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == vatChargeField){
			vat_Charge_ID=0;								
			ListItem listitemproduct = vatChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				vat_Charge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == taxChargeField){
			tax_Charge_ID=0;								
			ListItem listitemproduct = taxChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				tax_Charge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == advChargeField){
			adv_Charge_ID=0;								
			ListItem listitemproduct = advChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				adv_Charge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == otherChargeField){
			other_Charge_ID=0;								
			ListItem listitemproduct = otherChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				other_Charge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		//============Added on 2019-10-06 by Shusmita for Security Deposit
		else if(source == securityDepositChargeField){
			securityDeposit_Charge_ID=0;								
			ListItem listitemproduct = securityDepositChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				securityDeposit_Charge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		//============End on 2019-10-06 by Shusmita for Security Deposit
		//====Added by Shusmita on 2024-09-23 for advance payment charge selection
		else if(source == advPayChargeField){
			advPayCharge_ID=0;								
			ListItem listitemproduct = advPayChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				advPayCharge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		//===End on 2024-09-23
		// Toggle Qty Enabled
		else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group
			if (source instanceof Radio) {
				// find Button Group
				Iterator it = m_buttonGroups.values().iterator();
				
				while (it.hasNext()) {
					Radiogroup group = (Radiogroup) it.next();
					Enumeration en = (Enumeration) group.getChildren();
					while (en.hasMoreElements()) {
						// We found the group
						if (source == en.nextElement()) {
							Enumeration info = (Enumeration) group.getChildren();
							while (info.hasMoreElements()) {
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}

			// //////////////////////////////my enable okk
			enableOK();

		} // JCheckBox or JRadioButton
		
		else if (source instanceof Textbox)
		{
			for (int i = 0; i < challanList.size(); i++)
			{
				Vector line =(Vector)challanList.get(i);
				String challan_no=(String)line.get(0);
				int mr_id=(Integer)line.get(1);
				int inv_id=(Integer)line.get(2);
				int bill_MR_ID=(Integer)line.get(3);
				Checkbox ccb=(Checkbox)line.get(4);
				Label mrLabel=(Label)line.get(5);
				Label minvLabel=(Label)line.get(6);
				Textbox paidAmt = (Textbox)line.get(7);
				MInvoice inv=new MInvoice(Env.getCtx(),inv_id,null);
				
				if (source == paidAmt)
				{
					String pAmt=paidAmt.getValue();
					
					BigDecimal payAmt=Env.ZERO;
					try{
						payAmt=new BigDecimal(pAmt);
						if(payAmt.compareTo(Env.ZERO)<=0){
							FDialog.error(m_WindowNo, form, "Error", "Paid Amount must be greater than zero for Challan : "+challan_no+"  Invoice : "+inv.getDocumentNo());
							return;
						}
						
					}catch (Exception e1) {
						FDialog.error(m_WindowNo, form, "Error", "Please enter correct amount for Challan : "+challan_no+"  Invoice : "+inv.getDocumentNo());
						return;
					}
					
			        BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(inv_id));
			        if(payAmt.compareTo(unallocatedAmt)>0){
						FDialog.error(m_WindowNo, form, "Error", "Paid Amount must be less than or equal to unallocated amount for Challan : "+challan_no+"  Invoice : "+inv.getDocumentNo());
						paidAmt.setValue("0");
						getActualBillAmt();
						return;
					}

				}
			}
			getActualBillAmt();
			
		}
		else if (source instanceof Label)
		{
			for (int i = 0; i < challanList.size(); i++)
			{
				Vector line =(Vector)challanList.get(i);
				String challan_no=(String)line.get(0);
				int mr_id=(Integer)line.get(1);
				int inv_id=(Integer)line.get(2);
				int bill_MR_ID=(Integer)line.get(3);
				Checkbox ccb=(Checkbox)line.get(4);
				Label mrLabel=(Label)line.get(5);
				Label minvLabel=(Label)line.get(6);
				Textbox paidAmt = (Textbox)line.get(7);
				Checkbox icb=(Checkbox)line.get(8);
				MInvoice inv=new MInvoice(Env.getCtx(),inv_id,null);
				
				if (source == mrLabel)
				{
					if(mr_id > 0){
						MQuery query = new MQuery("M_InOut");
						query.addRestriction("M_InOut_ID", MQuery.EQUAL, mr_id);
						query.setRecordCount(1);
						int AD_WindowNo =getAD_Window_ID("M_InOut", false);
						AEnv.zoom (AD_WindowNo, query);
						ccb.setChecked(true);
					}					
				}
				else if (source == minvLabel)
				{
					if(inv_id > 0){
						MQuery query = new MQuery("C_Invoice");
						query.addRestriction("C_Invoice_ID", MQuery.EQUAL, inv_id);
						query.setRecordCount(1);
						int AD_WindowNo =getAD_Window_ID("C_Invoice", false);
						AEnv.zoom (AD_WindowNo, query);
						icb.setChecked(true);
					}
				}
				else{
					
				}
			}
			
		}
		else if (source == attachmentBtn)
		{
			MBillChecking billCheck=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
			if(billCheck.getbillType().contains("Advance Payment With PO")){
				int AD_Table_ID=259;
				int AD_Attachment_ID=0;
				new WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID , billCheck.getC_Order_ID(),null);	
				
				MOrder inv=new MOrder(Env.getCtx(),billCheck.getC_Order_ID(),null);
				FDialog.info(m_WindowNo, form, "Error", "Files are attached on Purchase Order : "+inv.getDocumentNo());
			}
			if(billCheck.getbillType().contains("Advance Payment Without PO")){
				int AD_Table_ID=getAD_Table_ID();
				int AD_Attachment_ID=0;
				new WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID , T_Bill_Checking_ID,null);	
				
				MOrder inv=new MOrder(Env.getCtx(),billCheck.getC_Order_ID(),null);
				FDialog.info(m_WindowNo, form, "Error", "Files are attached on Purchase Order : "+inv.getDocumentNo());
			}
			else{
				if(invList.size() <= 0){
					FDialog.error(m_WindowNo, form, "Error", "No Invoice Found For Attachement.");
					return;
				}
				else{
					int inv_ID=0;
					for(int i=0;i<=invList.size();i++){
						inv_ID=(Integer)invList.get(i);
						break;
					}
					int AD_Table_ID=318;
					int AD_Attachment_ID=0;
					new WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID , inv_ID,null);	
					
					MInvoice inv=new MInvoice(Env.getCtx(),inv_ID,null);
					FDialog.info(m_WindowNo, form, "Error", "Files are attached on invoice : "+inv.getDocumentNo());
				}
			}
					
		}
		else if(source == completeSaveButton){
			isComplete=true;
			if(isEntered == false){
				isEntered = true;
				move_isCheck();
			}
		}

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isComplete=false;
			if(isEntered == false){
				isEntered = true;
				move_isCheck();
			}
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed
	
	private ArrayList getBillSectionWiseTax (int billCheck_ID) {
		ArrayList tax_list=new ArrayList();
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int bp_acc_ID=0;
		
		String sql = "Select T_BillTaxDeduction_ID,M_Product_ID,tax_section,Amount,T_TDS_ID"
				+ " from T_BillTaxDeduction "
				+ " where isActive='Y' and T_Bill_Checking_ID = "+billCheck_ID;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line= new Vector();
				line.add(rs.getInt(2));
				line.add(rs.getString(3));
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(4));
				line.add(rs.getInt(5));
				tax_list.add(line);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return tax_list;
	}
	
	private void getActualBillAmt(){
		BigDecimal totalDeduction=Env.ZERO;
		MBillChecking bill=new MBillChecking(Env.getCtx(), T_Bill_Checking_ID, null);
		
		if(vatDeductionCheck_ID == 1 || vatDeductionCheck_ID == 3){
			BigDecimal deductedVatAmount=Env.ZERO;
			if(deductedVatAmountField.getValue() != null){
				deductedVatAmount = (BigDecimal)deductedVatAmountField.getValue();
			}
			totalDeduction=totalDeduction.add(deductedVatAmount);
		}
		
		if(taxDeductionCheck_ID == 1){
			BigDecimal deductedTaxAmount=Env.ZERO;
			BigDecimal sdeductedTaxAmount=Env.ZERO;

			if(deductedTaxAmountField.getValue() != null){
				deductedTaxAmount = (BigDecimal)deductedTaxAmountField.getValue();
			}
			if(sdeductedTaxAmountField.getValue() != null){
				sdeductedTaxAmount = (BigDecimal)sdeductedTaxAmountField.getValue();
			}
			
			BigDecimal totalTaxAmt=deductedTaxAmount; //.add(sdeductedTaxAmount);
			totalDeduction=totalDeduction.add(totalTaxAmt);

		}
		
		if(advanceDeductionCheck_ID == 1){
			BigDecimal deductedAdvAmount=Env.ZERO;
			if(deductedAdvanceAmountField.getValue() != null){
				deductedAdvAmount = (BigDecimal)deductedAdvanceAmountField.getValue();
			}
			//totalDeduction=totalDeduction.add(deductedAdvAmount);
		}

		if(otherDeductionCheck_ID == 1) {
			BigDecimal deductedOtherAmount=Env.ZERO;
			if(otherdeductedAmountField.getValue() != null){
				deductedOtherAmount = (BigDecimal)otherdeductedAmountField.getValue();
			}
			totalDeduction=totalDeduction.add(deductedOtherAmount);
		}
		
		//===============Added on 2019-10-06 for Security Deposit=======
		if(securityDepositField.getValue() != null){
			BigDecimal securityDepositAmount=Env.ZERO;
			securityDepositAmount = (BigDecimal)securityDepositField.getValue();
			totalDeduction=totalDeduction.add(securityDepositAmount);
		}
		//============End Security Deposit=======
		
		BigDecimal billAmt=Env.ZERO;
		if(billAmountField.getValue()==null){

		}
		else{
			billAmt=(BigDecimal)billAmountField.getValue();
		}
		BigDecimal totalInv=Env.ZERO;
		for(int i=0;i<m_selectionList.size();i++){
			
			Vector line=(Vector)challanList.get(i);
			
			String challan_no=(String)line.get(0);
			int mr_id=(Integer)line.get(1);
			int inv_id=(Integer)line.get(2);
			int bill_MR_ID=(Integer)line.get(3);
			Checkbox ccb=(Checkbox)line.get(4);
			Label mrLabel=(Label)line.get(5);
			Label minvLabel=(Label)line.get(6);
			Textbox paidAmt = (Textbox)line.get(7);
			MInvoice inv=new MInvoice(Env.getCtx(),inv_id,null);

			String pAmt=paidAmt.getValue();
			
			BigDecimal payAmt=Env.ZERO;
			try{
				payAmt=new BigDecimal(pAmt.replace(",", "").trim() );
				
			}catch (Exception e1) {
				payAmt=Env.ZERO;
			}
			totalInv=totalInv.add(payAmt); 		
		}
		
		if(bill.isAdvancePayment()){
			totalInv=bill.getAmount();
		}
		
		totalInv=totalInv.subtract(totalDeduction);
		
		//rifat
		BigDecimal taxAmt=getTaxAmt();
		sdeductedTaxAmountLabel.setValue("Deducted TAX Amount (System Value: "+TotalSystemTDS.negate().setScale(2, BigDecimal.ROUND_CEILING)+")");
		sdeductedTaxAmountField.setValue(taxAmt.negate());
		totalInv=totalInv.add(taxAmt);
		//rifat
		
		//====Added by Shusmita
		BigDecimal vatAmt=getVatAmt();
		sdeductedVatAmountLabel.setValue("Deducted VAT Amount (System Value: "+TotalSystemVDS.negate().setScale(2, BigDecimal.ROUND_CEILING)+")");
		sdeductedVatAmountField.setValue(vatAmt.negate());
		totalInv=totalInv.add(vatAmt);
		//====End by Shusmita
		
		//BigDecimal pp=totalInv.setScale(0, BigDecimal.ROUND_FLOOR);
		//actualBillAmtField.setValue(""+totalInv.setScale(0, BigDecimal.ROUND_FLOOR));
 		actualBillAmtField.setValue(  AMOUNT_FORMAT.format(  totalInv.setScale(0, RoundingMode.FLOOR) ) );
		
		
		forwardTo_ID=0;
		forwardToField.removeAllItems();
		KeyNamePair[] forwardToPair = getForward(totalInv); 

		for (int i = 0; i < forwardToPair.length; i++)
		{
			forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
			if(T_Bill_Checking_ID > 0){
				X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
				if(forwardToPair!=null && forwardToPair[i].getKey() == billCheck.getSupervisor_ID())
				{	
					forwardToField.setSelectedIndex(i);
					forwardTo_ID=forwardToPair[i].getKey();
				}

			}
		}
	}
	
	//===Added on 2021-04-03
	String routingno = "";
	
	private int getBPBankAcc(int bp_ID){

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int bp_acc_ID=0;
		
		String sql = "Select C_BP_BankAccount_ID,routingno from C_BP_BankAccount "
				+ " where isActive='Y' and C_BPartner_ID = "+bp_ID;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				bp_acc_ID=rs.getInt(1);
				routingno=rs.getString(2);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return bp_acc_ID;
	}
	
	private int getAD_Table_ID(){
		int AD_Table_ID=0; 
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = "SELECT AD_Table_ID FROM AD_Table WHERE name = 'T_Bill_Checking'";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Table_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return AD_Table_ID;
	}
	
	private int getMRInv(int mrID){
		int inv_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " SELECT i.C_Invoice_ID as b " +
				 " FROM M_InOut r " +
				 " join M_InOutLine rl on (r.M_InOut_ID = rl.M_InOut_ID) " +
				 " join C_InvoiceLine il on (il.M_InOutLine_ID = rl.M_InOutLine_ID)" +
				 " join C_Invoice i on (i.C_Invoice_ID = il.C_Invoice_ID)" +
				 " WHERE i.docstatus in ('CO','CL') " +
				 " and r.C_Order_ID = '"+C_Order_ID+"'" +
				 " and r.M_InOut_ID= '"+mrID+"'";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				inv_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return inv_ID;
	}

	public void addReceiveLines() {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}
		
		m_selectionList.clear();
		challanList.clear();
		mrList.clear();
		invList.clear();

		rcvProductColRow = rcvProductRows.newRow();

		rcvProductColRow.setStyle("background:" + DARK + ";position:sticky;top:0;z-index:1;");

		Label t = new Label("Delete");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,1);

		t = new Label("Challan No");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("MR No");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Invoice No");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Invoice Amount");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("UnAllocated Amount");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Paid Amount");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Supplier Challan Check");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Invoice Check");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		// Bounded height with its own scrollbar so the challan/MR/invoice list
		// scrolls independently of the rest of the (already scrollable) form.
		rcvDataListPanel.setStyle("width:100%;max-height:300px;overflow-y:auto;overflow-x:auto;" +
			"border:1px solid " + BDR + ";border-radius:8px;margin-top:6px;box-sizing:border-box;");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Challan / Service Invoice List";

		Caption title = new Caption(title1);
		title.setStyle(captionStyle(C_RECEIVE));
		grpReceivePanel.appendChild(title);
	} // addBOMLines
	
	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount))"
				    +" from 	C_invoice inv"
				    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" where inv.C_Invoice_ID="+C_Invoice_ID+" and ah.docstatus in ('CO','CL') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return alloacted;
	}
	
	private BigDecimal getAdvanceAmount()
	{
		BigDecimal alloacted=Env.ZERO;
		String inv_id="";
		if(invList != null && invList.size() > 0){
			for(int i=0;i<invList.size();i++){
				int invID=(Integer)invList.get(i);
				if(inv_id.equals("")){
					inv_id=""+invID;
				}
				else{
					inv_id=inv_id+","+invID;
				}
			}
			
			String sql = " Select abs(sum(al.amount))"
					    +" from 	C_invoice inv"
					    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
					    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
					  //  +" join C_Payment pay on (pay.C_Payment_ID=al.C_Payment_ID)" //--block for getting amount from CrMemo by Ayesha
					    +" where inv.C_Invoice_ID in ("+inv_id+") " //pay.C_Order_ID = "+C_Order_ID+" and
					    +" and  ah.docstatus in ('CO','CL') ";
			
			ResultSet rs=null;
			PreparedStatement pstmt=null;		
					
			//pstmt = DB.prepareStatement(sql.toString(), null);
			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while(rs.next()){
					if(rs.getBigDecimal(1) != null)
						alloacted=rs.getBigDecimal(1);
				}
				//rs.close();
				//pstmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}
		return alloacted;
	}
	
	/**
	 * 
	 * @return
	 *
	private BigDecimal getTaxAmt()
	{
		BigDecimal taxAmt=Env.ZERO;
		String inv_id="";
		
		if(invList != null && invList.size() > 0){
		
			for(int i=0;i<invList.size();i++){
				int invID=(Integer)invList.get(i);;
				if(inv_id.equals("")){
					inv_id=""+invID;
				}
				else{
					inv_id=inv_id+","+invID;
				}
			}
			
			String sql = " Select sum(taxAmt)"
					    +" from 	C_invoiceTax"
					    +" where C_Invoice_ID in ("+inv_id+") and processed ='Y' and C_Tax_ID > 0 ";
			
			ResultSet rs=null;
			PreparedStatement pstmt=null;		
					
			//pstmt = DB.prepareStatement(sql.toString(), null);
			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while(rs.next()){
					if(rs.getBigDecimal(1) != null)
						taxAmt=rs.getBigDecimal(1);
				}
				//rs.close();
				//pstmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}
		return taxAmt;
	}
*/
	BigDecimal TotalSystemTDS=Env.ZERO;
	private BigDecimal getTaxAmt()
	{
		BigDecimal taxAmt=Env.ZERO;
		String inv_id="";
		BigDecimal TotalTDS=Env.ZERO;
		TotalSystemTDS=Env.ZERO;
		if(invList != null && invList.size() > 0){
		
			for(int i=0;i<invList.size();i++){
				int invID=(Integer)invList.get(i);
				
				for(int ii=0;ii<m_selectionList.size();ii++){
					
					Vector line=(Vector)challanList.get(ii);
					int inv_id1=(Integer)line.get(2);
					
					if(inv_id1==invID) {
						Textbox paidAmt = (Textbox)line.get(7);
						String pAmt=paidAmt.getValue();
						
						BigDecimal payAmt=Env.ZERO;
						try{
							payAmt=new BigDecimal(pAmt);
							
						}catch (Exception e1) {
							payAmt=Env.ZERO;
							continue;
						}
						String sql = " Select sum(taxAmt)"
							    +" from 	C_invoiceTax"
							    +" where C_Invoice_ID="+inv_id1
							    +" and processed ='Y' and C_Tax_ID > 0 ";
					
						ResultSet rs=null;
						PreparedStatement pstmt=null;		
								
						//pstmt = DB.prepareStatement(sql.toString(), null);
						try {
							pstmt = DB.prepareStatement(sql.toString(), null);
							rs = pstmt.executeQuery();
							while(rs.next()){
								if(rs.getBigDecimal(1) != null)
									taxAmt=rs.getBigDecimal(1);
							}
							//rs.close();
							//pstmt.close();
						} catch (SQLException e) {
							e.printStackTrace();
						}
						finally {
							DB.close(rs, pstmt);
							rs = null;
							pstmt = null;
						}
						MInvoice inv=new MInvoice(Env.getCtx(),inv_id1,null);
						if(inv.get_ID()>1) {//rifat added 16 Mr 2021
							//if(inv.getGrandTotal().equals(inv.getTotalLines())) {// new Invoice only
								BigDecimal TDS_1=taxAmt.divide(inv.getGrandTotal(), 15, BigDecimal.ROUND_HALF_UP).multiply(payAmt);
								//======Added by Shusmita on 2021-04-11 so that tds amt can not be greater than invoice tax amt
								if(TDS_1.negate().compareTo(taxAmt.negate()) > 0)
									TDS_1=taxAmt;
								line.set(10, TDS_1);
								TotalTDS=TotalTDS.add(TDS_1);
							//}
							
							//======Added by Shusmita on 2021-04-11 so that tds amt can not be greater than invoice tax amt
							BigDecimal TDS=taxAmt.divide(inv.getGrandTotal(), 15, BigDecimal.ROUND_HALF_UP).multiply(payAmt);
							if(TDS.negate().compareTo(taxAmt.negate()) > 0)
								TDS=taxAmt;
							TotalSystemTDS=TotalSystemTDS.add(TDS);
									//add(taxAmt.divide(inv.getGrandTotal(), 15, BigDecimal.ROUND_HALF_UP).multiply(payAmt));
						}
						
					}
				}			
			}
		}
		return TotalTDS;
	}
	
	BigDecimal TotalSystemVDS=Env.ZERO;
	private BigDecimal getVatAmt()
	{
		BigDecimal taxAmt=Env.ZERO;
		String inv_id="";
		BigDecimal TotalTDS=Env.ZERO;
		TotalSystemVDS=Env.ZERO;
		if(invList != null && invList.size() > 0){
		
			for(int i=0;i<invList.size();i++){
				int invID=(Integer)invList.get(i);
				
				for(int ii=0;ii<m_selectionList.size();ii++){
					
					Vector line=(Vector)challanList.get(ii);
					int inv_id1=(Integer)line.get(2);
					
					if(inv_id1==invID) {
						Textbox paidAmt = (Textbox)line.get(7);
						String pAmt=paidAmt.getValue();
						
						BigDecimal payAmt=Env.ZERO;
						try{
							payAmt=new BigDecimal(pAmt);
							
						}catch (Exception e1) {
							payAmt=Env.ZERO;
							continue;
						}
						String sql = " Select sum(vatAmt)"
							    +" from 	C_invoiceTax"
							    +" where C_Invoice_ID="+inv_id1
							    +" and processed ='Y' and C_Tax_ID > 0 ";
					
						ResultSet rs=null;
						PreparedStatement pstmt=null;		
								
						//pstmt = DB.prepareStatement(sql.toString(), null);
						try {
							pstmt = DB.prepareStatement(sql.toString(), null);
							rs = pstmt.executeQuery();
							while(rs.next()){
								if(rs.getBigDecimal(1) != null)
									taxAmt=rs.getBigDecimal(1);
							}
							//rs.close();
							//pstmt.close();
						} catch (SQLException e) {
							e.printStackTrace();
						}
						finally {
							DB.close(rs, pstmt);
							rs = null;
							pstmt = null;
						}
						MInvoice inv=new MInvoice(Env.getCtx(),inv_id1,null);
						if(inv.get_ID()>1) {//rifat added 16 Mr 2021
							if(inv.getGrandTotal().equals(inv.getTotalLines())) {// new Invoice only
								BigDecimal TDS_1=taxAmt.divide(inv.getGrandTotal(), 15, BigDecimal.ROUND_HALF_UP).multiply(payAmt);
								//======Added by Shusmita on 2021-04-11 so that tds amt can not be greater than invoice tax amt
								if(TDS_1.negate().compareTo(taxAmt.negate()) > 0)
									TDS_1=taxAmt;
								line.set(11, TDS_1);
								TotalTDS=TotalTDS.add(TDS_1);
							}
							
							//======Added by Shusmita on 2021-04-11 so that tds amt can not be greater than invoice tax amt
							BigDecimal TDS=taxAmt.divide(inv.getGrandTotal(), 15, BigDecimal.ROUND_HALF_UP).multiply(payAmt);
							if(TDS.negate().compareTo(taxAmt.negate()) > 0)
								TDS=taxAmt;
							TotalSystemVDS=TotalSystemVDS.add(TDS);
									//add(taxAmt.divide(inv.getGrandTotal(), 15, BigDecimal.ROUND_HALF_UP).multiply(payAmt));
						}
						
					}
				}			
			}
		}
		return TotalTDS;
	}

	private void addDisplay(String challan_no,int mr_id,int inv_id,int bill_MR_ID) {

		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setStyle("background:" + (challanList.size() % 2 == 0 ? "#ffffff" : "#f8fafc") + ";");
		Vector line =new Vector();

		Checkbox cb = new Checkbox();
		//cb.setImage("/images/Cancel16.png"); //rifat blocked
		cb.setImage(ThemeManager.getThemeResource("images/Delete16.png"));
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		rcvProductColRow.appendCellChild(cb,1);
		
		if(bill_MR_ID > 0) cb.setEnabled(false);
		
		Label prodlabel = new Label();
		prodlabel.setValue(challan_no);
		prodlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(prodlabel,2);
		
		Label mrlabel = new Label("");
		if(mr_id > 0){
			MInOut mr=new MInOut(Env.getCtx(),mr_id,null);
			mrlabel.setValue(mr.getDocumentNo());
			//mrlabel.setStyle("font-size: 13px");
			mrlabel.addEventListener(Events.ON_CLICK, this);
			mrlabel.setStyle("font-size: 13px;cursor: pointer; text-decoration: underline;color:blue");
			rcvProductColRow.appendCellChild(mrlabel,2);
		}
		else{
			rcvProductColRow.appendCellChild(mrlabel,2);
		}
		
		Label minvlabel = new Label("");
		BigDecimal unallocatedAmt=Env.ZERO;
		Label unallocatedLabel=new Label("");
		if(inv_id > 0){
			MInvoice minv=new MInvoice(Env.getCtx(),inv_id,null);
			minvlabel.setValue(minv.getDocumentNo());
			minvlabel.addEventListener(Events.ON_CLICK, this);
			minvlabel.setStyle("font-size: 13px;cursor: pointer; text-decoration: underline;color:blue");
			//minvlabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(minvlabel,2);
			
			Label minvTotallabel = new Label(""+AMOUNT_FORMAT_SIX.format(minv.getGrandTotal()));
			//minvTotallabel.setStyle("font-size: 13px");
			minvTotallabel.setStyle(AMOUNT_STYLE);
			
			rcvProductColRow.appendCellChild(minvTotallabel,2);
			
	        unallocatedAmt=minv.getGrandTotal().subtract(getUnAllocatedAmount(inv_id));
	        unallocatedLabel.setTooltip(""+unallocatedAmt);
	        unallocatedLabel.setValue(""+AMOUNT_FORMAT_SIX.format(unallocatedAmt.setScale(6,BigDecimal.ROUND_DOWN)));
	        rcvProductColRow.appendCellChild(unallocatedLabel,3);
	        
	        unallocatedLabel.setStyle(AMOUNT_STYLE);
		}
		else{
			rcvProductColRow.appendCellChild(minvlabel,2);
			rcvProductColRow.appendCellChild(new Label(""),2);
			unallocatedLabel.setValue("");
			rcvProductColRow.appendCellChild(unallocatedLabel,3);
		}

		Textbox paidAmt = new Textbox();
		paidAmt.setValue(""+unallocatedAmt.setScale(6,BigDecimal.ROUND_DOWN)); //0,BigDecimal.ROUND_FLOOR
		paidAmt.setWidth("100px");
		paidAmt.setStyle("text-align:right");
		paidAmt.addEventListener(Events.ON_OK, this);
		paidAmt.addEventListener(Events.ON_CHANGE, this);
		rcvProductColRow.appendCellChild(paidAmt,2);
		
		Checkbox cb1 = new Checkbox();
		cb1.setSelected(false);
		cb1.setEnabled(false);
		rcvProductColRow.appendCellChild(cb1,3);
		
		Checkbox cb2 = new Checkbox();
		cb2.setSelected(false);
		cb2.setEnabled(false);
		rcvProductColRow.appendCellChild(cb2,2);
		
		if(bill_MR_ID > 0){
			X_T_Bill_MR blmr=new X_T_Bill_MR(Env.getCtx(),bill_MR_ID,null);
			if(blmr.getPaymentAmt().compareTo(Env.ZERO) > 0)
				//paidAmt.setValue(""+blmr.getPaymentAmt());
				paidAmt.setValue( AMOUNT_FORMAT_SIX.format( blmr.getPaymentAmt()  ) );
			
			//====Added on 2021-04-08 by shusmita
			if(blmr.getPaymentAmt().compareTo(unallocatedAmt) > 0)
					//paidAmt.setValue(""+unallocatedAmt.setScale(6,BigDecimal.ROUND_DOWN));
					paidAmt.setValue( AMOUNT_FORMAT_SIX.format( unallocatedAmt  ) );
			cb1.setSelected(blmr.issupplierChallanCheck());
			cb2.setSelected(blmr.isinvoiceCheck());
		}
		
		if(C_Invoice_ID > 0){
			prodlabel.setValue("");
		}
		if(inv_id <= 0){
			paidAmt.setValue("0.00");
			paidAmt.setEnabled(false);
		}
		if(getAlreadyInBill(inv_id) > 0){
			paidAmt.setValue("0.00");
			paidAmt.setEnabled(false);
		}
		
		m_selectionList.add(cb);
		line.add(challan_no);
		line.add(mr_id);
		line.add(inv_id);
		line.add(bill_MR_ID);
		line.add(cb1);
		line.add(mrlabel);
		line.add(minvlabel);
		line.add(paidAmt);
		line.add(cb2);
		
		//=============
		line.add(unallocatedLabel);
		line.add(Env.ZERO);// Rifat Added for TDS AMT
		line.add(Env.ZERO);// Added for VDS AMT by Shusmita


		challanList.add(line);
		mrList.add(mr_id);
		invList.add(inv_id);
		
		paidAmt.setStyle(AMOUNT_STYLE);
		ZKUpdateUtil.setWidth(paidAmt, "100%");
		
	} // addDisplay
	public void addReceiveLines1() {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}

		rcvProductColRow = rcvProductRows.newRow();

		rcvProductColRow.setStyle("background:" + DARK + ";position:sticky;top:0;z-index:1;");

		Label t = new Label("Delete");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,1);

		t = new Label("Challan No");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("MR No");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Invoice No");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Invoice Amount");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("UnAllocated Amount");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Paid Amount");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Supplier Challan Check");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Invoice Check");
		t.setStyle(RCV_HDR);
		rcvProductColRow.appendCellChild(t,2);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		// Bounded height with its own scrollbar so the challan/MR/invoice list
		// scrolls independently of the rest of the (already scrollable) form.
		rcvDataListPanel.setStyle("width:100%;max-height:300px;overflow-y:auto;overflow-x:auto;" +
			"border:1px solid " + BDR + ";border-radius:8px;margin-top:6px;box-sizing:border-box;");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Challan / Service Invoice List";

		Caption title = new Caption(title1);
		title.setStyle(captionStyle(C_RECEIVE));
		grpReceivePanel.appendChild(title);
	} // addBOMLines
	private void addDisplay1(Vector line,Checkbox cb) {

		String challan_no=(String)line.get(0);
		int mr_id=(Integer)line.get(1);
		int inv_id=(Integer)line.get(2);
		int bill_MR_ID=(Integer)line.get(3);
		Checkbox ccb=(Checkbox)line.get(4);
		Label mrLabel=(Label)line.get(5);
		Label minvLabel=(Label)line.get(6);
		Textbox paidAmt = (Textbox)line.get(7);
		Checkbox icb=(Checkbox)line.get(8);
		Label unallocatedLabel=(Label)line.get(9);;


		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setStyle("background:" +
			(rcvProductRows.getChildren().size() % 2 == 0 ? "#ffffff" : "#f8fafc") + ";");

		/*Checkbox cb = new Checkbox();
		cb.setImage("/images/Cancel16.png");
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	*/
		rcvProductColRow.appendCellChild(cb,1);
		
		if(bill_MR_ID > 0) cb.setEnabled(false);
		
		Label prodlabel = new Label(challan_no);
		prodlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(prodlabel,2);
		
		//MInOut mr=new MInOut(Env.getCtx(),mr_id,null);
		//Label mrlabel = new Label(mr.getDocumentNo());
		//mrlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(mrLabel,2);
		
		MInvoice minv=new MInvoice(Env.getCtx(),inv_id,null);
		//Label minvlabel = new Label(minv.getDocumentNo());
		//minvlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(minvLabel,2);
		
		Label minvTotallabel = new Label(""+minv.getGrandTotal());
		minvTotallabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(minvTotallabel,2);
		
        BigDecimal unallocatedAmt=minv.getGrandTotal().subtract(getUnAllocatedAmount(inv_id));
        unallocatedLabel.setValue(""+unallocatedAmt.setScale(2,BigDecimal.ROUND_DOWN));
        unallocatedLabel.setTooltip(""+unallocatedAmt);
        rcvProductColRow.appendCellChild(unallocatedLabel,3);

		rcvProductColRow.appendCellChild(paidAmt,2);

		rcvProductColRow.appendCellChild(ccb,3);
		
		rcvProductColRow.appendCellChild(icb,2);
		
		if(bill_MR_ID > 0){
			X_T_Bill_MR blmr=new X_T_Bill_MR(Env.getCtx(),bill_MR_ID,null);
			paidAmt.setValue(""+blmr.getPaymentAmt());
			ccb.setSelected(blmr.issupplierChallanCheck());
			icb.setSelected(blmr.isinvoiceCheck());
		}
		if(C_Invoice_ID > 0){
			prodlabel.setValue("");
		}
		if(inv_id <= 0){
			paidAmt.setValue("0.00");
			paidAmt.setEnabled(false);
		}
		if(getAlreadyInBill(inv_id) > 0){
			paidAmt.setValue("0.00");
			paidAmt.setEnabled(false);
		}
		
	} // addDisplay
	
	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	
	int invoice_BP_ID=0;
	private void move_isCheck() {
		invoice_BP_ID= 0;
		try {

			if(T_Bill_Checking_ID > 0){ //billNoField.getValue() != null && !billNoField.getValue().equals("")
				MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
				if(!bill.getDocStatus().equals("DR") && !bill.getDocStatus().equals("NA"))
				{
					FDialog.error(m_WindowNo, form, "Error","Document is already processed. Please check.");
					isEntered = false;
					return;
				}			
			}
			else{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Bill Number.");
				isEntered = false;
				return;
			}
			
			if(!rejectField.isChecked()){
								
				if(C_Order_ID <= 0)
				{
					MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
	
					if(bill.isAdvancePayment() == false && C_Invoice_ID <=0)
					{
						FDialog.error(m_WindowNo, form, "Error","Enter Valid Invoice Number.");
						isEntered = false;
						return;
					}
				}
				
				if(C_Invoice_ID <= 0)
				{
					MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
	
					if(bill.isAdvancePayment() == false && C_Order_ID <=0)
					{
						FDialog.error(m_WindowNo, form, "Error","Enter Valid Purchase Order Number.");
						isEntered = false;
						return;
					}
				}
				
				//=================+Added on 2020-02-12
				MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
				
				//==========+Added on 2022-07-25  For Checking Routing No
				if(paymentType_ID == 3 || paymentType_ID == 4 || paymentType_ID == 5 || paymentType_ID == 6 || paymentType_ID == 7 ){
					MBPartner bp = new MBPartner (Env.getCtx(),bill.getC_BPartner_ID(),null);
					int bpBank_Acc_ID=getBPBankAcc(bill.getC_BPartner_ID());
					if(bpBank_Acc_ID > 0) {
						MBPBankAccount bpc = new MBPBankAccount(Env.getCtx(),bpBank_Acc_ID,null);
						
						if(bpc.getC_Bank_ID() <= 0) {
							FDialog.error(m_WindowNo, form, "Error"," BP Bank not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
							paymentType_ID=0;
							cashSelectionField.setValue(null);
							return;
						}
						
						if(bpc.getAccountNo()== null || bpc.getAccountNo().equals("")) {
							FDialog.error(m_WindowNo, form, "Error"," BP accountno not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
							paymentType_ID=0;
							cashSelectionField.setValue(null);
							return;
						}
						if(routingno == null || routingno.equals("") ) {
							FDialog.error(m_WindowNo, form, "Error"," BP routing no not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
							paymentType_ID=0;
							cashSelectionField.setValue(null);
							return;
						}
						else {
							if(routingno.length() != 9) {
								FDialog.error(m_WindowNo, form, "Error"," BP routing no must be 9 digit."
										+ " Invoice Financing/RTGS/BEFTN option can not be applicable. Routing No : "+routingno);
								paymentType_ID=0;
								cashSelectionField.setValue(null);
								return;
							}
						}
						if(bpc.getA_Street() == null || bpc.getA_Street().equals("")) {
							FDialog.error(m_WindowNo, form, "Error"," BP bank acc branch not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
							paymentType_ID=0;
							cashSelectionField.setValue(null);
							return;
						}
					}
					else {
						FDialog.error(m_WindowNo, form, "Error"," BP account info not found.Invoice Financing/RTGS/BEFTN option can not be applicable.");
						paymentType_ID=0;
						cashSelectionField.setValue(null);
						return;
					}
				}
				//============

				int old_C_BPartner_ID=0;
				
				//===added by ayesha 24oct21
				boolean ispicked=false;
				int prev_C_Activity_ID = 0;  
				//end
				
				//====Added by Shusmita to add activity only for Agent BP Group on 2022-02-16
				MBPartner bp = new MBPartner(Env.getCtx(),bill.getC_BPartner_ID(),get_TrxName());
				MBPGroup bpg = new MBPGroup(Env.getCtx(),bp.getC_BP_Group_ID(),get_TrxName());

				String bpartner_group_name=bpg.getName();
				boolean isAgent=false;
				if(bpartner_group_name !=null)
				{
					isAgent=bpartner_group_name.contains("Agent");
				}
				//====End by Shusmita
				
				boolean prev_InvFinancing=false;
				
				for(int i=0;i<m_selectionList.size();i++){
					
					Vector line=(Vector)challanList.get(i);
					
					String challan_no=(String)line.get(0);
					int mr_id=(Integer)line.get(1);
					int inv_id=(Integer)line.get(2);
					int bill_MR_ID=(Integer)line.get(3);
					Checkbox ccb=(Checkbox)line.get(4);
					Label mrLabel=(Label)line.get(5);
					Label minvLabel=(Label)line.get(6);
					Textbox paidAmt = (Textbox)line.get(7);
					Checkbox icb=(Checkbox)line.get(8);

					MInvoiceExt inv=new MInvoiceExt(Env.getCtx(),inv_id,null);

					if(inv_id<=0){
						continue;
					}
					
					if(i == 0)
						prev_InvFinancing=inv.Isinvoicefinancing();
					
					String payment_Type=" Not Invoice Financing ";
					String cpayment_Type=" Not Invoice Financing ";

					if(prev_InvFinancing)
						payment_Type=" Invoice Financing ";
					
					if(inv.Isinvoicefinancing())
						cpayment_Type=" Invoice Financing ";
					/**
					 * Rifat blocked 07 july 2022
					if(inv.Isinvoicefinancing() != prev_InvFinancing) {
						FDialog.error(m_WindowNo, form, "Error","All invoice added in this bill should be with same payment type."
								+ " <br> First Invoice in this list is "+payment_Type
								+ " <br> Invoice "+inv.getDocumentNo()+" is "+cpayment_Type);
						return;					
					}
					*/
					
					if(isAgent) { //====Added by Shusmita to add activity only for Agent BP Group on 2022-02-16
						//============by ayesha 24oct21
						if(prev_C_Activity_ID <= 0  && ispicked==false) {
							prev_C_Activity_ID= inv.getC_Activity_ID();
							ispicked= true;
						}
						else {
							if(prev_C_Activity_ID !=  inv.getC_Activity_ID()) {
								
								FDialog.error(m_WindowNo, "Activity Should be same for all selected invoice. Please check invoice: "+inv.getDocumentNo()+" with others.");
								isEntered = false;
								return;
							}
						}
						//end
					}
					
					if(getAlreadyInBill(inv_id) > 0){
						continue;
					}
					
					if(C_Order_ID > 0)
					{
						MOrder ordr=new MOrder (Env.getCtx(),C_Order_ID,null);
		
						if(ordr.getC_DocType_ID()>0){
							 MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
							if (!dt.getName().equals("L/C Purchase Order")){
								if(inv.getC_BPartner_ID() != ordr.getC_BPartner_ID()) {
									FDialog.error(m_WindowNo, "Purchase Order BP and Invoice BP must be same.");
									isEntered = false;
									return;
								}
							}							
						 }
					}
					
					if(old_C_BPartner_ID==0) {
						old_C_BPartner_ID=inv.getC_BPartner_ID();
						invoice_BP_ID = old_C_BPartner_ID;
					}
					if(old_C_BPartner_ID != inv.getC_BPartner_ID()) {
						FDialog.error(m_WindowNo, "All Invoice BP included in this bill must be same.");
						isEntered = false;
						return;
					}

					int invOrg_id=invOrgCheckWithGivenOrg(inv_id,bill.getAD_Org_ID());
					MOrg org=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
					
					if(invOrg_id <= 0){
						FDialog.error(m_WindowNo, "Invoice Org is not matched with Bill/PO Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org.getName());
						isEntered = false;
						return;
					}					
				}
				//=================End on 2020-02-12
				
				if(isComplete == true){
										
					Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
					String isPeriodOpen1= isPeriodOpen(DateTrx);
					if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
					{
						isPeriodOpen1="Period for Current Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
						isEntered = false;
						return ;
					}
					
					if(bill.isAdvancePayment() == false && supplierVatChallanCheck_ID <=0)
					{
						//if(C_Invoice_ID == 0)
						//{
							FDialog.error(m_WindowNo, form, "Error","Please Enter Supplier Vat Challan Check.");
							isEntered = false;
							return;
						//}
					}
					
					if(bill.isAdvancePayment() == false && supplierVatChallanCheck_ID == 2)
					{
						if(supplierVatChallanCommentField.getValue() == "")
						{
							FDialog.error(m_WindowNo, form, "Error","Please Write Comment For Not Applicable Supplier Vat Challan.");
							isEntered = false;
							return;
						}
					}
					
					
					if(vatDeductionCheck_ID<=0){
						
						if(C_Invoice_ID == 0)
						{
							FDialog.error(m_WindowNo, form, "Error","Please Enter VAT Deduction at Source Check.");
							isEntered = false;
							return;
						}
					}
					
					if(vatDeductionCheck_ID == 2)
					{
						//System.out.println(vatDeductionCommentField.getValue());
						if(vatDeductionCommentField.getValue() == "")
						{
							FDialog.error(m_WindowNo, form, "Error","Please Write Comment For Not Applicable VAT Deduction.");
							isEntered = false;
							return;
						}
					}
					
					
					if(taxDeductionCheck_ID<=0){
						if(C_Invoice_ID == 0)
						{
							FDialog.error(m_WindowNo, form, "Error","Please Enter Tax Deduction at Source at Suppliers End Check.");
							isEntered = false;
							return;
						}
					}
					if(taxDeductionCheck_ID == 2)
					{
						if(taxDeductionCommentField.getValue() == "")
						{
							FDialog.error(m_WindowNo, form, "Error","Please Write Comment For Not Applicable  Tax Deduction at Source at Suppliers.");
							isEntered = false;
							return;
						}
					}
					if( bill.isAdvancePayment() == false && advanceDeductionCheck_ID<=0){
						if(C_Invoice_ID == 0)
						{
							FDialog.error(m_WindowNo, form, "Error","Please Enter Advance Deduction From Partner Ledger Check.");
							isEntered = false;
							return;
						}
					}
					if(bill.isAdvancePayment() == false && advanceDeductionCheck_ID == 2)
					{
						if(advanceDeductionCommentField.getValue()=="")
						{
							FDialog.error(m_WindowNo, form, "Error","Please Write Comment For Not Applicable Advance Deduction From Partner Ledger Check.");
							isEntered = false;
							return;
						}
					}
					
					
					if(otherDeductionCheck_ID<=0){
						if(C_Invoice_ID == 0)
						{
							FDialog.error(m_WindowNo, form, "Error","Please Enter Other Deduction Check.");
							isEntered = false;
							return;
						}
					}
					
					if(otherDeductionCheck_ID==2)
					{
						if(otherdeductedAmountField.getValue() == null || otherdeductedAmountField.getValue().toString().isEmpty())
						{
							FDialog.error(m_WindowNo, form, "Error","Please Write Comment For Not Applicable Other Deduction.");
							isEntered = false;
							return;
						}
					}
					
					/*if(invTaxDeductionCheck_ID<=0){
						FDialog.error(m_WindowNo, form, "Error","Please Enter Tax Deduction From Invoice Check.");
						return;
					}*/
		
					BigDecimal totalDeduction=Env.ZERO;
					
					if(vatDeductionCheck_ID == 1 || vatDeductionCheck_ID == 3){
						BigDecimal deductedVatAmount=Env.ZERO;
						
						//==========Added on 2022-07-26 by Shusmita
						BigDecimal sdeductedVatAmount =Env.ZERO;						
						if(sdeductedVatAmountField.getValue() != null){								
							sdeductedVatAmount= (BigDecimal)sdeductedVatAmountField.getValue();								
						}
						
						//BigDecimal deductedVatAmount=Env.ZERO;
						if(deductedVatAmountField.getValue() != null){
							deductedVatAmount = (BigDecimal)deductedVatAmountField.getValue();
							if(vatDeductionCheck_ID == 3 && deductedVatAmount.compareTo(Env.ZERO) <= 0){
								FDialog.error(m_WindowNo, form, "Error","Manually Deducted VAT amount must be greater than Zero.");
								isEntered = false;
								return;
							}
						}
						else{
							if(vatDeductionCheck_ID == 3) {
								FDialog.error(m_WindowNo, form, "Error","Please Enter Manually deducted VAT amount.");
								isEntered = false;
								return;
							}
						}
						
						BigDecimal totaldeductedVatAmount = sdeductedVatAmount.add(deductedVatAmount);
						if(totaldeductedVatAmount.compareTo(Env.ZERO) <= 0){
							FDialog.error(m_WindowNo, form, "Error","Total Deducted VAT amount must be greater than Zero.");
							isEntered = false;
							return;
						}

						
						if(deductedVatAmount.compareTo(Env.ZERO) > 0 && vat_Charge_ID <= 0){
							FDialog.error(m_WindowNo, form, "Error","Please Select Service Product for VAT."); //Charge
							isEntered = false;
							return;
						}
						totalDeduction=totalDeduction.add(deductedVatAmount);
					}
					
					if(taxDeductionCheck_ID == 1){
						BigDecimal deductedTaxAmount=Env.ZERO;
						BigDecimal sdeductedTaxAmount=Env.ZERO;
		
						if(deductedTaxAmountField.getValue() != null){
							deductedTaxAmount = (BigDecimal)deductedTaxAmountField.getValue();
						}
						if(sdeductedTaxAmountField.getValue() != null){
							sdeductedTaxAmount = (BigDecimal)sdeductedTaxAmountField.getValue();
						}
						
						BigDecimal totalTaxAmt=deductedTaxAmount.add(sdeductedTaxAmount);
						if(totalTaxAmt.compareTo(Env.ZERO) <= 0){
							FDialog.error(m_WindowNo, form, "Error","TAX Deduction amount must be greater than Zero as you select Applicable.");
							isEntered = false;
							return;
						}	
						/*if(tax_Charge_ID <= 0 && deductedTaxAmount.compareTo(Env.ZERO) > 0){ //==========Newly added on 02-07-2019  && deductedTaxAmount.compareTo(Env.ZERO) > 0
							FDialog.error(m_WindowNo, form, "Error","Please Select Charge for TAX.");
							isEntered = false;
							return;
						}
						if(taxAmtList == null || taxAmtList.size() <= 0) {
							FDialog.error(m_WindowNo, form, "Error","Please Add Manual TAX with Section.");
							isEntered = false;
							return;
						}*/
						totalDeduction=totalDeduction.add(deductedTaxAmount); // //================02-07-2019 after live =========totalTaxAmt
		
					}
					else if(taxDeductionCheck_ID == 2){
						BigDecimal sdeductedTaxAmount=Env.ZERO;
		
						if(sdeductedTaxAmountField.getValue() != null){
							sdeductedTaxAmount = (BigDecimal)sdeductedTaxAmountField.getValue();
							if(sdeductedTaxAmount.compareTo(Env.ZERO) > 0){
								FDialog.error(m_WindowNo, form, "Error","Tax Deduction at Source at Suppliers End Check can not be Not Applicable as deducted TAX amount from system is greater than Zero.");
								isEntered = false;
								return;
							}
						}
					}
					
					if(bill.isAdvancePayment() == false && advanceDeductionCheck_ID == 1){
						BigDecimal deductedAdvAmount=Env.ZERO;
						if(deductedAdvanceAmountField.getValue() != null){
							deductedAdvAmount = (BigDecimal)deductedAdvanceAmountField.getValue();
							if(deductedAdvAmount.compareTo(Env.ZERO) <= 0){
								FDialog.error(m_WindowNo, form, "Error","Advance Deduction Amount can not be equal to or less than Zero as you select Applicable.");
								isEntered = false;
								return;
							}
						}
						/*if(vat_Charge_ID <= 0){
							FDialog.error(m_WindowNo, form, "Error","Please Select Charge for Advance Amount.");
							return;
						}*/
						totalDeduction=totalDeduction.add(deductedAdvAmount);
					}
		
					if(otherDeductionCheck_ID == 1) {
						BigDecimal deductedOtherAmount=Env.ZERO;
						if(otherdeductedAmountField.getValue() != null){
							deductedOtherAmount = (BigDecimal)otherdeductedAmountField.getValue();
							if(deductedOtherAmount.compareTo(Env.ZERO) <= 0){
								FDialog.error(m_WindowNo, form, "Error","Other Deduction Amount can not be equal to or less than Zero as you select Applicable.");
								isEntered = false;
								return;
							}
						}
						if(other_Charge_ID <= 0){
							FDialog.error(m_WindowNo, form, "Error","Please Select Service Product for Other Deduction.");
							isEntered = false;
							return;
						}
						totalDeduction=totalDeduction.add(deductedOtherAmount);
					}
		
					BigDecimal billAmt=Env.ZERO;
					if(billAmountField.getValue()==null){
						FDialog.error(m_WindowNo, form, "Error","Please Enter Bill Amount.");
						isEntered = false;
						return;
					}
					else{
						billAmt=(BigDecimal)billAmountField.getValue();
						if(billAmt.compareTo(Env.ZERO) <= 0){
							FDialog.error(m_WindowNo, form, "Error","Submitted Bill Amount must be greater than ZERO.");
							isEntered = false;
							return;
						}
					}
					if(bill.isAdvancePayment() == false){
						
					
					if(challanList == null || challanList.size() <= 0){
						FDialog.error(m_WindowNo, form, "Error","No MR/Invoice List Found for submitted bill.");
						isEntered = false;
						return;
					}
					BigDecimal totalInv=Env.ZERO;
					old_C_BPartner_ID=0;
					for(int i=0;i<m_selectionList.size();i++){
						
						Vector line=(Vector)challanList.get(i);
						
						String challan_no=(String)line.get(0);
						int mr_id=(Integer)line.get(1);
						int inv_id=(Integer)line.get(2);
						int bill_MR_ID=(Integer)line.get(3);
						Checkbox ccb=(Checkbox)line.get(4);
						Label mrLabel=(Label)line.get(5);
						Label minvLabel=(Label)line.get(6);
						Textbox paidAmt = (Textbox)line.get(7);
						Checkbox icb=(Checkbox)line.get(8);
	
						MInvoice inv=new MInvoice(Env.getCtx(),inv_id,null);
		
						if(inv_id<=0){
							continue;
							//FDialog.error(m_WindowNo, form, "Error","Invoice not found for submitted challan : "+challan_no);
							//return;
						}
						
						if(getAlreadyInBill(inv_id) > 0){
							continue;
							//FDialog.error(m_WindowNo, form, "Error", "Given invoice is already included in other bill. Challan : "+challan_no+"  Invoice : "+inv.getDocumentNo());
							//return;
						}
						
						String pAmt=paidAmt.getValue();
						
						BigDecimal payAmt=Env.ZERO;
						try{
							payAmt=new BigDecimal(pAmt);
							//=======Changed on 2019-09-24 to include 100% allocated invoice (with advance payment) in approval process
							if(payAmt.compareTo(Env.ZERO) < 0){
								FDialog.error(m_WindowNo, form, "Error", "Paid Amount can not be negative for Challan : "+challan_no+"  Invoice : "+inv.getDocumentNo());
								isEntered = false;
								return;
							}
							
						}catch (Exception e1) {
							FDialog.error(m_WindowNo, form, "Error", "Please enter correct qty for Challan : "+challan_no+"  Invoice : "+inv.getDocumentNo());
							isEntered = false;
							return;
						}
						
				        BigDecimal unallocatedAmt=(inv.getGrandTotal().subtract(getUnAllocatedAmount(inv_id))); //.setScale(2,BigDecimal.ROUND_HALF_UP); //BigDecimal.ROUND_FLOOR
				        if(payAmt.compareTo(unallocatedAmt)>0){
							FDialog.error(m_WindowNo, form, "Error", "Paid Amount must be less than or equal to unallocated amount for Challan : "+challan_no+"  Invoice : "+inv.getDocumentNo());
							isEntered = false;
							return;
						}
				        
						if(mr_id > 0 && !ccb.isChecked()){
							FDialog.error(m_WindowNo, form, "Error","Material Receipt not checked. : "+challan_no);
							isEntered = false;
							return;
						}
						if(inv_id > 0 && !icb.isChecked()){
							FDialog.error(m_WindowNo, form, "Error","Invoice not checked. : "+challan_no);
							isEntered = false;
							return;
						}
						
						//=============Added on 2019-12-31 by shusmita for checking inv org with po/bill org
						int invOrg_id=invOrgCheckWithGivenOrg(inv_id,bill.getAD_Org_ID());
						MOrg org=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
						
						if(invOrg_id <= 0){
							FDialog.error(m_WindowNo, "Invoice Org is not matched with Bill/PO Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org.getName());
							isEntered = false;
							return;
						}		
						//=============End on 2019-12-31 by shusmita for checking inv org with po/bill org
						
						if(old_C_BPartner_ID==0) {
							old_C_BPartner_ID=inv.getC_BPartner_ID();
							invoice_BP_ID = old_C_BPartner_ID;
						}
						if(old_C_BPartner_ID != inv.getC_BPartner_ID()) {
							FDialog.error(m_WindowNo, "All Invoice BP included in this bill must be same.");
							isEntered = false;
							return;
						}

						if(C_Order_ID > 0)
						{
							MOrder ordr=new MOrder (Env.getCtx(),C_Order_ID,null);
			
							if(ordr.getC_DocType_ID()>0){
								 MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
								if (!dt.getName().equals("L/C Purchase Order")){
									if(inv.getC_BPartner_ID() != ordr.getC_BPartner_ID()) {
									FDialog.error(m_WindowNo, "Purchase Order BP and Invoice BP must be same.");
									isEntered = false;
									return;
									}
								}							
							 }
						}
						totalInv=totalInv.add(payAmt); //inv.getGrandTotal()				
					}
					//===============Advance Allocation Mandatory==========
					
					BigDecimal advPayAmt=getAdvancePayment();
					BigDecimal advAllocatedAmt=getAdvanceAmount();
					
					if(!partialAllocationField.isChecked() && advPayAmt.compareTo(advAllocatedAmt) > 0){
						FDialog.error(m_WindowNo, form, "Error","Advance Amount must be fully allocated with invoices of this bill.");
						isEntered = false;
						return;
					}
					
					if(partialAllocationField.isChecked() && advAllocatedAmt.compareTo(Env.ZERO) <= 0){
						FDialog.error(m_WindowNo, form, "Error","Advance Amount must be partially allocated with invoices of this bill.");
						isEntered = false;
						return;
					}
		
					
					//==========End
					totalInv=totalInv.subtract(totalDeduction);;
	
					//BigDecimal netAmount=Env.ZERO;
					//if(actualBillAmtField.getValue() != null && !actualBillAmtField.getValue().equals("")){
					//	netAmount=new BigDecimal(actualBillAmtField.getValue());
					//}
					
					BigDecimal netAmount =  getAmount(actualBillAmtField.getValue());
					
					if(netAmount.compareTo(Env.ZERO) < 0){
						FDialog.error(m_WindowNo, form, "Error","Net Payable Amount can not be negative.");
						isEntered = false;
						return;
					}
					if(netAmount.compareTo(billAmt) > 0){
						FDialog.error(m_WindowNo, form, "Error","Submitted Bill Amount must be greater or equal to actual Invoice Amount.");
						isEntered = false;
						return;
					}
					}
					
					if(isComplete==true && forwardTo_ID <= 0){
						FDialog.error(m_WindowNo, form, "Error","Please Select Forward To.");
						isEntered = false;
						return;
					}
					if(isComplete==true && forwardTo_ID > 0){
						boolean isApproved=false;
						MUser user = new MUser(Env.getCtx(), forwardTo_ID,null);
						//BigDecimal netAmount=new BigDecimal(actualBillAmtField.getValue());
						
						BigDecimal netAmount =  getAmount(actualBillAmtField.getValue());
						
							//	Get Roles of User
							MRole[] roles = user.getRoles(AD_Org_ID);
							for (int i = 0; i < roles.length; i++)
							{
								MRole role = roles[i];

								BigDecimal roleAmt = role.getAmtApproval();
								if (roleAmt == null || roleAmt.signum() == 0)
									continue;
								
								if(netAmount.compareTo(roleAmt) <= 0){
									isApproved=true;
								}								
							}
							
							if(!isApproved){
								FDialog.error(m_WindowNo, form, "Error","Approval amount of Forward To user is less than Net Payable Amount.");
								isEntered = false;
								return;
							}
							
					}
					
					if(securityDepositField.getValue() != null){
						BigDecimal sdAmount=(BigDecimal)securityDepositField.getValue();
						if(sdAmount.compareTo(Env.ZERO) < 0){
							FDialog.error(m_WindowNo, form, "Error","Security Deposit Amount can not be negative.");
							isEntered = false;
							return;
						}
						else{
							if(sdAmount.compareTo(Env.ZERO) > 0 && securityDeposit_Charge_ID <= 0){
								FDialog.error(m_WindowNo, form, "Error","Please Select Security Deposit Charge.");
								isEntered = false;
								return;
							}
						}
					}
					
					//================Added by Shusmita on 2023-02-01 for Mushak and challan issue date mandatory checking
					
					if(supplierVatChallanCheck_ID == 1) {

						if(vatDeductionCheck_ID == 1 || vatDeductionCheck_ID == 3){
							BigDecimal deductedVatAmount=Env.ZERO;
							BigDecimal sdeductedVatAmount =Env.ZERO;						
							if(sdeductedVatAmountField.getValue() != null){								
								sdeductedVatAmount= (BigDecimal)sdeductedVatAmountField.getValue();								
							}
							
							if(deductedVatAmountField.getValue() != null){
								deductedVatAmount = (BigDecimal)deductedVatAmountField.getValue();							
							}
							
							BigDecimal totaldeductedVatAmount = sdeductedVatAmount.add(deductedVatAmount);
							if(totaldeductedVatAmount.compareTo(Env.ZERO) > 0){
								if(mushakField.getValue() == null || mushakField.getValue().equals("") ) {
									FDialog.error(m_WindowNo, form, "Error","Please Enter Mushak 3.6 number.");
									isEntered = false;
									return;
								}
								
								if(challanIssueDateField.getValue() == null) {
									FDialog.error(m_WindowNo, form, "Error","Please Enter Challan Issue Date.");
									isEntered = false;
									return;
								}
							}
						}
					}
					//====End by Shusmita
				}
				if(furtherQueryCheckField.isChecked()){
					if(furtherQueryCommentField.getValue() ==  null || furtherQueryCommentField.getValue().equals("") ){
						FDialog.error(m_WindowNo, form, "Error","Waiting For Queries Comment is mandatory.");
						isEntered = false;
						return;
					}						
				}	
				
				
				//=====Added by Shusmita on 2024-09-23 for advance payment charge selection
				
				if(bill.isAdvancePayment() == true && advPayCharge_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error","Please Select Advance Payment Charge.");
					isEntered = false;
					return;
				}
				
				//===End on 2024-09-23
				
			}
			
			if(paymentType_ID==0) {
				FDialog.error(m_WindowNo, form, "Error","Please Select Payment Type.");
				isEntered = false;
				return;
			}
			
			String askInfo="Do You Want To Save?";
			if(rejectField.isChecked()){
				askInfo = "Once the bill is rejected you will not get this bill again. Do You want to continue?";
				if(rejectCommentField.getValue() ==  null || rejectCommentField.getValue().equals("") ){
					FDialog.error(m_WindowNo, form, "Error","Reject Comment is mandatory.");
					isEntered = false;
					return;
				}	
			}
			
			try {
				FDialog.ask(m_WindowNo, form,"", ""+askInfo, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									cmd_save();
									isEntered = false;
								} 
								catch (Exception e) {
								// TODO: handle exception
								}
							}
							else{
								isEntered = false;
								return;
							}
					}
				});
			} 
			catch (Exception e) {
				
			}
			
			
//			boolean ask = FDialog.ask(m_WindowNo, form,askInfo );
//			if (ask) 
//			{
//				cmd_save();
//				isEntered = false;
//			} 
//			else{
//				isEntered = false;
//			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
	}	
	
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ARCreditMemo))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	
	private int getAlreadyInBill(int C_Invoice_ID)
	{
		int bill_MR_ID=0;
		
		String sql = " Select bm.T_Bill_MR_ID from T_Bill_Checking bc,T_Bill_MR bm "
				+ " where bc.T_Bill_Checking_ID=bm.T_Bill_Checking_ID  and bc.T_Bill_Checking_ID !="+T_Bill_Checking_ID
				+ " and bm.C_Invoice_ID="+C_Invoice_ID+" and bc.docstatus != 'IN'"
				+ "	and (case when bc.docstatus in ('CO','CL') and bc.ispaymentcreated='Y' then false else true end)"  //===added on 2020-01-22
				 ;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while(rs.next()){
					bill_MR_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return bill_MR_ID;
	}
	
	//=============Added on 2019-12-31 by shusmita for checking inv org with po/bill org
	private int invOrgCheckWithGivenOrg(int invID,int org_ID)
	{
		int ad_org_id=0;
		
		String sql = " Select inv.AD_org_ID"
				    +" from 	C_invoice inv"
				    +" where inv.C_Invoice_ID="+invID
				    +" and inv.AD_Org_ID in "
				    +" (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				    +" SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+org_ID
				    +" UNION "
				    +" SELECT org.ad_org_id, org.parent_org_id "
				    +" FROM included_ad_orginfo orgr, ad_orginfo org "
				    +" WHERE orgr.ad_org_id = org.parent_org_id) "
				    +" SELECT ad_org_id "
				    +" FROM included_ad_orginfo) " ;

		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){
				ad_org_id=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return ad_org_id;
	}
	//=============End on 2019-12-31 by shusmita for checking inv org with po/bill org

	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source
	 *            JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		if(source == furtherQueryCheckField){
			furtherQueryCommentField.setEnabled(furtherQueryCheckField.isChecked());
		}
		else if(source == rejectField){
			rejectCommentField.setEnabled(rejectField.isChecked());
		}
		else{

				
					try {
						FDialog.ask(m_WindowNo, form,"", "Do Tou want to delete ?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{
											for (int i = 0; i < m_selectionList.size(); i++) {
											if (source == m_selectionList.get(i)) {
											m_selectionList.remove(i);
											challanList.remove(i);
											mrList.remove(i);
											invList.remove(i);
											addReceiveLines1();
											for (int j = 0; j < challanList.size(); j++)
											{
												Vector line =(Vector)challanList.get(j);
												Checkbox cb=(Checkbox)m_selectionList.get(j);
												addDisplay1(line,cb);
											}
											getActualBillAmt();		
											break;
											}
											

											}
										} 
										catch (Exception e) {
										// TODO: handle exception
										}
									}
									else{
										return;
									}
							}
						});
					} 
					catch (Exception e) {
						
					}

					
//					boolean ask=FDialog.ask(m_WindowNo, form, "Do Tou want to delete ?");
//					if(ask)
//					{
//						m_selectionList.remove(i);
//						challanList.remove(i);
//						mrList.remove(i);
//						invList.remove(i);
//						addReceiveLines1();
//						for (int j = 0; j < challanList.size(); j++)
//						{
//							Vector line =(Vector)challanList.get(j);
//							Checkbox cb=(Checkbox)m_selectionList.get(j);
//							addDisplay1(line,cb);
//						}
//			
			
		}
		//log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection

	/**
	 * Is Selection Selected
	 * 
	 * @param source
	 *            CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	String mMovemenDocumentNo = "";

	private void cmd_save() throws Exception {
		
		if(T_Bill_Checking_ID > 0){ 
			MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
			if(!bill.getDocStatus().equals("DR") && !bill.getDocStatus().equals("NA"))
			{
				FDialog.error(m_WindowNo, form, "Error","Document is already processed. Please check.");
				isEntered = false;
				return;
			}
		}

		String supplierVatChallanCheck=null;//"";
		String vatDeductionCheck=null;//"NA";
		String taxDeductionCheck=null;//"NA";
		String advanceDeductionCheck=null;//"NA";
		String otherDeductionCheck=null;//"NA";
		String invTaxDeductionCheck=null;//"NA";
		int Submitted_By_ID=Env.getAD_User_ID(Env.getCtx());
		BigDecimal netAmount=Env.ZERO;
		
		BigDecimal deductedVatAmount=Env.ZERO;
		BigDecimal deductedTaxAmount=Env.ZERO;
		BigDecimal deductedAdvanceAmount=Env.ZERO;
		BigDecimal otherdeductedAmount=Env.ZERO;
		BigDecimal sdeductedTaxAmount = Env.ZERO;
		BigDecimal sdeductedVatAmount = Env.ZERO;
		Timestamp challanIssueDate=null;

		Timestamp checkedDate=new Timestamp(System.currentTimeMillis()); //(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
		
		BigDecimal totaldeductedTaxAmount =Env.ZERO;
		BigDecimal totaldeductedVatAmount =Env.ZERO;

		String payment_type="";
		String mushak_no="";

		if(!rejectField.isChecked()){
			if(supplierVatChallanCheck_ID == 1) supplierVatChallanCheck="C";
			if(supplierVatChallanCheck_ID == 2) supplierVatChallanCheck="NA";
			if(supplierVatChallanCheck_ID == 3) supplierVatChallanCheck="NS";
	
	
			
			if(vatDeductionCheck_ID == 1) vatDeductionCheck="Y";
			if(vatDeductionCheck_ID == 2) vatDeductionCheck="NA";
			if(vatDeductionCheck_ID == 3) vatDeductionCheck="AV";
	
			
			if(taxDeductionCheck_ID == 1) taxDeductionCheck="Y"; 
			if(taxDeductionCheck_ID == 2) taxDeductionCheck="NA";
			
		
			if(advanceDeductionCheck_ID == 1) advanceDeductionCheck="Y"; 
			if(advanceDeductionCheck_ID == 2) advanceDeductionCheck="NA";
	
		
			if(otherDeductionCheck_ID == 1) otherDeductionCheck="Y"; 
			if(otherDeductionCheck_ID == 2) otherDeductionCheck="NA";
			
		
			if(invTaxDeductionCheck_ID == 1) invTaxDeductionCheck="Y"; 
			if(invTaxDeductionCheck_ID == 2) invTaxDeductionCheck="NA";
			
			if(paymentType_ID == 1) payment_type="Cash";
			if(paymentType_ID == 2) payment_type="Bank/Cheque";
			if(paymentType_ID == 3) payment_type="Invoice Financing";
			if(paymentType_ID == 4) payment_type="RTGS Supplier"; //Added on 2021-04-04 by shusmita == added suuplier on 2021-07-01
			if(paymentType_ID == 5) payment_type="BEFTN"; //Added on 2021-04-05 by shusmita	
			if(paymentType_ID == 6) payment_type="RTGS Custom Duty"; //Added on  2021-07-01 by shusmita 
			if(paymentType_ID == 7) payment_type="Invoice Financing WHT-Bank"; //Added on  2021-09-12 by shusmita 
			
	
			deductedVatAmount=(BigDecimal)deductedVatAmountField.getValue();
			deductedTaxAmount=(BigDecimal)deductedTaxAmountField.getValue();
			deductedAdvanceAmount=(BigDecimal)deductedAdvanceAmountField.getValue();
			otherdeductedAmount=(BigDecimal)otherdeductedAmountField.getValue();
			//BigDecimal invTaxdeductedAmount=(BigDecimal)invTaxdeductedAmountField.getValue();
			sdeductedTaxAmount = (BigDecimal)sdeductedTaxAmountField.getValue();
			checkedDate=new Timestamp(System.currentTimeMillis()); //(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
			
			totaldeductedTaxAmount = sdeductedTaxAmount.add(deductedTaxAmount);
			sdeductedVatAmount= (BigDecimal)sdeductedVatAmountField.getValue();
			totaldeductedVatAmount = sdeductedVatAmount.add(deductedVatAmount);
			
			//if(actualBillAmtField.getValue() != null && !actualBillAmtField.getValue().equals("")){
			//	netAmount=new BigDecimal(actualBillAmtField.getValue());
			//}
			
			netAmount =  getAmount(actualBillAmtField.getValue());
			
			if(challanIssueDateField.getValue() != null)
				challanIssueDate=(Timestamp)challanIssueDateField.getValue();
			
			if(mushakField.getValue() != null)
				mushak_no=mushakField.getValue();
		}
		
		Boolean iscommit=true;
		iscommit=true;
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBillChecking"), true);
			//System.out.println("WBillChecking.java=====trx.getTrxName()::"+trx.getTrxName());
			//System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			if (trx.isActive()) {
				
		      	set_TrxName(trx.getTrxName());

				//MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
				
				if(C_Invoice_ID >= 0)
				{
					//MInvoice inv = new MInvoice(Env.getCtx(),C_Invoice_ID,null);
				}
				
				if(!rejectField.isChecked()){

					MBillChecking billCheck=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
					billCheck.setC_RfQ_ID(c_rfq_id);
					billCheck.setRfqcmnt(rfqCommentField.getValue());
					billCheck.setM_Requisition_ID(req_id);
					billCheck.setPRCmnt(reqCommentField.getValue());
					//if(C_Invoice_ID == 0)
					//{
					billCheck.setS_Challan(supplierVatChallanCheck);
					//}
					
					billCheck.setSCcmnt(supplierVatChallanCommentField.getValue());
					billCheck.setBill_Vat_Deduction(vatDeductionCheck);
					billCheck.setVatDedCmnt(vatDeductionCommentField.getValue());
					billCheck.setDeductedVatamnt(deductedVatAmount);
					billCheck.setBill_Tax_Deduction(taxDeductionCheck);
					billCheck.setTaxDedcmnt(taxDeductionCommentField.getValue());
					billCheck.setDeductedTaxAmount(deductedTaxAmount);
					billCheck.setAdvance_Deduction(advanceDeductionCheck);
					billCheck.setAdDedcmnt(advanceDeductionCommentField.getValue());
					billCheck.setDeductedAdvancedamount(deductedAdvanceAmount);
					billCheck.setPurchase_Deduction(otherDeductionCheck);
					billCheck.setPurDedcmnt(otherDeductionCommentField.getValue());
					billCheck.setPurchase_Amt(otherdeductedAmount);
					billCheck.setTD_Payment(invTaxDeductionCheck);
					billCheck.setsDeductedTaxAmount(sdeductedTaxAmount);
					//billCheck.setPaymentTaxDeducmnt(invTaxDeductionCommentField.getValue());
					//billCheck.setTaxdeductPayment(invTaxdeductedAmount);
					billCheck.setChecked_By_ID(AD_User_ID);
					billCheck.setChecked_date(checkedDate);
					billCheck.setSupervisor_ID(forwardTo_ID);
					billCheck.setRdy_Paymnt(true);
					billCheck.setvatProd_ID(vat_Charge_ID); //setvat_Charge_ID(vat_Charge_ID);
					billCheck.settaxProd_ID(tax_Charge_ID); //settax_Charge_ID(tax_Charge_ID);
					//billCheck.setadv_Charge_ID(adv_Charge_ID);
					billCheck.setotherProd_ID(other_Charge_ID); //setother_Charge_ID(other_Charge_ID);
					billCheck.setisPaymentCreated(false);
					billCheck.setpartialAdvAllocation(partialAllocationField.isChecked());
					billCheck.setC_Invoice_ID(C_Invoice_ID);
					billCheck.setnet_payable(netAmount);
					billCheck.settotalTaxAmt(totaldeductedTaxAmount);
					billCheck.setReSubmit(false); //==========for reject
					billCheck.setBill_Payment_Type(payment_type);
					if(paymentType_ID == 1)
						billCheck.setIsCash(true); //==========on 12-02-202
					else
						billCheck.setIsCash(false); //==========on 12-02-202else
					
					//====Added by Shusmita on 2022-06-27
					billCheck.setsDeductedVatAmount(sdeductedVatAmount);
					billCheck.settotalVatAmt(totaldeductedVatAmount);
					//====End by Shusmita on 2022-06-27
					
					if(C_Invoice_ID > 0){
						MInvoice inv=new MInvoice(Env.getCtx(),C_Invoice_ID,get_TrxName());
						billCheck.setAD_Org_ID(inv.getAD_Org_ID());
					}
					
					if(invoice_BP_ID > 0)
						billCheck.setC_BPartner_ID(invoice_BP_ID);
					
					
					if(furtherQueryCheckField.isChecked()){
						billCheck.setsupplierQueryCheck(true);
						billCheck.setsupplierQuery(furtherQueryCommentField.getValue());
						if(billCheck.getsupplierQueryCheckDate() == null)
							billCheck.setsupplierQueryCheckDate(new Timestamp(System.currentTimeMillis())); //(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date")
					}
					
					//==========Added by Shusmita on 2019-10-06 for Security Deposit============
					if(securityDepositField.getValue() != null){
						BigDecimal sdAmount=(BigDecimal)securityDepositField.getValue();
						billCheck.setSD_Amount(sdAmount);
						billCheck.setSDProd_ID(securityDeposit_Charge_ID); //setSD_Charge_ID(securityDeposit_Charge_ID);
					}
					else{
						billCheck.setSD_Amount(Env.ZERO);
						billCheck.setSDProd_ID(securityDeposit_Charge_ID);//setSD_Charge_ID(securityDeposit_Charge_ID);

					}					
					//==========Added by Shusmita on 2019-10-06 for Security Deposit============
					
					//===Added on 2023-01-31 by Shusmita
					
					billCheck.setmushak(mushak_no);
					billCheck.setchallanIssueDate(challanIssueDate);
					
					//===End on 2023-01-31 by Shusmita
					
					//==Added by Shusmita on 2024-09-23
					
					if(billCheck.isAdvancePayment())
						billCheck.setadvPay_Charge_ID(advPayCharge_ID);
					
					//===End on 2024-09-23
					
					if(billCheck.save()){
						info=info+" Bill No : "+billCheck.getBill_Number()+" is saved.";
						for(int i=0;i<m_selectionList.size();i++){
							
							Vector line=(Vector)challanList.get(i);
							
							String challan_no=(String)line.get(0);
							int mr_id=(Integer)line.get(1);
							int inv_id=(Integer)line.get(2);
							int bill_MR_ID=(Integer)line.get(3);
							Checkbox ccb=(Checkbox)line.get(4);
							Checkbox icb=(Checkbox)line.get(8);
							
							if(inv_id<=0)
								continue;
							if(getAlreadyInBill(inv_id) > 0)
								continue;
	
							Label mrLabel=(Label)line.get(5);
							Label minvLabel=(Label)line.get(6);
							Textbox paidAmt = (Textbox)line.get(7);
							//BigDecimal payAmt=new BigDecimal(paidAmt.getValue());
							
							BigDecimal payAmt=getAmount(paidAmt.getValue());
	
							X_T_Bill_MR billMR=new X_T_Bill_MR(Env.getCtx(),bill_MR_ID,get_TrxName());
							billMR.setT_Bill_Checking_ID(billCheck.getT_Bill_Checking_ID());
							billMR.setC_Invoice_ID(inv_id);
							billMR.setsupplierChallanCheck(ccb.isChecked());
							billMR.setinvoiceCheck(icb.isChecked());
							billMR.setPaymentAmt(payAmt);
							billMR.setAD_Org_ID(billCheck.getAD_Org_ID());
							/**
							 * Rifat added for Invopice TDS
							 */
							BigDecimal TDS_Amt=(BigDecimal)line.get(10);
							billMR.setTDS_Amt(TDS_Amt.negate());
							//Rifat End
							
							//====Added by Shusmita on 2022-06-27
							BigDecimal VDS_Amt=(BigDecimal)line.get(11);
							billMR.setVDS_Amt(VDS_Amt.negate());
							//====End by Shusmita on 2022-06-27
							
							if(mr_id > 0){
								billMR.setDocumentNo(challan_no);
								billMR.setM_InOut_ID(mr_id);
							}
							if(bill_MR_ID == 0){
								billMR.setDescription("Added by Bill Checker");
							}
							
							if(!billMR.save()){
								info=info+" <br><font color=red>@ERROR@ Challan No : "+challan_no+" is not saved.</font>";
								iscommit=false;
							}
	
						}
						
						//==============Save TAX Deduction Section Wise By Shusmita on 2022-11-08 =====
						if(iscommit==true) {
							for(int i=0;i<taxAmtList.size();i++) {
								Vector line1=(Vector)taxAmtList.get(i);
								int p_charge_ID = (Integer)line1.get(0);
								String p_section_Name = (String)line1.get(1);
								int p_T_BillTaxDeduction_ID = (Integer)line1.get(2);
					        	BigDecimal p_taxAmt = (BigDecimal)line1.get(3);		
					        	int section_ID = (Integer)line1.get(4);

					        	int bltx_ID=p_T_BillTaxDeduction_ID;
					        	
								X_T_BillTaxDeduction bltx= new X_T_BillTaxDeduction (Env.getCtx(),bltx_ID,get_TrxName());
								bltx.setT_Bill_Checking_ID(billCheck.getT_Bill_Checking_ID());
								//bltx.setC_Charge_ID(p_charge_ID);
								bltx.setM_Product_ID(p_charge_ID);
								bltx.settax_section(p_section_Name);
								bltx.setAmount(p_taxAmt);
								bltx.setT_TDS_ID(section_ID);
								if(p_taxAmt.compareTo(Env.ZERO) == 0)
									bltx.setIsActive(false);
								else
									bltx.setIsActive(true);
								
								if(!bltx.save()) {
									info=info+" <br><font color=red>@ERROR@ Section Wise TAX Deduction is not saved.</font>";
									iscommit=false;
								}
										
							}

						}
						//====End Tax Save
					}
					else{
						info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
						iscommit=false;
					}
					
					if(iscommit==true && isComplete==true){
						//boolean processed=billCheck.processIt(billCheck.DOCACTION_Complete);
						
						int AD_Process_ID = getAD_Process_ID(); //1000765;  // HARDCODED    Process Bill Checking
						int AD_Workflow_ID = getAD_WorkFlow_ID(); //1000003;  // HARDCODED    Process Bill Checking
	
						MWorkflow workFlow=new MWorkflow(Env.getCtx(),AD_Workflow_ID,get_TrxName());
	
	    				ProcessInfo pi = new ProcessInfo ("", AD_Process_ID,workFlow.getAD_Table_ID(),T_Bill_Checking_ID);
	    				MWFProcess mprocess=new MWFProcess(workFlow,pi,get_TrxName());	
	    				
	    				boolean processed=mprocess.startWork();
	
						if(processed == false ){
							info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be completed.</font>";
							iscommit=false;
						}
						else{
							//===Added by Shusmita on 09-01-2022
							String wfState=getLastActivityStatus(billCheck.getT_Bill_Checking_ID());
							if(!wfState.equals("OS")) {
								info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be forwarded..WFState : "+wfState+"</font>";
								iscommit=false;
							}
							else {
								MUser usr=new MUser(Env.getCtx(),forwardTo_ID,get_TrxName());
								if(usr.getC_BPartner_ID() > 0){
									MBPartner bp =new MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),get_TrxName());
									info=info+"<br> Bill Checking for Bill No : "+billCheck.getBill_Number()+" is completed and forwarded to "+bp.getName()+" for approval.</font>";
								}
								else{
									info=info+"<br> Bill Checking for Bill No : "+billCheck.getBill_Number()+" is completed and forwarded to "+usr.getName()+" for approval.</font>";
								}
							}
						}
					}
				}
				else{
					MBillChecking billCheck=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
					billCheck.setReSubmit(true);  //==========for reject
					billCheck.setRejectComment(rejectCommentField.getValue());
					billCheck.setChecked_By_ID(AD_User_ID);
					billCheck.setChecked_date(checkedDate);
					billCheck.setDocStatus(billCheck.DOCSTATUS_Invalid);
					billCheck.setBill_Number("R-"+billCheck.getBill_Number()); //======added on 2019-09-23 by shusmita
					if(billCheck.save()){
						info=info+" Bill No : "+billCheck.getBill_Number()+" is saved.";
						
						//=====Added on 2021-04-08 by shusmita to reject MPF bill
						if(billCheck.getT_MPF_Registration_ID() > 0) {
							X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),billCheck.getT_MPF_Registration_ID(),get_TrxName());
							mpf.setIsComplete(false);
							if(!mpf.save()) {
								info=info+"<br><font color=red> @ERROR@ MPF can not be saved.</font>";
								iscommit=false;
							}
						}
						//======End
					}
					else{
						info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
						iscommit=false;
					}
				}
				
				
				if (iscommit==true) {
					trx.commit();
					clear();
					/*try {
						SessionManager.getAppDesktop().closeActiveWindow();
					} 
					catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
					}*/					
					//FDialog.info(m_WindowNo, this, info);
					/*String in="<font color=blue face=verdana>Save successfully. <br> Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					isSave = true;
					boolean ask1=FDialog.ask(m_WindowNo, form, in);
					if(ask1)
					{	
						//printReport(mMovement.getDocumentNo());
					}*/
				}
				else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						//FDialog.info(m_WindowNo, this, "info", info+ e1.getMessage());
					}
					//System.out.println("Transaction has rollbacked");
					//info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					iscommit=false;
					info = info +" <br><font color=red>Error: Transaction has rollbacked. Document Not Saved. Please try again.</font>";
					//FDialog.info(m_WindowNo, this, "info", info);
				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				//System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				iscommit=false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				//FDialog.info(m_WindowNo, this, "info", info);
			}
		} catch (Exception e) {

			isSave = false;
			//System.out.println("Excep" + e.getMessage());
			//System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, this, info);
			//System.out.println("Role backed ");
			iscommit=false;
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			//FDialog.info(m_WindowNo, this, "info", info);
			
		} finally {
			if (trx != null)
				trx.close();	
			set_TrxName(null);
			if(iscommit) {
				FDialog.info(m_WindowNo, form, "info", info);
			}
			else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}		
	}
	
	private String getLastActivityStatus(int recordID)
	{
		String wfState="";
				
		String sql =  " SELECT 	a.WFState "			
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " WHERE a.record_ID="+recordID
				+ " AND tb.tablename = 'T_Bill_Checking' "
				+ " order by AD_WF_Activity_ID desc"
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl=0;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());

			rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				wfState=rs.getString(1);
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
	
		return wfState;
	}	
	
	private void clear(){//=================2019-01-23
		C_Invoice_ID=0;
		C_Order_ID=0;
		T_Bill_Checking_ID=0;
		isEntered = false;

		c_rfq_id=0;
		req_id=0;
	//	AD_User_ID=0;;
		forwardTo_ID=0;

		supplierVatChallanCheck_ID = 0;
		vatDeductionCheck_ID = 0;
		taxDeductionCheck_ID = 0;
		advanceDeductionCheck_ID = 0;
		otherDeductionCheck_ID = 0;
		invTaxDeductionCheck_ID = 0;
		vat_Charge_ID = 0;
		tax_Charge_ID = 0;
		adv_Charge_ID = 0;
		other_Charge_ID = 0;
		isComplete=false;
		
		billNoField.setValue(null);
		purchaseNoField.removeAllItems();
		purchaseNoField.setValue(null);
		invoiceNoField.removeAllItems();
		invoiceNoField.setValue(null);

		billSubmitDateField.setValue(null);
		expectedPayDateField.setValue(null);
		submittedByField.setValue(null);
		billAmountField.setValue(null);

		rfqField.setValue(null);
		rfqCommentField.setValue(null);
		reqField.setValue(null);
		reqCommentField.setValue(null);
		poField.setValue(null);
		mrField.setValue(null);
		mrField.removeAllItems();
		invField.removeAllItems();
		invField.setValue(null);
		
		supplierVatChallanField.setValue(null);
		supplierVatChallanCommentField.setValue(null);

		vatDeductionField.setValue(Env.ZERO);
		sdeductedVatAmountField.setValue(Env.ZERO);
		deductedVatAmountField.setValue(Env.ZERO);
		vatChargeField.setValue(null);
		vatDeductionCommentField.setValue(null);

		taxDeductionField.setValue(null);
		sdeductedTaxAmountField.setValue(Env.ZERO);
		deductedTaxAmountField.setValue(Env.ZERO);
		taxChargeField.setValue(null);
		taxDeductionCommentField.setValue(null);
		
		otherDeductionField.setValue(null);
		otherdeductedAmountField.setValue(Env.ZERO);
		otherChargeField.setValue(null);
		otherDeductionCommentField.setValue(null);

		partialAllocationField.setSelected(false);
		actualBillAmtField.setValue(null);
		advanceDeductionField.setValue(Env.ZERO);
		deductedAdvanceAmountField.setValue(Env.ZERO);
		advanceDeductionCommentField.setValue(null);

		actualBillAmtField.setValue(null);
		forwardToField.setValue(null);
		forwardToField.removeAllItems();
		
		furtherQueryCheckField.setChecked(false);
		furtherQueryCommentField.setValue("");
		furtherQueryCommentField.setEnabled(false);
		
		billNoField.removeAllItems();
		KeyNamePair[] billNoFieldKeyNamePair = getBillofLoginUser();
		
		for (int i = 0; i < billNoFieldKeyNamePair.length; i++)
		{
			billNoField.appendItem(billNoFieldKeyNamePair[i].getName(), billNoFieldKeyNamePair[i]);
		}
		
		vatDeductionField.removeAllItems();
		ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
		list2.add (new KeyNamePair(-1, "-Select-"));
		list2.add(new KeyNamePair(1, "Applicable")); //Yes
		list2.add(new KeyNamePair(2, "Not Applicable"));
		list2.add(new KeyNamePair(3, "Additional VAT")); //=====Added on 19-01-2019

        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
        list2.toArray(retValue2);
		KeyNamePair[] vatDeductionPair = null ;
		vatDeductionPair=retValue2;

		for (int i = 0; i < vatDeductionPair.length; i++)
		{
			vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
		}
		
		rejectField.setChecked(false);
		rejectCommentField.setValue("");
		rejectCommentField.setEnabled(false);
		
		securityDepositField.setValue(Env.ZERO);
		securityDepositChargeField.setValue(null);
		securityDeposit_Charge_ID=0;
		cashSelectionField.setValue(null); //setSelected(false);
		paymentType_ID=0;
		//=================
		
		addReceiveLines();
		
		taxAmtList.clear();
		mushakField.setValue("");
		challanIssueDateField.setValue(null);
		
		advPayCharge_ID = 0;
		advPayChargeField.setValue(null);
	}
	
	private int getAD_Process_ID(){
		int AD_Process_ID=0; 
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process Bill Checking' ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return AD_Process_ID;
	}
	
	private int getAD_WorkFlow_ID(){
		int AD_WorkFlow_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Bill_Check' " ;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return AD_WorkFlow_ID;
	}

	private int getMR(String challan){
		int mr_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " SELECT r.M_InOut_ID " +
				 " FROM M_InOut r " +
				 " WHERE r.docstatus in ('CO','CL') " +
				 " and r.C_Order_ID = '"+C_Order_ID+"'" +
				 " and r.trackingno= '"+challan+"'";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				mr_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return mr_ID;
	}
	
	private int getInv(int mrID){
		int inv_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " SELECT i.C_Invoice_ID as b " +
				 " FROM M_InOut r " +
				 " join M_InOutLine rl on (r.M_InOut_ID = rl.M_InOut_ID) " +
				 " join C_InvoiceLine il on (il.M_InOutLine_ID = rl.M_InOutLine_ID)" +
				 " join C_Invoice i on (i.C_Invoice_ID = il.M_InOutLine_ID)" +
				 " WHERE i.docstatus in ('CO','CL') " +
				 " and r.C_Order_ID = '"+C_Order_ID+"'" +
				 " and r.M_InOut_ID= '"+mrID+"'";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				inv_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return inv_ID;
	}
	
	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e
	 *            event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null) {
			//AD_Org_ID = 0;
		} 
		else {
			if (((String) name).equals("AD_Org_ID")) {

			}
			if (((String) name).equals("Number")) {
				getActualBillAmt();
			}
		}

	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi
	 *            process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi
	 *            result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		String isPeriodOpen = "";
		/*Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx,MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}*/
		return isPeriodOpen;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}


	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName
	 *            transaction
	 */
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	/*private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printChallan() {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='ResinIssueReport' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocumentNo");
			para.setP_String(mMovemenDocumentNo);
			para.setInfo(mMovemenDocumentNo);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	*/
	int m_PO_Window_ID=-1;
	int	m_SO_Window_ID = -1;

	protected int getAD_Window_ID (String tableName, boolean isSOTrx)
	{
		m_SO_Window_ID=0;
		m_PO_Window_ID=0;
		if (!isSOTrx && m_PO_Window_ID > 0)
			return m_PO_Window_ID;
		if (m_SO_Window_ID > 0)
			return m_SO_Window_ID;
		//
		String sql = "SELECT AD_Window_ID, PO_Window_ID FROM AD_Table WHERE TableName=?";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setString(1, tableName);
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				m_SO_Window_ID = rs.getInt(1);
				m_PO_Window_ID = rs.getInt(2);
			}
			//rs.close();
			//pstmt.close();
			//pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//
		if (!isSOTrx && m_PO_Window_ID > 0)
			return m_PO_Window_ID;
		return m_SO_Window_ID;
	}	//	getAD_Window_ID
	
	public ADForm getForm() {
		return form;
	}

	//==================Ayesha for CrMemo
	private int getInv_DocType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		try{
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='APC' and isActive='Y' and AD_Client_ID="+AD_Client_ID;
			
			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				C_DocType_ID=rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		return C_DocType_ID;
	}
	//crmemeo end
	private KeyNamePair[] getVatCharge() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "";
		
			/*sql = " Select C_Charge_ID,name from C_Charge where isActive='Y' and"
					//+ " C_Charge_ID =  1001782 "
				+"	name ='Withholding VAT Payable-Vendors' "
					+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
			*/
			sql = " Select M_Product_ID,name from M_Product where isActive='Y' and"
					+"	name ='Withholding VAT Payable-Vendors' "
						+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getTaxCharge() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "";
		
			/*sql = " Select C_Charge_ID,name from C_Charge where isActive='Y' and"
					//+ " C_Charge_ID in(  1001781,1000425) "
					+ "  (name = 'Withholding Tax Payable- Vendors' \n" +
				//	+ "  (name = 'Withholding Tax Payable-Vendors' \n" + 
					" or name = 'Withholding Tax Payable-Directors Remuneration')  "
					+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
			*/
		
			sql = " Select M_Product_ID,name from M_Product where isActive='Y' and"
					//+ " C_Charge_ID in(  1001781,1000425) "
					+ "  (name = 'Withholding Tax Payable- Vendors' \n" +
				//	+ "  (name = 'Withholding Tax Payable-Vendors' \n" + 
					" or name = 'Withholding Tax Payable-Directors Remuneration')  "
					+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	//end
	private static final DecimalFormat AMOUNT_FORMAT = new DecimalFormat("#,##0");
	private static final DecimalFormat AMOUNT_FORMAT_SIX = new DecimalFormat("#,##0.000000");

	private static final String AMOUNT_STYLE =  "font-size: 18px; color: blue;font-weight: bold; "; //text-align: right;
	private BigDecimal getAmount(String value) {
	    if (value == null || value.trim().isEmpty()) {
	        return BigDecimal.ZERO;
	    }

	    return new BigDecimal(value.replace(",", "").trim());
	}

}
