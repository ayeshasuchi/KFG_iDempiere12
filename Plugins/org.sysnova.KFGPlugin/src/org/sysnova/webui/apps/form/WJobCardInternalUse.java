package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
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
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.X_MP_OT_Resource;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.JobCardInternalUse;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;

public class WJobCardInternalUse extends JobCardInternalUse implements IFormController, EventListener<Event>,
		ValueChangeListener {

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	// private WEditor orgField;

	private Groupbox grpDocumentPanel = new Groupbox();
	private Groupbox grpDocumentDetPanel = new Groupbox();

	private VerticalBox orgPanel = new VerticalBox();
	private VerticalBox docDetPanel = new VerticalBox();

	Panel parameterPanel = new Panel();
	Panel parameterLeavePanel = new Panel();
	Panel parameterLeaveListPanel = new Panel();
	Panel parameterLeaveListDetPanel = new Panel();

	Label docNoLabel = new Label("Document No");
	private Textbox docNoField = new Textbox();

	private WSearchEditor dynRowDelPro = null;
	int AD_Column_ID = 1402;// 2893;
	int AD_AttColumn_ID = 8490; // product Attribute Set

	Label orgLabel = new Label("Org");
	private Label orgField = new Label();

	Label assetTitleLabel = new Label("Asset");
	Label taskTitleLabel = new Label("Task");
	Label proCodeTitleLabel = new Label("Code");
	Label proNameTitleLabel = new Label("Requested Item");
	Label qtyLabel = new Label("Req Qty");

	Label chargeTitleLabel = new Label("Charge");
	Label delQtyTitleLabel = new Label("Delivery Qty");
	Label searchTitleLabel = new Label("Delivery Item");
	Label AttTitleLabel = new Label("Model(Attribute)");
	Label lineDesLabel = new Label("Description");

	Label blankLabel = null;
	Label regNoLabel = new Label();
	Textbox txtDes = new Textbox();
	Label lblDes = new Label("Description");

	Label dynRowAsset;
	Label dynRowTask;
	Label dynRowProCode;
	Label dynRowProName;
	Label dynRowQty;
	Listbox dynRowCharge;
	Listbox chargeField;

	// Label dynRowSeach;
	Label dynRowDeliveryPro;
	Textbox dynRowDelQty;
	Textbox dynRowLineDes;

	Rows rowsDynSelection = null;
	Row row1DynSelection = null;
	Grid parameterLeaveLayoutDynSelection = new Grid();

	int count = 0;
	int AD_Client_ID = 0;
	String documentNo = "";
	String docStatus = "";
	String docAsset = "";
	String docOrg = "";
	int mpotId = 0;
	int docOrgId = 0;
	int M_Warehouse_ID = 0;
	int M_Locator_ID = 0;
	int E_Pro_ID = 0;
	String srtProduct = "";
	// int existMInventory_ID = 0;
	Button btnCheck = new Button("Get Data");
	Button btnAddExtra = new Button("Add Extra Product");
	ArrayList objItemList = new ArrayList();

	KeyNamePair[] chargeKeyNamePair = null;
	private ArrayList selectionList = new ArrayList();
	Properties ctx = Env.getCtx();
	Trx trx = null;
	WPAttributeEditor2 productAttribute = null;
	private GridTab m_mTab = null;

	MAttributeInstance mAttributeInstance = null;

	int M_AttributeSetInstance_ID = 0;
	private MProduct m_product;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WJobCardInternalUse.class);
	
	//===========================Added by ayesha
	Label locLabel = new Label("Locator");
	Listbox locField ;
	KeyNamePair[] locKeyNamePair = null;

	//end
	
	//===========================Added by ayesha for external
	Label AssetNoExtLabel = null;
	Label AssetNoExtfield = null;
	Label AssetNameExtLabel = null;
	Label AssetNameExtfield = null;
	
	Label  ExtLabel = null;
	Label  Extfield = null;
	String extServer="";
	private Button connectToExtServerBtn = new Button("");	
	private int MP_OT_Request_ID=0;
	//end

	public WJobCardInternalUse() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createDocumentPanel();

			// Leave Details Entry placement
			Caption captionDoc = new Caption("Documents Info");
			grpDocumentPanel.appendChild(captionDoc);
			grpDocumentPanel.setVisible(true);
			form.appendChild(grpDocumentPanel);

			Caption documentDet = new Caption("Leave Lists");
			grpDocumentDetPanel.appendChild(documentDet);
			grpDocumentDetPanel.setStyle("height:68%;overflow:auto;");
			grpDocumentDetPanel.setVisible(true);
			form.appendChild(grpDocumentDetPanel);

			confirmPanel
					.setStyle("height:5%;width:75%;top:93%;left:0%;position:absolute;");
			form.appendChild(confirmPanel);
			form.setBorder("normal");
			confirmPanel.addActionListener(this);

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

//	@Override
//	protected void initForm() {
//		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
//		try {
//			confirmPanel = new ConfirmPanel(true);
//			dynParameter();
//			form.createDocumentPanel();
//
//			// Leave Details Entry placement
//			Caption captionDoc = new Caption("Documents Info");
//			grpDocumentPanel.appendChild(captionDoc);
//			grpDocumentPanel.setVisible(true);
//			form.appendChild(grpDocumentPanel);
//
//			Caption documentDet = new Caption("Leave Lists");
//			grpDocumentDetPanel.appendChild(documentDet);
//			grpDocumentDetPanel.setVisible(true);
//			form.appendChild(grpDocumentDetPanel);
//
//			confirmPanel
//					.setStyle("height:5%;width:75%;top:93%;left:0%;position:absolute;");
//			form.appendChild(confirmPanel);
//			form.setBorder("normal");
//			confirmPanel.addActionListener(this);
//
//		} catch (Exception e) {
//			log.log(Level.SEVERE, "", e);
//		}
//	}

	private void dynParameter() throws Exception {
		// Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

	}

	private void createDocumentPanel() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLeaveLayout = new Grid();

		grpDocumentPanel.appendChild(parameterLeavePanel);
		parameterLeavePanel.setVisible(true);
		parameterLeaveLayout.setHeight("100%");

		parameterLeavePanel.appendChild(parameterLeaveLayout);
		parameterLeaveLayout.setVisible(true);
		rows = parameterLeaveLayout.newRows();
		row1 = rows.newRow();

		docNoLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(docNoLabel.rightAlign(),1);
		row1.appendCellChild(docNoField,2);
		//docNoField.setStyle("width:100px;");

		btnCheck.setTooltiptext("Check Document Number.");
		btnCheck.setStyle("width:100px;font-size:12px;font-weight:bold;");
		// row1.appendChild(btnCheck);
		btnCheck.addEventListener(Events.ON_CLICK, this);

		btnAddExtra.setStyle("font-size:12px;font-weight:bold;");
		btnAddExtra.addEventListener(Events.ON_CLICK, this);
		btnAddExtra.setDisabled(true);

		row1.appendCellChild(orgLabel.rightAlign(),1);
		row1.appendCellChild(orgField,2);
		orgField.setStyle("width:60%");

		row1 = rows.newRow();
		blankLabel = new Label(" ");
		row1.appendCellChild(btnAddExtra,1);
		blankLabel = new Label(" ");
		row1.appendCellChild(btnCheck,2);

		blankLabel = new Label("Reg No");
		row1.appendCellChild(blankLabel.rightAlign(),1);

		regNoLabel = new Label(docAsset);
		row1.appendCellChild(regNoLabel,2);

		row1 = rows.newRow();
		row1.appendCellChild(lblDes.rightAlign(),1);
		row1.appendCellChild(txtDes,2);
		txtDes.setWidth("90%");
		blankLabel = new Label(" ");
		//row1.appendCellChild(blankLabel,1);
		blankLabel = new Label(" ");
		//row1.appendCellChild(blankLabel,2);
		
		ExtLabel =  new Label("Owner");
		row1.appendCellChild(ExtLabel.rightAlign(),1);
		Extfield= new Label(" ");
		row1.appendCellChild(Extfield,2);
		
		
		//////////////////by ayesha
		row1 = rows.newRow();
		
		AssetNoExtLabel =  new Label("Asset No (Ext.) ");
		row1.appendCellChild(AssetNoExtLabel.rightAlign(),1);
		AssetNoExtfield= new Label(" ");
		row1.appendCellChild(AssetNoExtfield,2);
		
		AssetNameExtLabel =  new Label("Asset Name (Ext.) ");
		row1.appendCellChild(AssetNameExtLabel.rightAlign(),1);
		AssetNameExtfield= new Label(" ");
		row1.appendCellChild(AssetNameExtfield,2);
		
		row1 = rows.newRow();
		row1.appendCellChild(connectToExtServerBtn,3);
		connectToExtServerBtn.setStyle(" font-weight: bold ;color: green");
		connectToExtServerBtn.addActionListener(this);
				
		AssetNoExtLabel.setVisible(false);
		AssetNoExtfield.setVisible(false);
		AssetNameExtLabel.setVisible(false);
		AssetNameExtfield.setVisible(false);
		ExtLabel.setVisible(false);
		Extfield.setVisible(false);
		connectToExtServerBtn.setVisible(false);
		
		//end 
		 
		// blankLabel = new Label(" ");
		// row1DynSelection.appendChild(blankLabel);

		// grpLeaveSelectionPanel.setStyle(" overflow:auto;margin-top:10px;top:10%;");
		grpDocumentPanel.appendChild(orgPanel);
	}

	private void AddDisplayHder() {
		grpDocumentDetPanel.appendChild(parameterLeaveListDetPanel);
		parameterLeaveListDetPanel.setVisible(true);
		parameterLeaveLayoutDynSelection.setHeight("100%");
		parameterLeaveListDetPanel
				.appendChild(parameterLeaveLayoutDynSelection);
		parameterLeaveLayoutDynSelection.setVisible(true);
		rowsDynSelection = parameterLeaveLayoutDynSelection.newRows();
		row1DynSelection = rowsDynSelection.newRow();

		// assetTitleLabel.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		// row1DynSelection.appendChild(assetTitleLabel);

		// taskTitleLabel.setStyle("font-weight: bold;color:#666699");
		// row1DynSelection.appendChild(taskTitleLabel);

		// proCodeTitleLabel.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		// row1DynSelection.appendChild(proCodeTitleLabel);

		proNameTitleLabel
				.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		row1DynSelection.appendCellChild(proNameTitleLabel,2);

		qtyLabel.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		row1DynSelection.appendCellChild(qtyLabel,1);

		searchTitleLabel
				.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		row1DynSelection.appendCellChild(searchTitleLabel,2);

		delQtyTitleLabel
				.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		row1DynSelection.appendCellChild(delQtyTitleLabel,1);

		chargeTitleLabel
				.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		row1DynSelection.appendCellChild(chargeTitleLabel,2);

		//==========================
		locLabel.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		row1DynSelection.appendCellChild(locLabel,2);
		//==========================

		AttTitleLabel
				.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		row1DynSelection.appendCellChild(AttTitleLabel,2);
		
		lineDesLabel.setStyle("font-weight: bold;color:#666699;font-size:12px;");
		row1DynSelection.appendCellChild(lineDesLabel,2);

		row1DynSelection = rowsDynSelection.newRow();

		// grpDocumentDetPanel.setStyle("height:30%; width:98%;overflow:auto;margin-top:10px;top:10%;");
		//grpDocumentDetPanel.setStyle("height:68%;overflow:auto;position:relative");
		parameterLeaveListDetPanel.setStyle("max-height:98%;overflow:auto");
		//grpDocumentDetPanel.appendChild(docDetPanel);
		
		//parameterLeaveListDetPanel.setStyle("height:300px;max-height:300px;overflow:auto;");
	}

	private void RearrangeList() {
		try {
			for (int i = 0; objItemList.size() > i; i++) {
				Vector item = (Vector) objItemList.get(i);
				Vector line1 = new Vector();
				// dynRowAsset = new Label();
				// dynRowAsset.setValue(item.get(0).toString());

				// dynRowTask = new Label();
				// dynRowTask.setValue(item.get(1).toString());

				// dynRowProCode = new Label();
				// dynRowProCode.setValue(item.get(2).toString());

				dynRowProName = new Label();
				String proName = item.get(3).toString().concat(" - ")
						.concat(item.get(4).toString());
				dynRowProName.setValue(proName);

				dynRowQty = new Label();
				dynRowQty.setValue(item.get(7).toString());

				// C_BPartner.C_BPartner_ID

				String delName = item.get(3).toString().concat(" - ")
						.concat(item.get(4).toString());
				MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo,
						0, AD_Column_ID, DisplayType.Search);
				dynRowDelPro = new WSearchEditor("M_Product_ID", true, false,
						true, lookupBP);
				dynRowDelPro.addValueChangeListener(this);
				dynRowDelPro.setValue(item.get(6).toString());
				line1.add(dynRowDelPro);

				dynRowDelQty = new Textbox();
				dynRowDelQty.setValue(item.get(7).toString());
				line1.add(dynRowDelQty);
				dynRowDelQty.setStyle("width:60px");

				dynRowDelQty.addEventListener(Events.ON_CLICK, this);
				dynRowDelQty.addEventListener(Events.ON_OK, this);
				dynRowDelQty.addEventListener(Events.ON_CHANGE, this);

				// charge
				String chargeName = "NoCharge";
				chargeField = new Listbox();

				chargeField.setRows(1);
				chargeField.setMold("select");
				chargeField.setName("selectionCharge");
				chargeField.setWidth("170px");
				if (chargeKeyNamePair == null) {
					chargeKeyNamePair = getCharges();
				}
				int selectedIndex = 0;
				for (int j = 0; j < chargeKeyNamePair.length; j++) {
					chargeField.appendItem(chargeKeyNamePair[j].getName(),
							chargeKeyNamePair[j]);
					// String a=""+chargeKeyNamePair[j].getID();
					// chargeName=chargeKeyNamePair[j].getName();
					if (chargeKeyNamePair[j].getKey() == Integer.parseInt(item
							.get(8).toString())) {
						selectedIndex = j;
					}

				}
				line1.add(chargeField);
				if (selectedIndex > 0) {
					chargeField.setSelectedIndex(selectedIndex);
				}
				chargeField.addActionListener(this);
						
				//============Added by ayesha for locator===============
				chargeField.setWidth("150px");
				locField = new Listbox();

				locField.setRows(1);
				locField.setMold("select");
				locField.setName("selectionloc");
				locField.setWidth("170px");
				if (locKeyNamePair == null) {
					locKeyNamePair = getloc();
				}
				int selectedIndex2 = 0;
				for (int j = 0; j < locKeyNamePair.length; j++) {
					locField.appendItem(locKeyNamePair[j].getName(),
							locKeyNamePair[j]);
					

				}
				locField.setWidth("150px");				
				//==============

				int m_product_id = Integer.parseInt(item.get(6).toString());
				// Get product for the attribute set
				MProduct bproduct = new MProduct(Env.getCtx(), m_product_id,
						null);
				MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();
				WPAttributeEditor1 productAttribute = null;

				m_product = MProduct.get(Env.getCtx(), m_product_id);

				if (m_product != null) {

					MAttributeSet mAttributeSet = m_product.getAttributeSet();
					if (mAttributeSet != null) {
						mAttributeInstance = new MAttributeInstance(ctx, 0,
								null);
						mAttributeInstance
								.setM_AttributeSetInstance_ID(m_product
										.getM_AttributeSetInstance_ID());
					}
				}

				int M_AttributeSet_ID = 0;
				if (mAttributeSet1 != null
						&& mAttributeSet1.isMandatoryAlways()
						&& mAttributeSet1.isInstanceAttribute()) {
					M_AttributeSet_ID = mAttributeSet1.getM_AttributeSet_ID();
					if (M_AttributeSet_ID != 0) {
						if (mAttributeInstance != null) {
							M_AttributeSetInstance_ID = mAttributeInstance
									.getM_AttributeSetInstance_ID();
							// System.out.println("M_AttributeSet_ID:::"+M_AttributeSet_ID+"M_Product_ID:::"+M_Product_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);

							boolean mandatory = mAttributeSet1.isMandatory();
							mAttributeSet1.getMAttributes(true);
							boolean isReadOnly = false;
							boolean isUpdateable = true;
							MPAttributeLookup lookup = null;
							lookup = new MPAttributeLookup(ctx, m_WindowNo);

							m_WindowNo = 2;
							int tabNo = 0;
							int ad_Window_ID = 8418;
							int ad_Tab_ID = 0;
							GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo,
									tabNo, ad_Window_ID, ad_Tab_ID, true);
							GridField gf = new GridField(vo);
							productAttribute = new WPAttributeEditor1(m_mTab,
									gf, m_product_id, m_product_id,
									M_AttributeSetInstance_ID);
							// my codee 7 aug
							// System.out.println("ffdssd"+productAttribute.getValue());
							int x = 0; // 28 aug opennnn
							productAttribute.setValue(x);
							// System.out.println("ffdssd2222");

							item.set(0, "model");
							objItemList.set(i, item);
						}
					}
				} else {
					int x = 0;
					GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo, 0, 0, 0,
							false);
					GridField gf = new GridField(vo);
					;
					productAttribute = new WPAttributeEditor1(m_mTab, gf, 0, 0,
							0);

					productAttribute.setValue(x);
				}
				productAttribute.addValueChangeListener(this);
				line1.add(productAttribute);
				
				dynRowLineDes = new Textbox();
				line1.add(dynRowLineDes);
				//dynRowLineDes.setWidth("100px");
//				dynRowDelQty.setStyle("width:80px");
				
				//==========
				locField.addActionListener(this);
				line1.add(locField);
				item.add(0);
				objItemList.set(i, item);
				
				//item.add(e)
				//====

				dynRowLineDes.addEventListener(Events.ON_CLICK, this);
				dynRowLineDes.addEventListener(Events.ON_OK, this);
				dynRowLineDes.addEventListener(Events.ON_CHANGE, this);
				

				selectionList.add(line1);
				row1DynSelection.appendCellChild(dynRowProName,2);
				row1DynSelection.appendCellChild(dynRowQty,1);
				row1DynSelection.appendCellChild(dynRowDelPro.getComponent(),2);
				// row1DynSelection.appendChild(dynRowDeliveryPro);
				row1DynSelection.appendCellChild(dynRowDelQty,1);
				row1DynSelection.appendCellChild(chargeField,2);
				//===========
				row1DynSelection.appendCellChild(locField,2);
				//===============

				//row1DynSelection.appendCellChild(dynRowLineDes,2);
				
				row1DynSelection.appendCellChild(productAttribute.getComponent(),2);
				row1DynSelection.appendCellChild(dynRowLineDes,2);

				row1DynSelection = rowsDynSelection.newRow();
			}

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

	}

	private KeyNamePair[] getloc() {
		String sql = "";
		try {
			
			sql = "SELECT M_Locator_ID,Value  FROM  M_Locator where AD_Org_ID = "+docOrgId
						+ " ORDER BY Value";
			
			return DB.getKeyNamePairs(sql, true);

		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return locKeyNamePair;
		}
	}

	private int SelectedChargeId(Listbox chargeField) {
		try {
			ListItem listitem = chargeField.getSelectedItem();
			KeyNamePair chargeFieldKeyNamePair = null;
			Object chargeFieldvalue = null;
			int C_Charge_ID = 0;
			if (listitem != null) {
				chargeFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				chargeFieldvalue = chargeFieldKeyNamePair.getKey();

				C_Charge_ID = Integer.valueOf(chargeFieldvalue + "").intValue();
			}
			return C_Charge_ID;

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
			return 0;
		}
	}

	private void AddExtraPro() {
		try {

			Vector line1 = new Vector();
			dynRowProName = new Label();
			dynRowProName.setValue(" ");

			dynRowQty = new Label();
			dynRowQty.setValue(" ");

			// C_BPartner.C_BPartner_ID
			MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0,
					AD_Column_ID, DisplayType.Search);
			dynRowDelPro = new WSearchEditor("M_Product_ID", true, false, true,
					lookupBP);
			dynRowDelPro.addValueChangeListener(this);
			line1.add(dynRowDelPro);

			dynRowDelQty = new Textbox();
			dynRowDelQty.setStyle("width:80px");
			line1.add(dynRowDelQty);
			dynRowDelQty.addEventListener(Events.ON_CLICK, this);
			dynRowDelQty.addEventListener(Events.ON_OK, this);
			dynRowDelQty.addEventListener(Events.ON_CHANGE, this);

			// charge
			String chargeName = "NoCharge";
			chargeField = new Listbox();

			chargeField.setRows(1);
			chargeField.setMold("select");
			chargeField.setName("selectionCharge");
			chargeField.setWidth("170px");
			if (chargeKeyNamePair == null) {
				chargeKeyNamePair = getCharges();
			}
			for (int j = 0; j < chargeKeyNamePair.length; j++) {
				chargeField.appendItem(chargeKeyNamePair[j].getName(),
						chargeKeyNamePair[j]);
				String a = "" + chargeKeyNamePair[j].getID();
				chargeName = chargeKeyNamePair[j].getName();

			}
			// dynRowCharge.appendChild(chargeField);
			line1.add(chargeField);

			chargeField.addActionListener(this);
			// m_ChargeList.add(chargeField);
			// charge

			
			//============Added by ayesha for locator===============
			
			locField = new Listbox();

			locField.setRows(1);
			locField.setMold("select");
			locField.setName("selectionloc");
			locField.setWidth("170px");
			if (locKeyNamePair == null) {
				locKeyNamePair = getloc();
			}
			int selectedIndex2 = 0;
			for (int j = 0; j < locKeyNamePair.length; j++) {
				locField.appendItem(locKeyNamePair[j].getName(),
						locKeyNamePair[j]);
				

			}						
			//==============
						
			int m_product_id = 0; // Integer.parseInt(item.get(2).toString());
			// Get product for the attribute set
			MProduct bproduct = new MProduct(Env.getCtx(), m_product_id, null);
			// System.out.println("bproductName"+bproduct.getName());
			MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();
			WPAttributeEditor1 productAttribute = null;

			m_product = MProduct.get(Env.getCtx(), m_product_id);

			// if (product == null)
			// return;
			if (m_product != null) {

				MAttributeSet mAttributeSet = m_product.getAttributeSet();
				if (mAttributeSet != null) {
					mAttributeInstance = new MAttributeInstance(ctx, 0, null);
					mAttributeInstance.setM_AttributeSetInstance_ID(m_product
							.getM_AttributeSetInstance_ID());
				}
			}

			int M_AttributeSet_ID = 0;
			if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways()
					&& mAttributeSet1.isInstanceAttribute()) {
				M_AttributeSet_ID = mAttributeSet1.getM_AttributeSet_ID();
				if (M_AttributeSet_ID != 0) {
					if (mAttributeInstance != null) {
						M_AttributeSetInstance_ID = mAttributeInstance
								.getM_AttributeSetInstance_ID();

						boolean mandatory = mAttributeSet1.isMandatory();
						mAttributeSet1.getMAttributes(true);
						boolean isReadOnly = false;
						boolean isUpdateable = true;
						MPAttributeLookup lookup = null;
						lookup = new MPAttributeLookup(ctx, m_WindowNo);

						m_WindowNo = 2;
						int tabNo = 0;
						int ad_Window_ID = 8418;
						int ad_Tab_ID = 0;
						GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo,
								tabNo, ad_Window_ID, ad_Tab_ID, true);
						GridField gf = new GridField(vo);
						productAttribute = new WPAttributeEditor1(m_mTab, gf,
								m_product_id, m_product_id,
								M_AttributeSetInstance_ID);

						int x = 0;
						productAttribute.setValue(x);
					}
				}
			} else {
				int x = 0;
				GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo, 0, 0, 0,
						false);
				GridField gf = new GridField(vo);
				productAttribute = new WPAttributeEditor1(m_mTab, gf, 0, 0, 0);

				productAttribute.setValue(x);
			}
			productAttribute.addValueChangeListener(this);

			line1.add(productAttribute);
			
			dynRowLineDes = new Textbox();
//			dynRowLineDes.setStyle("width:80px");
			line1.add(dynRowLineDes);
			
			//==========
			locField.addActionListener(this);
			line1.add(locField);
			//====
			
			dynRowLineDes.addEventListener(Events.ON_CLICK, this);
			dynRowLineDes.addEventListener(Events.ON_OK, this);
			dynRowLineDes.addEventListener(Events.ON_CHANGE, this);
			

			row1DynSelection.appendCellChild(dynRowProName,2);
			row1DynSelection.appendCellChild(dynRowQty,1);
			row1DynSelection.appendCellChild(dynRowDelPro.getComponent(),2);
			row1DynSelection.appendCellChild(dynRowDelQty,1);
			row1DynSelection.appendCellChild(chargeField,2);
			//===================
			row1DynSelection.appendCellChild(locField,2);
			
			row1DynSelection.appendCellChild(productAttribute.getComponent(),2);
			row1DynSelection.appendCellChild(dynRowLineDes,2);

			Vector line = new Vector();
			line.add("0");
			line.add("0");
			line.add("0");
			line.add("new Product");
			line.add("");
			line.add("0");
			line.add("0");
			line.add("0");
			line.add("0");
			line.add("0");
			line.add("0");
			line.add("");
			//=================Added by ayesha==========
			line.add(0);//m_locator_ID
			
			//=======end================
			objItemList.add(line);
			selectionList.add(line1);

			row1DynSelection = rowsDynSelection.newRow();

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	@Override
	public void valueChange(ValueChangeEvent evt) {

		String name = evt.getPropertyName();
		// Object value1 = evt.getOldValue();
		Object source = evt.getSource();
		Object value = evt.getNewValue();
		Object value2 = dynRowDelPro.getValue();
		if (name.equals("M_Product_ID")) {
			try {
				if (selectionList.size() > 0) {
					
					//for (int i = 0; i < selectionList.size(); i++) {
						//Vector line1 = (Vector) selectionList.get(i);
						//System.out.println("testttt:::"+line1.get(0));
				//	}
					for (int i = 0; i < selectionList.size(); i++) {
						Vector line1 = (Vector) selectionList.get(i);
						//System.out.println("test===::" + line1.get(0) );
						//System.out.println("test source ===::" + source );
						//System.out.println("test compare ===::" + source.equals(line1.get(0)) );
						if (source == line1.get(0)) {
							// Vector line =
							// (Vector)selectionList.get(i).getValue();
							// FDialog.warn(m_WindowNo, form,
							// "Warning","value:"+i);
							Vector line = (Vector) objItemList.get(i);
							if (value != null) {
								// line.set(3,"");
								line.set(0, "");
								line.set(5, 0);
								line.set(6, value.toString());
								objItemList.set(i, line);

								if (parameterLeaveListDetPanel != null) {
									parameterLeaveListDetPanel.getChildren()
											.clear();
								}
								if (parameterLeaveLayoutDynSelection != null) {
									parameterLeaveLayoutDynSelection
											.getChildren().clear();
								}
									if (row1DynSelection != null) {
									row1DynSelection.getChildren().clear();
								}
								if (rowsDynSelection != null) {
									rowsDynSelection.getChildren().clear();
								}
								
								//selectionList.clear();
								//selectionList.clear();
								MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo,
										0, 1402, DisplayType.Search);
								 WSearchEditor dynRowDelPro= new WSearchEditor("M_Product_ID", true, false,
										true, lookupBP);
								dynRowDelPro.addValueChangeListener(this);
								dynRowDelPro.setValue(line.get(6).toString());
								line1.set(0,dynRowDelPro);
								//line1.set(0, source);
								selectionList.set(i, line1);
								//=++Addd by ayesha
								Listbox charge = (Listbox) line1.get(2);
								charge.setSelectedIndex(0);
								
								Listbox loc = (Listbox) line1.get(5);
								loc.setSelectedIndex(0);
								
								line.set(9, "");								
								line.set(8, 0);							
								line.set(12, 0);
								
									
								WPAttributeEditor1 attr = (WPAttributeEditor1) line1.get(3);
								int m_product_id = Integer.parseInt(line.get(6).toString());
								// Get product for the attribute set
								MProduct bproduct = new MProduct(Env.getCtx(), m_product_id,
										null);
								MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();
								WPAttributeEditor1 productAttribute = null;

								m_product = MProduct.get(Env.getCtx(), m_product_id);

								if (m_product != null) {

									MAttributeSet mAttributeSet = m_product.getAttributeSet();
									if (mAttributeSet != null) {
										mAttributeInstance = new MAttributeInstance(ctx, 0,
												null);
										mAttributeInstance
												.setM_AttributeSetInstance_ID(m_product
														.getM_AttributeSetInstance_ID());
									}
								}

								int M_AttributeSet_ID = 0;
								if (mAttributeSet1 != null
										&& mAttributeSet1.isMandatoryAlways()
										&& mAttributeSet1.isInstanceAttribute()) {
									M_AttributeSet_ID = mAttributeSet1.getM_AttributeSet_ID();
									if (M_AttributeSet_ID != 0) {
										if (mAttributeInstance != null) {
											M_AttributeSetInstance_ID = mAttributeInstance
													.getM_AttributeSetInstance_ID();
											// System.out.println("M_AttributeSet_ID:::"+M_AttributeSet_ID+"M_Product_ID:::"+M_Product_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);

											boolean mandatory = mAttributeSet1.isMandatory();
											mAttributeSet1.getMAttributes(true);
											boolean isReadOnly = false;
											boolean isUpdateable = true;
											MPAttributeLookup lookup = null;
											lookup = new MPAttributeLookup(ctx, m_WindowNo);

											m_WindowNo = 2;
											int tabNo = 0;
											int ad_Window_ID = 8418;
											int ad_Tab_ID = 0;
											GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo,
													tabNo, ad_Window_ID, ad_Tab_ID, true);
											GridField gf = new GridField(vo);
											productAttribute = new WPAttributeEditor1(m_mTab,
													gf, m_product_id, m_product_id,
													M_AttributeSetInstance_ID);
											// my codee 7 aug
											// System.out.println("ffdssd"+productAttribute.getValue());
											int x = 0; // 28 aug opennnn
											productAttribute.setValue(x);
											// System.out.println("ffdssd2222");

											line.set(0, "model");
											objItemList.set(i, line);
										}
									}
								} else {
									int x = 0;
									GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo, 0, 0, 0,
											false);
									GridField gf = new GridField(vo);
									;
									productAttribute = new WPAttributeEditor1(m_mTab, gf, 0, 0,
											0);

									productAttribute.setValue(x);
								}
								productAttribute.addValueChangeListener(this);
								line1.set(3, productAttribute);
								selectionList.set(i, line1);
								
								//line.set(9, "");								
							//	line.set(8, 0);							
							//	line.set(12, 0);
								objItemList.set(i, line);
								//end
								
								AddDisplayHder();
								RearrangeList1();
							} else {
								line.set(5, 0);
								line.set(6, 0);
								objItemList.set(i, line);
							}

							// set attribute
							/*
							 * int m_product_id = uProId; //Get product for the
							 * attribute set MProduct bproduct=new
							 * MProduct(Env.getCtx(),m_product_id,null);
							 * MAttributeSet
							 * mAttributeSet1=bproduct.getAttributeSet();
							 * WPAttributeEditor1 productAttribute1 =
							 * (WPAttributeEditor1)line1.get(3);
							 * //WPAttributeEditor1 productAttribute=null;
							 * 
							 * MProduct m_product = MProduct.get(Env.getCtx(),
							 * m_product_id);
							 * 
							 * if (m_product == null) return;
							 * 
							 * MAttributeSet
							 * mAttributeSet=m_product.getAttributeSet();
							 * if(mAttributeSet !=null) { MAttributeInstance
							 * mAttributeInstance=new
							 * MAttributeInstance(ctx,0,null);
							 * mAttributeInstance
							 * .setM_AttributeSetInstance_ID(m_product
							 * .getM_AttributeSetInstance_ID());; }
							 * 
							 * 
							 * int M_AttributeSet_ID=0; if(mAttributeSet1 !=null
							 * && mAttributeSet1.isMandatoryAlways() &&
							 * mAttributeSet1.isInstanceAttribute()) {
							 * M_AttributeSet_ID
							 * =mAttributeSet1.getM_AttributeSet_ID();
							 * if(M_AttributeSet_ID !=0) { if(mAttributeInstance
							 * !=null) {
							 * M_AttributeSetInstance_ID=mAttributeInstance
							 * .getM_AttributeSetInstance_ID();
							 * 
							 * boolean mandatory=mAttributeSet1.isMandatory();
							 * mAttributeSet1.getMAttributes(true); boolean
							 * isReadOnly=false; boolean isUpdateable=true;
							 * MPAttributeLookup lookup=null; lookup=new
							 * MPAttributeLookup(ctx,m_WindowNo);
							 * 
							 * m_WindowNo=2; int tabNo=0; int ad_Window_ID=8418;
							 * int ad_Tab_ID=0; GridFieldVO vo = new GridFieldVO
							 * (ctx, m_WindowNo, tabNo,ad_Window_ID,ad_Tab_ID,
							 * true); GridField gf=new GridField(vo);
							 * productAttribute1 = new
							 * WPAttributeEditor1(m_mTab,
							 * gf,m_product_id,m_product_id
							 * ,M_AttributeSetInstance_ID);
							 * 
							 * int x=0; productAttribute1.setValue(x); } } }
							 * else { int x=0; GridFieldVO vo = new GridFieldVO
							 * (ctx, m_WindowNo, 0, 0, 0, false); GridField
							 * gf=new GridField(vo);; productAttribute1 = new
							 * WPAttributeEditor1(m_mTab,gf,0,0,0);
							 * 
							 * productAttribute1.setValue(x); }
							 * productAttribute1.addValueChangeListener(this);
							 */

						}
					}

				}

			} catch (Exception e) {
				log.log(Level.SEVERE, "", e);
			}
		} else if (source instanceof WPAttributeEditor1) {
			try {
				if (value != null) {
					for (int i = 0; i < selectionList.size(); i++) {
						Vector line1 = (Vector) selectionList.get(i);
						if (source == line1.get(3)) {
							Vector line = (Vector) objItemList.get(i);
							line.set(9, value.toString());
							objItemList.set(i, line);
						}
					}
				} else {
					FDialog.warn(m_WindowNo, form, "Warning",
							"This product have no attribute");
					return;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, "", e);
			}
		}
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == btnCheck) {
			try {

				String txtDocNo = docNoField.getValue().toString();
				CheckDocumentNo(txtDocNo);

				if (docAsset != null && !docAsset.isEmpty()) { //if (!docAsset.isEmpty()) { //docAsset != null  added by ayesha for external
					regNoLabel.setValue(docAsset);
				}
				if (!docOrg.isEmpty()) {
					orgField.setValue(docOrg);
				}

				if (documentNo.contains(txtDocNo) && !txtDocNo.isEmpty()) {
					ClearList();
					AddDisplayHder();
					objItemList = getItemByDocumentNo(txtDocNo);
					if (objItemList.size() > 0 && objItemList != null) {
						RearrangeList();
					}
					btnAddExtra.setEnabled(true);
				} else {
					if (txtDocNo.isEmpty()) {
						FDialog.warn(m_WindowNo, form, "Warning",
								"Fill document number first !!! ");
					} else {
						FDialog.warn(m_WindowNo, form, "Warning",
								"Please fill correct document number !!! ");
					}
					ClearList();
				}
			} catch (Exception e2) {
				log.log(Level.SEVERE, "", e);

			}
		} else if (source instanceof Listbox) {
			try {
				if (selectionList.size() > 0) {
					for (int i = 0; i < selectionList.size(); i++) {
						Vector line1 = (Vector) selectionList.get(i);
						Vector line = (Vector) objItemList.get(i);
						if (source == line1.get(2)) {
							Listbox charge = (Listbox) line1.get(2);
							int chargeId = SelectedChargeId(charge);
							line.set(8, chargeId);
							objItemList.set(i, line);
						}
						// else{
						// line.set(8,0);
						// objItemList.set(i, line);
						// }
						//=========================Added by ayesha
						//System.out.println("test1=== "+source );
						//System.out.println("test1=== "+line1.get(5) );
						if (source == line1.get(5)) {
							Listbox loc = (Listbox) line1.get(5);
							int locID = SelectedlocatorId(loc);
							line.set(12, locID);
							objItemList.set(i, line);
						}
						//end
					}
				}
			} catch (Exception e2) {
				log.log(Level.SEVERE, "", e);
			}

		} else if (source instanceof Textbox) {
			try {

				if (selectionList.size() > 0) {
					for (int i = 0; i < selectionList.size(); i++) {
						Vector line1 = (Vector) selectionList.get(i);
						Vector line = (Vector) objItemList.get(i);
						if (source == line1.get(1)) {
							if (!((Textbox) line1.get(1)).getValue().isEmpty()) {
								BigDecimal uProQty = new BigDecimal(
										((Textbox) line1.get(1)).getValue());
								line.set(7, uProQty);
								objItemList.set(i, line);
							}
							//=========by ayesha
							else {
								line.set(7, Env.ZERO);
								objItemList.set(i, line);
							}
							//end
						}
						if (source == line1.get(4)) {
							if (!((Textbox) line1.get(4)).getValue().isEmpty()) {
								String linedes = ((Textbox) line1.get(4)).getValue();
								line.set(11, linedes);
								objItemList.set(i, line);;
							}
						}
						// else{
						// line.set(7,0);
						// objItemList.set(i, line);
						// }
					}
				}
			} catch (Exception e2) {
				log.log(Level.SEVERE, "", e);
			}
		} else if (source == btnAddExtra) {
			AddExtraPro();
		}
		
		////////by ayesha
		else if (source == connectToExtServerBtn) {
			connecttoExtServer();
		}
		//end
		
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			move_isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

	}

	private void move_isCheck() {
		try {

			if (objItemList == null || objItemList.size() < 1) {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Need to fill document information first.");
				return;
			} else {
				
				for (int i = 0; i < objItemList.size(); i++) {
					Vector line = (Vector) objItemList.get(i);
					if (Integer.parseInt(line.get(6).toString()) > 1) {
						if (Integer.parseInt(line.get(8).toString()) < 1) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Please select charge");
							return;
						}
					//	if (Integer.parseInt(line.get(7).toString()) < 1) {
						BigDecimal eneterdQty =  new BigDecimal(line.get(7).toString());
					//	if ( eneterdQty == null || eneterdQty.compareTo(Env.ONE) < 0 ) { // by ayesha for decimal point
						if ( eneterdQty == null || eneterdQty.compareTo(Env.ZERO) <= 0 ) { // by ayesha for decimal point .5 @08jan2023
							FDialog.warn(m_WindowNo, form, "Warning",
									"Please fill quantity");
							return;
						}
						if (line.get(0).toString() == "model") {
							if (Integer.parseInt(line.get(9).toString()) < 1) {
								FDialog.warn(m_WindowNo, form, "Warning",
										"Please select model number");
								return;
							}
						}
						//====Added by ayesha
						if (Integer.parseInt(line.get(12).toString()) < 1) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Please select locator");
							return;
						}
						//end
					}
				}
				
				
				boolean availQty = CheckItemQty();
				if (availQty) {

					for (int i = 0; i < objItemList.size(); i++) {
						Vector item = (Vector) objItemList.get(i);

						if (E_Pro_ID == Integer
								.parseInt(item.get(6).toString())) {
							CheckPro(Integer.parseInt(item.get(6).toString()));
							String proName = srtProduct.concat(" - ").concat(
									item.get(7).toString());
							// String proName =
							// item.get(3).toString().concat(" - ").concat(item.get(6).toString().concat(" - ").concat(item.get(7).toString()));
							FDialog.warn(m_WindowNo, form, "Warning",
									"Product Quantity is not available of ["
											+ proName + "].");
							return;
						}
					}
				}
			}

		/*	for (int i = 0; i < objItemList.size(); i++) {
				Vector line = (Vector) objItemList.get(i);
				if (Integer.parseInt(line.get(6).toString()) > 1) {
					if (Integer.parseInt(line.get(8).toString()) < 1) {
						FDialog.warn(m_WindowNo, form, "Warning",
								"Please select charge");
						return;
					}
					if (Integer.parseInt(line.get(7).toString()) < 1) {
						FDialog.warn(m_WindowNo, form, "Warning",
								"Please fill quantity");
						return;
					}
					if (line.get(0).toString() == "model") {
						if (Integer.parseInt(line.get(9).toString()) < 1) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Please select model number");
							return;
						}
					}
				}
			}
		*/	
			try {
				FDialog.ask(m_WindowNo, form,"", "Do You Want To Save ?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									cmd_save();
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

			
//			boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To Save?");
//			if (ask) {
//				cmd_save();
//			}
		} catch (Exception e1) {
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
		}
	}

	@SuppressWarnings("static-access")
	private void cmd_save() {

		// StringBuffer sql = new StringBuffer("");
		Boolean IsCommit = true;
		String info = "";
		int mInventory_ID = 0;
		//M_Warehouse_ID = 1000179;
		boolean isProcessed = false;
		boolean isSave = false;

		if (objItemList == null || objItemList.size() < 1) {
			FDialog.warn(m_WindowNo, form, "Warning",
					"Need to fill document information first.");
			return;
		} else {
			boolean availQty = CheckItemQty();
			if (availQty) {

				for (int i = 0; i < objItemList.size(); i++) {
					Vector item = (Vector) objItemList.get(i);

					if (E_Pro_ID == Integer.parseInt(item.get(2).toString())) {
						String proName = item.get(3).toString().concat(" - ")
								.concat(item.get(4).toString());
						FDialog.warn(m_WindowNo, form, "Warning",
								"Product Quantity is not available of ["
										+ proName + "].");
						return;
					}
				}
			}
		}

		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName("WJobCard"), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info
						+ "<font color=red>Error :Transaction: "
						+ get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}
			if (trx.isActive()) {
				if (IsCommit) {
					MInventory mInventory = new MInventory(Env.getCtx(), 0,
							get_TrxName());
					mInventory.setAD_Org_ID(docOrgId);
					mInventory.setM_Warehouse_ID(M_Warehouse_ID);
					Timestamp currentDate = new Timestamp(
							System.currentTimeMillis());
					mInventory.setMovementDate(currentDate);
					mInventory.setC_DocType_ID(1000117); //Internal Use Inventory; --old 1000023
					// mInventory.setDocAction(mInventory.DOCACTION_Complete);
					mInventory.setIsApproved(true);
					mInventory.setProcessed(false);
					String description = txtDes.getValue();
					mInventory.setDescription(description);
					isSave = mInventory.save();
					if (!isSave) {
						IsCommit = false;
						info = info
								+ "\n<font color=red size=3>Error : Not saved in inventory. try again !!!\n"
								+ ""
								+ "The reason May be:"
								+ Msg.translate(ctx, mInventory.getProcessMsg())
								+ "\n Please Contact System Admin\n";
						System.out.println("test::: "+mInventory.getProcessMsg());
					} else {
						mInventory_ID = mInventory.get_ID();
					}

					if (IsCommit) {
						for (int i = 0; i < objItemList.size() && IsCommit; i++) {

							Vector item = (Vector) objItemList.get(i);
							
							///======================Ayesha
							M_Locator_ID = Integer.parseInt(item.get(12).toString()) ;
							//end
							
							//
							
							BigDecimal eneterdQty = new BigDecimal(item.get(7).toString());
							
							if (Integer.parseInt(item.get(6).toString()) > 0
									//&& Integer.parseInt(item.get(7).toString()) > 0
									&& eneterdQty.compareTo(Env.ZERO) == 1
									&& Integer.parseInt(item.get(8).toString()) > 0) {

								MInventoryLineExt mInventoryLine = new MInventoryLineExt( mInventory);

								mInventoryLine.setM_Inventory_ID(mInventory_ID);
								mInventoryLine.setInventoryType("C");
								mInventoryLine.setAD_Org_ID(docOrgId);
								String Prduct_ID = String.valueOf(item.get(6));
								mInventoryLine.setM_Product_ID(Integer
										.parseInt(Prduct_ID));

								int m_AttributeSetInstance_ID = Integer
										.parseInt(item.get(9).toString());
								mInventoryLine
										.setM_AttributeSetInstance_ID(m_AttributeSetInstance_ID);

								mInventoryLine
										.setQtyInternalUse(new BigDecimal(item
												.get(7).toString()));

								// mInventoryLine.setLine(10);
								mInventoryLine.setM_Locator_ID(M_Locator_ID);
								// mInventoryLine.setAD_Org_ID(docOrgId);
								// mInventoryLine.setQtyBook(new
								// BigDecimal(10));

								int C_Charge_ID = Integer.parseInt((item.get(8)
										.toString()));
								mInventoryLine.setC_Charge_ID(C_Charge_ID); // 1000124

								String descrip = item.get(11).toString(); //"Job Card Internal Use";
								mInventoryLine.setDescription(descrip);

								mInventoryLine.setProcessed(false);
								
								//by ayesha @29Sept2024@for report
								int MP_OT_Resource_ID = Integer.parseInt(item.get(10).toString());
								mInventoryLine.setMP_OT_Resource_ID(MP_OT_Resource_ID);
								//end
								
								info = "";
								if (!mInventoryLine.save()) {
									IsCommit = false;
									info = info
											+ "\n<font color=red size=3>Error : Not saved in inventory line. try again !!!\n"
											+ ""
											+ "The reason May be:"
											+ Msg.translate(ctx,
													mInventory.getProcessMsg())
											+ "\n Please Contact System Admin\n";
								}
							}
						}
					}
					if (mInventory_ID > 0 && IsCommit) {
						//String isComplete = mInventory.completeIt();
						//if (isComplete.equals(mInventory.DOCACTION_Complete)) {
							mInventory.setDocAction(mInventory.DOCACTION_Complete);
							isProcessed = false;
							isProcessed = mInventory.processIt(mInventory.DOCACTION_Complete);
							if(isProcessed==false) {
								IsCommit = false;
								info = info
										+ "Not saved in inventory. try again !!! "+mInventory.getProcessMsg();
							}else {
								
							
								if (!mInventory.save()) {
									IsCommit = false;
									info = info
											+ "Not saved in inventory. try again !!! "+mInventory.getProcessMsg();;
								}
								else {
									// int mInventoryID =
									// mInventory.getM_Inventory_ID();
									for (int i = 0; i < objItemList.size() && IsCommit; i++) {
	
										Vector item = (Vector) objItemList.get(i);
	
										BigDecimal eneterdQty = new BigDecimal(item.get(7).toString());
										
										if (Integer.parseInt(item.get(6).toString()) > 0
												//&& Integer.parseInt(item.get(7).toString()) > 0
												&& eneterdQty.compareTo(Env.ZERO) == 1
												&& Integer.parseInt(item.get(8).toString()) > 0) {
											int MP_OT_Resource_ID = Integer.parseInt(item.get(10).toString());
											X_MP_OT_Resource mor = new X_MP_OT_Resource(ctx, MP_OT_Resource_ID,get_TrxName());
											// X_MP_OT mpot = new
											// X_MP_OT(Env.getCtx(),mpotId,
											// get_TrxName());
											mor.setM_Inventory_ID(mInventory_ID); // (mInventoryDocNo);
											if (mor.save()) {
												isProcessed = true;
												// existMInventory_ID = mInventory_ID;
											} else {
												isSave = false;
												IsCommit = false;
												return;
											}
										}
									}
								}
							}
						/*}
						else {
							isSave = false;
							IsCommit = false;
							info = info + "Can not complete inventory. Not saved in inventory. try again !!! "+mInventory.getProcessMsg();;
						}*/
					} else {
						isSave = false;
						IsCommit = false;
						info = info + "Not saved in inventory. try again !!! ";
					}
				}

				if (IsCommit) {
					trx.commit();
					info = "Save Successfully";
					FDialog.info(m_WindowNo, form, "Message", info);

					SessionManager.getAppDesktop().closeActiveWindow();
				} else {
					try {
						trx.rollback();
						info = info + "Transaction Rolled Back.Could not save.";
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"
								+ e1.getMessage());
					}
					FDialog.error(m_WindowNo, form, "Message", info);
				}
			}

		} catch (Exception e) {
			try {
				trx.rollback();
				info = info + "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}

			System.out.println(info);
		}
	}

	public void CheckDocumentNo(String docNo) {
		selectionList.clear();
		documentNo = "";
		docStatus = "";
		docOrgId = 0;
		docOrg = "";
		mpotId = 0;
		// M_Locator_ID = 0;
		docAsset = "";
		M_Warehouse_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "select m.documentNo, m.docstatus, org.ad_org_id, org.name as orgname, m.MP_OT_ID, coalesce(m.M_Inventory_ID,0) as m_inventory_id, ass.value as asset, oinfo.m_warehouse_id"
				+ ",otr.requesttype,  otr.owner , otr.assetcode , otr.assetname , otr.MP_OT_Request_ID " //by ayesha
				+ " from MP_OT as m "
				+ " left join MP_OT_Request otr on(otr.MP_OT_Request_ID = m.MP_OT_Request_ID) " //by ayesha
				+ " left join ad_org as org on org.ad_org_id = m.ad_org_id"
				+ " left join ad_orginfo as oinfo on oinfo.ad_org_id = org.ad_org_id"
				+ " left join a_asset as ass on ass.a_asset_id = m.a_asset_id"
				//+ " WHERE documentNo = '" + docNo + "'";
				+ " WHERE m.documentNo = '" + docNo + "'"; //by ayesha
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				documentNo = rs.getString("documentNo");
				docStatus = rs.getString("docstatus");
				docOrgId = rs.getInt("ad_org_id");
				docOrg = rs.getString("orgname");
				mpotId = rs.getInt("MP_OT_ID");
				// M_Locator_ID = rs.getInt(6);
				docAsset = rs.getString("asset");
				M_Warehouse_ID = rs.getInt("m_warehouse_id");
				
						
				 //by ayesha
				AssetNoExtfield.setValue("");
				AssetNameExtfield.setValue("");
				Extfield.setValue("");
				extServer="";
				MP_OT_Request_ID=0;
				
				if(rs.getString(9) != null && rs.getString(9).equals("E")){					
					AssetNoExtfield.setValue(""+rs.getString(11));
					AssetNameExtfield.setValue(""+rs.getString(12));
					Extfield.setValue(""+rs.getString(10));
					
					AssetNoExtLabel.setVisible(true);
					AssetNoExtfield.setVisible(true);
					AssetNameExtLabel.setVisible(true);
					AssetNameExtfield.setVisible(true);
					ExtLabel.setVisible(true);
					Extfield.setVisible(true);
					connectToExtServerBtn.setVisible(true);
					connectToExtServerBtn.setLabel("Connect To "+rs.getString(10)+" Server");	
					extServer=""+rs.getString(10);					
					MP_OT_Request_ID = rs.getInt(13);
					
				}else {
					AssetNoExtLabel.setVisible(false);
					AssetNoExtfield.setVisible(false);
					AssetNameExtLabel.setVisible(false);
					AssetNameExtfield.setVisible(false);
					ExtLabel.setVisible(false);
					Extfield.setVisible(false);
					connectToExtServerBtn.setVisible(false);
					connectToExtServerBtn.setLabel("");	
					extServer="";
					MP_OT_Request_ID=0;
				}
				//end

			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
	}

	public void CheckPro(int proId) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "Select value, name from M_Product WHERE M_Product_ID="
				+ proId + "";
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				srtProduct = rs.getString(1).concat("_")
						.concat(rs.getString(2));

			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
	}

	private ArrayList<Vector<Object>> getItemByDocumentNo(String docNo) {

		objItemList.clear();
		selectionList.clear();
		ArrayList<Vector<Object>> objItemsList = new ArrayList<Vector<Object>>();

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		String sql = "select coalesce(asset.name, 'No Asset'), coalesce(t.description, 'No Task'), "
				+ "coalesce(pro.m_product_id,0), coalesce(pro.value,'No Item'), "
				+ "coalesce(pro.name,'No Item'), coalesce(r.resourceqty,0), r.MP_OT_Resource_ID "
				+ "from MP_OT as o "
				+ "left join MP_OT_Task as t on t.MP_OT_ID = o.MP_OT_ID "
				+ "left join MP_OT_Resource as r on r.mp_ot_task_id = t.mp_ot_task_id "
				+ "left join a_asset as asset on asset.a_asset_id = o.a_asset_id "
				+ "left join m_product as pro on pro.m_product_id = r.m_product_id "
				+ "WHERE  o.documentNo ='"
				+ docNo
				+ "' AND (r.M_Inventory_ID is null OR r.M_Inventory_ID = 0) "
				+ "AND o.mp_ot_request_id > 0 AND r.resourceqty > 0";

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> objItem = new Vector<Object>();
				objItem.add(rs.getString(1)); // asset
				objItem.add(rs.getString(2)); // task
				objItem.add(rs.getString(3)); // product id
				objItem.add(rs.getString(4)); // product value
				objItem.add(rs.getString(5)); // product Name
				objItem.add(rs.getString(6)); // product qty
				objItem.add(rs.getString(3)); // update product id same as
												// product id
				objItem.add(rs.getString(6)); // update product qty same as
												// product qty
				objItem.add(0); // initial value for charge id
				objItem.add(0); // initial value for attribute instance id
				objItem.add(rs.getInt(7)); // MP_OT_Resource_Id
				objItem.add(""); // line description
				objItemsList.add(objItem);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return objItemsList;
	}

	private boolean CheckItemQty() {
		boolean check = false;
		M_Locator_ID = 0;
		ResultSet rs = null;
		PreparedStatement pstmt = null;
		for (int i = 0; i < objItemList.size(); i++) {
			Vector item = (Vector) objItemList.get(i);
			
			/*============Added by Ayesha same as save function
			if (Integer.parseInt(item.get(6).toString()) > 0
					&& Integer.parseInt(item.get(7).toString()) > 0
					&& Integer.parseInt(item.get(8).toString()) > 0) {
			//end
			 * 
			 */
			
			int ProId = Integer.parseInt(item.get(6).toString());
			if (ProId > 0) {
				int attId = Integer.parseInt(item.get(9).toString());
				String att = item.get(0).toString();
				int locatorID = Integer.parseInt(item.get(12).toString());
				String sql = "";
			/*	String locatorId = "select loc.m_locator_id from m_locator as loc left join m_warehouse as w on w.m_warehouse_id = loc.m_warehouse_id left join ad_org as org on org.ad_org_id = w.ad_org_id where w.m_warehouse_id=(select m_warehouse_id from  m_warehouse where ad_org_id="
						+ docOrgId+ " order by m_warehouse_id FETCH FIRST ROW ONLY) and org.ad_org_id='"
						+ docOrgId
						+ "' and w.isactive='Y' AND loc.isdefault = 'Y' ";
						*/
				if (attId > 0 && att == "model") {
					//sql = "select m_product_id, SUM(qtyOnHand - qtyreserved) as qtyOnHand, M_Locator_ID "//("
					sql = "select m_product_id, SUM(qtyOnHand) as qtyOnHand, M_Locator_ID "//("

							//+ locatorId
						//	+ ") as locator_Id "
							+ " from M_StorageOnHand "
							+ " WHERE M_Product_ID="
							+ ProId
							+ " AND M_AttributeSetInstance_ID="
							+ attId
							+ ""
							+ " AND M_Locator_ID="//("
							+locatorID
						//	+ locatorId
							//+ ") "
							+ " group by m_product_id ,M_Locator_ID ";

				} else {
					//sql = "select m_product_id, SUM(qtyOnHand - qtyreserved) as qtyOnHand, M_Locator_ID "//("
					sql = "select m_product_id, SUM(qtyOnHand) as qtyOnHand, M_Locator_ID "//("

						//	+ locatorId
						//	+ ") as locator_Id"
							+ "  from M_StorageOnHand "
							+ " WHERE M_Product_ID="
							+ ProId
							/* + " AND M_AttributeSetInstance_ID=0 " */
							+ " AND M_Locator_ID = "//("
							+locatorID
						//	+ locatorId
							//+ ")"
							+ " group by m_product_id, M_Locator_ID ";

				}

				try {
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						M_Locator_ID = rs.getInt(3);
						if ((new BigDecimal(item.get(7).toString()))
								.compareTo(rs.getBigDecimal(2)) == 1) {
							E_Pro_ID = ProId;
							return true;
						}
					} else {
						E_Pro_ID = ProId;
						return true;
					}
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					return false;
				} finally {
					try {
						if (rs != null) {
							rs.close();
							rs = null;
						}
						if (pstmt != null) {
							pstmt.close();
							pstmt = null;
						}
					} catch (Exception e) {

						log.log(Level.SEVERE, sql.toString(), e);
					}
				}
			}
		}
		//}
		return false;
	}

	private void ClearList() {
		if (parameterLeaveListDetPanel != null) {
			parameterLeaveListDetPanel.getChildren().clear();
		}
		if (parameterLeaveLayoutDynSelection != null) {
			parameterLeaveLayoutDynSelection.getChildren().clear();
		}
		if (row1DynSelection != null) {
			row1DynSelection.getChildren().clear();
		}
		if (rowsDynSelection != null) {
			rowsDynSelection.getChildren().clear();
		}
		docAsset = "";
		objItemList.clear();
		selectionList.clear();
		chargeKeyNamePair = null;
		btnAddExtra.setDisabled(true);
		//====
		locKeyNamePair =null;
	}

	private KeyNamePair[] getCharges() {
		
		
		String sql = "";
		try {
			
			//added by shyamal on 12-05-2021
		    int orgtypeid=0;
		    String sqlorgtype="select ad_orgtype_id from ad_orginfo where ad_org_id=(select ad_org_id from ad_org where ad_org_id="+docOrgId+")";
		    orgtypeid=DB.getSQLValue(get_TrxName(), sqlorgtype);

		    if(orgtypeid==1000004 || orgtypeid==1000015)
		    ///if(docOrg.matches("(.*)Mill(.*)") || docOrg.matches("(.*)mill(.*)"))
		    //end by shyamal on 12-05-2021
			//if(docOrg.matches("(.*)Mill(.*)") || docOrg.matches("(.*)mill(.*)")) 
		    {
		    	
				//sql = "SELECT C_Charge_ID,Name  FROM  C_Charge where name ilike '%R & M%' AND AD_Client_ID =1000000"
				sql = "SELECT C_Charge_ID,Name  FROM  C_Charge where name ilike 'Maintenance%' AND AD_Client_ID =1000000"

						+ " ORDER BY Name";
			}
			else{
				sql = "SELECT C_Charge_ID,Name  FROM  C_Charge where c_charge_id in (1000082, 1000083, 1000121, 1000004,1001406, 1001875) AND AD_Client_ID =1000000" //1001406 added by ayesha @03jan2024@
						+ " ORDER BY Name";
			}
			
			// System.out.println("sql"+sql);
			// return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(sql,
			// "C_Charge", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);

			return DB.getKeyNamePairs(sql, true);

		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return chargeKeyNamePair;
		}

	} // getCharges

	/**
	 * Set Trx
	 *
	 * @param trxName
	 *            transaction
	 */
	private String m_trxName = null;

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
	
	//=================Added by Ayesha
	private int SelectedlocatorId(Listbox locatorField) {
		try {
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue = null;
			int M_Locator_ID = 0;
			if (listitem != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();

				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			return M_Locator_ID;

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
			return 0;
		}
	}
	
	private void RearrangeList1() {
		try {
			for (int i = 0; objItemList.size() > i; i++) {
				Vector item = (Vector) objItemList.get(i);
				Vector line1 = (Vector) selectionList.get(i);
				// dynRowAsset = new Label();
				// dynRowAsset.setValue(item.get(0).toString());

				// dynRowTask = new Label();
				// dynRowTask.setValue(item.get(1).toString());

				// dynRowProCode = new Label();
				// dynRowProCode.setValue(item.get(2).toString());

				dynRowProName = new Label();
				String proName = item.get(3).toString().concat(" - ")
						.concat(item.get(4).toString());
				dynRowProName.setValue(proName);

				dynRowQty = new Label();
				dynRowQty.setValue(item.get(7).toString());

				// C_BPartner.C_BPartner_ID

				String delName = item.get(3).toString().concat(" - ")
						.concat(item.get(4).toString());
				MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo,
						0, AD_Column_ID, DisplayType.Search);
				dynRowDelPro = ( WSearchEditor) line1.get(0);
				dynRowDelPro.addValueChangeListener(this);
				dynRowDelPro.setValue(item.get(6).toString());
			//	line1.add(dynRowDelPro);

				dynRowDelQty = ( Textbox)line1.get(1);
				dynRowDelQty.setValue(item.get(7).toString());
			//	line1.add(dynRowDelQty);
				dynRowDelQty.setStyle("width:60px");

				dynRowDelQty.addEventListener(Events.ON_CLICK, this);
				dynRowDelQty.addEventListener(Events.ON_OK, this);
				dynRowDelQty.addEventListener(Events.ON_CHANGE, this);

				// charge
				String chargeName = "NoCharge";
				chargeField = (Listbox) line1.get(2);
							
						
				//============Added by ayesha for locator===============
				chargeField.setWidth("150px");
				locField =(Listbox) line1.get(5);				
				locField.setWidth("150px");				
				//==============

				
				WPAttributeEditor1 productAttribute = (WPAttributeEditor1) line1.get(3);		
							
				dynRowLineDes = (Textbox) line1.get(4);
		
				row1DynSelection.appendCellChild(dynRowProName,2);
				row1DynSelection.appendCellChild(dynRowQty,1);
				row1DynSelection.appendCellChild(dynRowDelPro.getComponent(),2);
				// row1DynSelection.appendChild(dynRowDeliveryPro);
				row1DynSelection.appendCellChild(dynRowDelQty,1);
				row1DynSelection.appendCellChild(chargeField,2);
				//===========
				row1DynSelection.appendCellChild(locField,2);
				//===============
				
				row1DynSelection.appendCellChild(productAttribute.getComponent(),2);
				row1DynSelection.appendCellChild(dynRowLineDes,2);

				row1DynSelection = rowsDynSelection.newRow();
			}

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

	}
	
	//========= 
	ArrayList saveData= new ArrayList();
	private void connecttoExtServer() {
		
		String owner = ""+Extfield.getValue();
		
		if(owner != null) {
			
			WExternalAssetView ss= new WExternalAssetView(m_WindowNo,extServer,MP_OT_Request_ID );
			 
			ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
					//if(ss.getAssetList().size() > 0) {					
						saveData = ss.getAssetList();
						String txtDocNo = docNoField.getValue().toString();
						CheckDocumentNo(txtDocNo);	
					//}
				}
			});				 							
		}		
	}

	//end
}
