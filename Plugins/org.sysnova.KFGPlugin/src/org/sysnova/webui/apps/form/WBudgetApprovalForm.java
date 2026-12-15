package org.sysnova.webui.apps.form;

import java.io.BufferedReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import javax.swing.plaf.multi.MultiColorChooserUI;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Tab;
import org.adempiere.webui.component.Tabbox;
import org.adempiere.webui.component.Tabpanel;
import org.adempiere.webui.component.Tabpanels;
import org.adempiere.webui.component.Tabs;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.TreeMaintenance.ListItem;
import org.compiere.model.MAccount;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MCharge;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MJournalLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MTable;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.model.X_T_Budget;
import org.sysnova.model.X_T_BudgetProduction;
import org.sysnova.model.X_T_BudgetProductionLine;
import org.sysnova.webui.factory.KFGAdvanceSettlement;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Decimalbox;
import org.zkoss.zul.Fileupload;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.Radio;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;

import java.io.InputStreamReader;

//extends KFGAdvanceSettlement
public class WBudgetApprovalForm  implements IFormController, EventListener<Event>,ValueChangeListener
{
	private static final long serialVersionUID = 1L;
	private static CLogger log = CLogger.getCLogger(WBudgetApprovalForm.class);
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	
	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();
	private Groupbox grpIssuePanel = new Groupbox();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productColRow = null;
		
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	Panel parameterPanel = new Panel();
	Panel billPanel = new Panel();
	Panel issueDataListPanel = new Panel();
	
	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();
	ArrayList paymentList = new ArrayList();

	Row issueProductRow = null;
	Row issueProductColRow = null;
	int C_BPartner_ID = 0;
	int C_Order_ID = 0;
	int C_Payment_ID = 0;
	int New_C_Payment_ID = 0; 
	int C_Cash_ID = 0;
	
	boolean isSave = true;
	Trx trx = null;
	private String info = "";
	private String m_trxName = null;
	
	//=============================new code start
	//////////////////////////////Tab /////////////////////////////
	private Tabbox tabbedPane = new Tabbox();
	private Tabs tabs = new Tabs();
	private Tabpanels tabpanels = new Tabpanels();

	
	private HashMap noteDetailsMap = new HashMap();
	
	private WNumberEditor totalDrAmountField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal totalDrAmount = BigDecimal.ZERO;
	
	private WNumberEditor totalCrAmountField = new WNumberEditor("p_DRAmountField", false, false, true, DisplayType.Amount, "");
	private BigDecimal totalCrAmount = BigDecimal.ZERO;
	
	private WNumberEditor differenceAmountField = new WNumberEditor("p_amountDifferenceField", false, false, true, DisplayType.Amount, "");
	private BigDecimal differenceAmount = BigDecimal.ZERO;
	
	//=============for Expense
	private ArrayList expense_line_value = new ArrayList();
	private ArrayList expense_line_value_db = new ArrayList();
	private ArrayList old_expense_data_id = new ArrayList();
	
	private Listbox periodField = new Listbox();
	private int periodID = 0;
	private int temp_periodid = 0;
	
	private Listbox costCenterField = new Listbox();
	private int costCenterID = 0;
	
	private Listbox functionField = new Listbox();
	private int functionID = 0;
	
	private Listbox departmentField = new Listbox();
	private int departmentID = 0;
	
	private Listbox COAField = new Listbox();
	private int COAID = 0;
	
	private Listbox chargeField = new Listbox();
	private int chargeID = 0;
	
	private Label accountNameLabel = new Label();
	
	private WNumberEditor DRAmountField = new WNumberEditor("amountField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal DRAmount = BigDecimal.ZERO;
	
	private WNumberEditor CRAmountField = new WNumberEditor("amountField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal CRAmount = BigDecimal.ZERO;
	
	private Button impExpenseInfoBtn = new Button("Import Expense");
	private Button deleteAllExpenseInfoBtn = new Button("Delete All");
	
	private Textbox descriptionField = new Textbox();
	
	
	
	private Groupbox grpLinePanel = new Groupbox();
	private Grid lineGRD = new Grid();
	private Rows LineRows = lineGRD.newRows();
	private Row LineRow = null;
	
	//==========Purchase
	private ArrayList purchase_line_value = new ArrayList();
	private ArrayList purchase_line_value_db = new ArrayList();
	private ArrayList old_purchase_data_id = new ArrayList();
	
	private Listbox p_periodField = new Listbox();
	private int p_periodID = 0;
	
	private Listbox p_costCenterField = new Listbox();
	private int p_costCenterID = 0;
	
	private Listbox p_functionField = new Listbox();
	private int p_functionID = 0;
	
	private Listbox p_departmentField = new Listbox();
	private int p_departmentID = 0;
	
	private Listbox p_COAField = new Listbox();
	private int p_COAID = 0;
	
	private Listbox p_chargeField = new Listbox();
	private int p_chargeID = 0;
	
	private Label p_accountNameLabel = new Label();
	
//	private WTableDirEditor p_productSearchField = null;
	private WSearchEditor p_productSearchField = null;
	private int p_productID = 0;
	
	private Label p_UOMLabel = new Label();
	
	private WNumberEditor p_qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal p_qty = BigDecimal.ZERO;
	
	private WNumberEditor p_rateField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal p_rate = BigDecimal.ZERO;
	
	private WNumberEditor p_amountField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal p_amount = BigDecimal.ZERO;
	
	private WNumberEditor p_DRAmountField = new WNumberEditor("p_DRAmountField", false, false, true, DisplayType.Amount, "");
	private BigDecimal p_DRAmount = BigDecimal.ZERO;
	
	private WNumberEditor p_CRAmountField = new WNumberEditor("p_CRAmountField", false, false, true, DisplayType.Amount, "");
	private BigDecimal p_CRAmount = BigDecimal.ZERO;
	
	private Button impPurchaseInfoBtn = new Button("Import Purchase");
	private Button deleteAllPurchaseInfoBtn = new Button("Delete All");
	
	private Textbox p_descriptionField = new Textbox();
	private String p_description = "";
	
	
	//============ For Production
	private Listbox prod_periodField = new Listbox();
	private int prod_periodID = 0;
	
	private Listbox prod_costCenterField = new Listbox();
	private int prod_costCenterID = 0;
	
	private Listbox prod_functionField = new Listbox();
	private int prod_functionID = 0;
	
	private Listbox prod_departmentField = new Listbox();
	private int prod_departmentID = 0;
	
	
//		private WTableDirEditor prod_productSearchField = null;
	private WSearchEditor prod_productSearchField = null;
	private int prod_productID = 0;
	
	private Label prod_UOMLabel = new Label();
	
	private WNumberEditor prod_qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal prod_qty = BigDecimal.ZERO;
	
	private BigDecimal prod_totalQty = BigDecimal.ZERO;
	private BigDecimal prod_totalDRAmount = BigDecimal.ZERO;
	
	private Button impProductionInfoBtn = new Button("Import Production");
	
	private int edit_main_product_id = 0;
	
	HashMap bom_map = new HashMap();
	ArrayList bom_List = new ArrayList();
	ArrayList mainProduct_List = new ArrayList();
	private ArrayList old_production_head_id = new ArrayList();
	private ArrayList old_production_line_id = new ArrayList();
	
	
	//============ For Move
	private Listbox move_periodField = new Listbox();
	private int move_periodID = 0;
	
	private Listbox move_costCenterField = new Listbox();
	private int move_costCenterID = 0;
	
	private Listbox move_to_costCenterField = new Listbox();
	private int move_to_costCenterID = 0;
	
	private Listbox move_functionField = new Listbox();
	private int move_functionID = 0;
	
	private Listbox move_departmentField = new Listbox();
	private int move_departmentID = 0;
	
	
//	private WTableDirEditor prod_productSearchField = null;
	private WSearchEditor move_productSearchField = null;
	private int move_productID = 0;
			
	private Label move_UOMLabel = new Label();
	
	private WNumberEditor move_qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal move_qty = BigDecimal.ZERO;
	
	private WNumberEditor move_rateField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal move_rate = BigDecimal.ZERO;
	
	private Textbox move_descriptionField = new Textbox();
	
	private Button impMoveInfoBtn = new Button("Import Move");
		
	ArrayList move_List = new ArrayList();
	private ArrayList old_move_data_id = new ArrayList();
	
	
	//========= for Sales
	private Listbox sales_periodField = new Listbox();
	private int sales_periodID = 0;
	
	private Listbox sales_costCenterField = new Listbox();
	private int sales_costCenterID = 0;
	
	private Listbox sales_functionField = new Listbox();
	private int sales_functionID = 0;
	
	private Listbox sales_departmentField = new Listbox();
	private int sales_departmentID = 0;
	
	private Listbox sales_bpartnerField = new Listbox();
	private int sales_bpartnerID = 0;
	
	
//		private WTableDirEditor prod_productSearchField = null;
	private WSearchEditor sales_productSearchField = null;
	private int sales_productID = 0;
		
	private Label sales_UOMLabel = new Label();
	
	private WNumberEditor sales_qtyField = new WNumberEditor("sales_qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal sales_qty = BigDecimal.ZERO;
	
	private WNumberEditor sales_COGSRateField = new WNumberEditor("sales_COGSRateField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal sales_COGSRate = BigDecimal.ZERO;
	
	private WNumberEditor sales_RevenueRateField = new WNumberEditor("sales_RevenueRateField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal sales_RevenueRate = BigDecimal.ZERO;
	
	private WNumberEditor sales_DRAmountField = new WNumberEditor("sales_DRAmountField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal sales_DRAmount = BigDecimal.ZERO;
	
	private WNumberEditor sales_CRAmountField = new WNumberEditor("sales_CRAmountField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal sales_CRAmount = BigDecimal.ZERO;
	
	private WNumberEditor sales_selling_rateField = new WNumberEditor("sales_selling_rateField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal sales_selling_rate = BigDecimal.ZERO;
	
	private Textbox sales_descriptionField = new Textbox();
	
	private Button impSalesInfoBtn = new Button("Import Sales");
	private Button deleteAllSalesInfoBtn = new Button("Delete All");
		
	ArrayList sales_List = new ArrayList();
	private ArrayList old_sales_data_id = new ArrayList();
	private String Retained_Earning_code = "30012001";  //(Chart of Accounts)
	
	//=============================new code end
	
	
	public WBudgetApprovalForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}
	
	public void onEvent(Event e) throws Exception 
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source == part1Tab_h) {

			grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:97.5%;top:88%;");

			totalDrAmountField.setValue(null);
			totalCrAmountField.setValue(null);
			differenceAmountField.setValue(null);
			
			LineRows.getChildren().clear();
			
			purchase_line_value.clear();
			old_purchase_data_id.clear();
			
			bom_List.clear();
			mainProduct_List.clear();
			
			move_List.clear();
			old_move_data_id.clear();
			
			sales_List.clear();
			old_sales_data_id.clear();
			
			p_costCenterField.setEnabled(false);
	    	p_functionField.setEnabled(false);
	    	p_departmentField.setEnabled(false);
	    	p_COAField.setEnabled(false);
	    	p_chargeField.setEnabled(false);
	    	p_productSearchField.setReadWrite(false);
	    	
	    	clearPurchaseFieldandVariableData();
			clearProductionFieldandVariableData();
			clearMoveFieldandVariableData();
			clearSalesFieldandVariableData();
	       
	    } else if (source == part2Tab_h) {
	    	
	    	grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:97.5%;top:93%;");
	    	
	    	totalDrAmountField.setValue(null);
			totalCrAmountField.setValue(null);
			differenceAmountField.setValue(null);
	    	
			LineRows.getChildren().clear();
			
			expense_line_value.clear();
			old_expense_data_id.clear();
			
//			purchase_line_value.clear();
//			old_purchase_data_id.clear();
			
			bom_List.clear();
			mainProduct_List.clear();
			
			move_List.clear();
			old_move_data_id.clear();
			
			sales_List.clear();
			old_sales_data_id.clear();
			
			costCenterField.setEnabled(false);
	    	functionField.setEnabled(false);
	    	departmentField.setEnabled(false);
	    	COAField.setEnabled(false);
	    	chargeField.setEnabled(false);
	    	
	    	clearExpenseFieldandVariableData();
			clearProductionFieldandVariableData();
			clearMoveFieldandVariableData();
			clearSalesFieldandVariableData();
	    }
	    else if (source == part3Tab_h) {
	    	
	    	grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:97.5%;top:83%;");

	    	totalDrAmountField.setValue(null);
			totalCrAmountField.setValue(null);
			differenceAmountField.setValue(null);
	    	
			LineRows.getChildren().clear();
			
			expense_line_value.clear();
			old_expense_data_id.clear();
			
			purchase_line_value.clear();
			old_purchase_data_id.clear();
			
			move_List.clear();
			old_move_data_id.clear();
			
			sales_List.clear();
			old_sales_data_id.clear();
			
			costCenterField.setEnabled(false);
	    	functionField.setEnabled(false);
	    	departmentField.setEnabled(false);
	    	COAField.setEnabled(false);
	    	chargeField.setEnabled(false);
	    	
	    	p_costCenterField.setEnabled(false);
	    	p_functionField.setEnabled(false);
	    	p_departmentField.setEnabled(false);
	    	p_COAField.setEnabled(false);
	    	p_chargeField.setEnabled(false);
	    	p_productSearchField.setReadWrite(false);
	    	
	    	clearPurchaseFieldandVariableData();	    	
			clearExpenseFieldandVariableData();
			clearMoveFieldandVariableData();
			clearSalesFieldandVariableData();
	    }
	    else if (source == part4Tab_h) {
	    	
	    	grpTotal.setStyle("height:0%;overflow:auto;position:absolute;width:97.5%;top:83%;");

	    	totalDrAmountField.setValue(null);
			totalCrAmountField.setValue(null);
			differenceAmountField.setValue(null);
	    	
			LineRows.getChildren().clear();
			
			expense_line_value.clear();
			old_expense_data_id.clear();
			
			purchase_line_value.clear();
			old_purchase_data_id.clear();
			
			bom_List.clear();
			mainProduct_List.clear();
			
			sales_List.clear();
			old_sales_data_id.clear();
			
			
			costCenterField.setEnabled(false);
	    	functionField.setEnabled(false);
	    	departmentField.setEnabled(false);
	    	COAField.setEnabled(false);
	    	chargeField.setEnabled(false);
	    	
	    	p_costCenterField.setEnabled(false);
	    	p_functionField.setEnabled(false);
	    	p_departmentField.setEnabled(false);
	    	p_COAField.setEnabled(false);
	    	p_chargeField.setEnabled(false);
	    	p_productSearchField.setReadWrite(false);
	    	
	    	clearPurchaseFieldandVariableData();	    	
			clearExpenseFieldandVariableData();
			clearProductionFieldandVariableData();
			clearSalesFieldandVariableData();
	    }
	    else if (source == part5Tab_h) {
	    	
	    	grpTotal.setStyle("height:0%;overflow:auto;position:absolute;width:97.5%;top:83%;");

	    	totalDrAmountField.setValue(null);
			totalCrAmountField.setValue(null);
			differenceAmountField.setValue(null);
	    	
			LineRows.getChildren().clear();
			
			expense_line_value.clear();
			old_expense_data_id.clear();
			
			purchase_line_value.clear();
			old_purchase_data_id.clear();
			
			bom_List.clear();
			mainProduct_List.clear();
			
			move_List.clear();
			old_move_data_id.clear();
			
			
			costCenterField.setEnabled(false);
	    	functionField.setEnabled(false);
	    	departmentField.setEnabled(false);
	    	COAField.setEnabled(false);
	    	chargeField.setEnabled(false);
	    	
	    	p_costCenterField.setEnabled(false);
	    	p_functionField.setEnabled(false);
	    	p_departmentField.setEnabled(false);
	    	p_COAField.setEnabled(false);
	    	p_chargeField.setEnabled(false);
	    	p_productSearchField.setReadWrite(false);
	    	
			clearPurchaseFieldandVariableData();	    	
			clearExpenseFieldandVariableData();
			clearProductionFieldandVariableData();
			clearMoveFieldandVariableData();
	    }
	    else if (source == periodField) {	    	

//		    periodID = 0;
		    temp_periodid = 0;
		    int period_id = 0;
		    Listitem item = periodField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            period_id = knp.getKey();		            
		        } else if (value instanceof Integer) {
		        	period_id = (Integer) value;
		        }
		    }
		    temp_periodid = period_id;
		    if(expense_line_value.size() > 0) {

		    	if(/*periodID > 0 &&*/ periodID != period_id) {
		    		try {
						FDialog.ask(m_WindowNo, form,"Existing data will be deleted. Do you want to continue?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try {
											expense_line_value.clear();
											LineRows.getChildren().clear();
											clearExpenseFieldandVariableData();
											periodField.setSelectedItem(item);
											periodID = temp_periodid;
										} catch (Exception e) {
											// TODO Auto-generated catch block
											e.printStackTrace();
										}
									}
							}
						});
					} catch (Exception e1) {
						// TODO: handle exception
					}
		    	}	    	
		    	
		    }
		    periodID = period_id;
		    if(periodID > 0) {
		    	costCenterField.setEnabled(true);
		    	functionField.setEnabled(true);
		    	departmentField.setEnabled(true);
		    	COAField.setEnabled(true);
		    	chargeField.setEnabled(true);		    		    	
		    	
		    }else {
		    	costCenterField.setEnabled(false);
		    	functionField.setEnabled(false);
		    	departmentField.setEnabled(false);
		    	COAField.setEnabled(false);
		    	chargeField.setEnabled(false);
		    }		    
		    
		}
	    else if (source == costCenterField) {

		    costCenterID = 0;
		    Listitem item = costCenterField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            costCenterID = knp.getKey();
		        } else if (value instanceof Integer) {
		            costCenterID = (Integer) value;
		        }
		    }
		    if(costCenterID > 0 && periodID > 0) {
		    	old_expense_data_id.clear();
		    	getExpenseDetailsLineData();
		    }
		}
		else if (source == functionField) {
//			functionID = 0;
		    Listitem item = functionField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            functionID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	functionID = (Integer) value;
		        }
		    }
		   
		    departmentField.removeAllItems();
		    departmentField.setValue(null);
		    if(functionID > 0) {
		    	
		    	KeyNamePair[] departmentFieldKeyNamePair = getDepartment(functionID);
				for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
					departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
				}
		    }
		}
		else if (source == departmentField) {
			departmentID = 0;			
		    Listitem item = departmentField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            departmentID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	departmentID = (Integer) value;
		        }
		    }
		}
		else if (source == COAField) {
			
			COAID = 0;
		    Listitem item = COAField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            COAID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	COAID = (Integer) value;
		        }
		    }
		    if(COAID > 0) {
		    	chargeField.setEnabled(false);
		    }else {
		    	chargeField.setEnabled(true);		    }
		}
		else if (source == chargeField) {
			chargeID = 0;
		    Listitem item = chargeField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            chargeID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	chargeID = (Integer) value;
		        }
		    }
		    String accname = "";
		    if(chargeID > 0) {
		    	Object[] accountObj = getAccountNameByChargeID(chargeID);				
	        	accname = (String) accountObj[1];		 
				accountNameLabel.setValue(accname);
				
				COAField.setEnabled(false);
		    }else {
		    	COAField.setEnabled(true);
		    	accountNameLabel.setValue(accname);
		    }
		}
		else if(source == deleteAllExpenseInfoBtn) {
			
			try {
				FDialog.ask(m_WindowNo, form,"Do You Want To Delete All Data?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try {
								
									deleteAllExpenseData();
									
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
		
		//============= Purchase
		else if (source == p_periodField) {
					
//		    p_periodID = 0;
		    int period_id = 0;
		    Listitem item = p_periodField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            period_id = knp.getKey();
		        } else if (value instanceof Integer) {
		        	period_id = (Integer) value;	
		        }
		    }
		    
		    temp_periodid = period_id;
		    if(purchase_line_value.size() > 0) {		    	
		    	if(/*p_periodID > 0 && */p_periodID != period_id) {
		    		try {
			            FDialog.ask(m_WindowNo, form, "Existing data will be deleted. Do you want to continue?", result -> {
			                if(result) {
			                    try {
			                        purchase_line_value.clear();
			                        LineRows.getChildren().clear();
			                        clearPurchaseFieldandVariableData();
			                        p_periodField.setSelectedItem(item);
									p_periodID = temp_periodid;
			                    } catch (Exception e1) {
			                        e1.printStackTrace();
			                    }
			                }
			            });
			        } catch (Exception e2) {
			            // TODO: handle exception
			        }
		    	}
				
		    }
		    
		    p_periodID = period_id;
		    if(p_periodID > 0) {
		    	p_costCenterField.setEnabled(true);
		    	p_functionField.setEnabled(true);
		    	p_departmentField.setEnabled(true);
		    	p_COAField.setEnabled(true);
		    	p_chargeField.setEnabled(true);
		    	p_productSearchField.setReadWrite(true);
		    	
		    	
		    }else {
		    	p_costCenterField.setEnabled(false);
		    	p_functionField.setEnabled(false);
		    	p_departmentField.setEnabled(false);
		    	p_COAField.setEnabled(false);
		    	p_chargeField.setEnabled(false);
		    	p_productSearchField.setReadWrite(false);
		    }
		}
		else if (source == p_costCenterField) {

		    p_costCenterID = 0;
		    Listitem item = p_costCenterField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            p_costCenterID = knp.getKey();
		          
		        } else if (value instanceof Integer) {
		            p_costCenterID = (Integer) value;
		           
		        }
		    }
		    
		    if(p_periodID > 0 && p_costCenterID > 0) {
		    	old_purchase_data_id.clear();
		    	getPurchaseDetailsLineData();
		    }
		}
		else if (source == p_functionField) {
//			p_functionID = 0;
		    Listitem item = p_functionField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            p_functionID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	p_functionID = (Integer) value;
		        }
		    }
		    
		    p_departmentField.removeAllItems();
		    p_departmentField.setValue(null);
		    if(p_functionID > 0) {
		    	KeyNamePair[] departmentFieldKeyNamePair = getDepartment(p_functionID);
				for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
					p_departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
				}
		    }
		}
		else if (source == p_departmentField) {
			p_departmentID = 0;
		    Listitem item = p_departmentField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            p_departmentID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	p_departmentID = (Integer) value;
		        }
		    }
		}
		else if (source == p_COAField) {
			p_COAID = 0;
		    Listitem item = p_COAField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            p_COAID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	p_COAID = (Integer) value;
		        }
		    }
		    if(p_COAID > 0) {
		    	p_chargeField.setEnabled(false);
		    }else {
		    	p_chargeField.setEnabled(true);
		    }
		}
		else if (source == p_chargeField) {
			p_chargeID = 0;
		    Listitem item = p_chargeField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            p_chargeID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	p_chargeID = (Integer) value;
		        }
		    }
		    
		    String accname = "";
		    if(p_chargeID > 0) {
		    	Object[] accountObj = getAccountNameByChargeID(p_chargeID);				
	        	accname = (String) accountObj[1];
				p_accountNameLabel.setValue(accname);
				
				p_COAField.setEnabled(false);
				
		    }else {
		    	p_COAField.setEnabled(true);
		    	p_accountNameLabel.setValue(accname);
		    }
		    
		}
		else if (source == impPurchaseInfoBtn) {

	        if (e instanceof UploadEvent) {
	            UploadEvent uploadEvent = (UploadEvent) e;
	            Media media = uploadEvent.getMedia();	         
	            if (media != null) {
//	            	System.out.println("File name: " + media.getName());
//	                System.out.println("File format: " + media.getFormat());
	                if(media.getFormat().equals("csv")) {
	                	importPurchaseCSVFile(media);
	                }else {
	                	FDialog.error(m_WindowNo, form, "Error", " Please select 'csv' File");
	                	return;
	                }
	                
	            } else {
	                FDialog.error(m_WindowNo, form, "Error", "No file selected");
	            }
	        }
	    }
		else if (source == impExpenseInfoBtn) {

	        if (e instanceof UploadEvent) {
	            UploadEvent uploadEvent = (UploadEvent) e;
	            Media media = uploadEvent.getMedia();         
	            if (media != null) {

	                if(media.getFormat().equals("csv")) {
	                	importExpenseCSVFile(media);
	                }else {
	                	FDialog.error(m_WindowNo, form, "Error", " Please select 'csv' File");
	                	return;
	                }
	            } else {
	                FDialog.error(m_WindowNo, form, "Error", "No file selected");
	            }
	        }
	    }
		else if(source == deleteAllPurchaseInfoBtn) {
			
			try {
				FDialog.ask(m_WindowNo, form,"Do You Want To Delete All Data?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try {
								
									deleteAllPurchaseData();
									
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
		//=============For Production
		else if(source == prod_periodField) {
			Listitem item = prod_periodField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            prod_periodID = knp.getKey();		            
		        } else if (value instanceof Integer) {
		        	prod_periodID = (Integer) value;
		        }
		    }
		}
		else if (source == prod_costCenterField) {

		    prod_costCenterID = 0;
		    Listitem item = prod_costCenterField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            prod_costCenterID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	prod_costCenterID = (Integer) value;
		        }
		    }
		    if(prod_costCenterID > 0 && prod_productID > 0) {
		    	old_production_head_id.clear();
		    	old_production_line_id.clear();
		    	getProductionDetailsLineData();
		    }
		}
		else if (source == prod_functionField) {
//			p_functionID = 0;
		    Listitem item = prod_functionField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            prod_functionID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	prod_functionID = (Integer) value;
		        }
		    }
		    
		    prod_departmentField.removeAllItems();
		    prod_departmentField.setValue(null);
		    if(prod_functionID > 0) {
		    	KeyNamePair[] departmentFieldKeyNamePair = getDepartment(prod_functionID);
				for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
					prod_departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
				}
		    }
		}
		else if (source == prod_departmentField) {
			prod_departmentID = 0;
		    Listitem item = prod_departmentField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            prod_departmentID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	prod_departmentID = (Integer) value;
		        }
		    }
		}
		else if (source == impProductionInfoBtn) {

	        if (e instanceof UploadEvent) {
	            UploadEvent uploadEvent = (UploadEvent) e;
	            Media media = uploadEvent.getMedia();         
	            if (media != null) {

	                if(media.getFormat().equals("csv")) {
	                	importProductionCSVFile(media);
	                }else {
	                	FDialog.error(m_WindowNo, form, "Error", " Please select 'csv' File");
	                	return;
	                }
	            } else {
	                FDialog.error(m_WindowNo, form, "Error", "No file selected");
	            }
	        }
	    }
		//=============== for Move
		else if(source == move_periodField) {
			Listitem item = move_periodField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            move_periodID = knp.getKey();		            
		        } else if (value instanceof Integer) {
		        	move_periodID = (Integer) value;
		        }
		    }
		}
		else if(source == move_costCenterField) {
			move_costCenterID = 0;
		    Listitem item = move_costCenterField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            move_costCenterID = knp.getKey();
		        } else if (value instanceof Integer) {
		            move_costCenterID = (Integer) value;
		        }
		    }
		    if(move_costCenterID > 0 && move_productID > 0) {
		    	old_move_data_id.clear();
		    	getMoveDetailsLineData();

		    }
		}
		else if (source == move_to_costCenterField) {

		    move_to_costCenterID = 0;
		    Listitem item = move_to_costCenterField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            move_to_costCenterID = knp.getKey();
		        } else if (value instanceof Integer) {
		            move_to_costCenterID = (Integer) value;
		        }
		    }
		    
		    
		    if(move_to_costCenterID <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Move Cost Center.");
				move_to_costCenterField.setValue(null);			
	        	return;
			}
		    if(move_periodID <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Period.");
				move_to_costCenterField.setValue(null);			
	        	return;
			}
		    if(move_costCenterID <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Cost Center.");
				move_to_costCenterField.setValue(null);			
	        	return;
			}
		    if(move_functionID <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Function.");
				move_to_costCenterField.setValue(null);			
	        	return;
			}
		    if(move_departmentID <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Department.");
				move_to_costCenterField.setValue(null);			
	        	return;
			}

		    if(move_qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please Enter Qty.");
				move_to_costCenterField.setValue(null);			
	        	return;
			}
		    
		    move_rate = (BigDecimal) move_rateField.getValue();
		    if(move_rate == null || move_rate.compareTo(BigDecimal.ZERO) < 0 ) {
				move_rate = BigDecimal.ZERO;
			}
		    
		    removeDuplicateMoveLine(move_costCenterID, move_functionID, move_departmentID, move_productID, move_to_costCenterID);
		    
		    Vector l = new Vector();
		    
		    l.add(move_periodID);      //0
		    l.add(move_costCenterID);  //1
		    l.add(move_functionID);    //2
		    l.add(move_departmentID);  //3
		    l.add(move_productID);     //4
		    l.add(move_qty);           //5
		    l.add(move_rate);           //6
		    l.add(move_to_costCenterID);//7
		    l.add(move_descriptionField.getValue());//8
		    
		    move_List.add(l);
		    
		    addLineForMove();
		}
		else if (source == move_functionField) {
//			p_functionID = 0;
		    Listitem item = move_functionField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            move_functionID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	move_functionID = (Integer) value;
		        }
		    }
		    
		    move_departmentField.removeAllItems();
		    move_departmentField.setValue(null);
		    if(move_functionID > 0) {
		    	KeyNamePair[] departmentFieldKeyNamePair = getDepartment(move_functionID);
				for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
					move_departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
				}
		    }
		}
		else if (source == move_departmentField) {
			move_departmentID = 0;
		    Listitem item = move_departmentField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            move_departmentID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	move_departmentID = (Integer) value;
		        }
		    }
		}
		else if (source == impMoveInfoBtn) {

	        if (e instanceof UploadEvent) {
	            UploadEvent uploadEvent = (UploadEvent) e;
	            Media media = uploadEvent.getMedia();         
	            if (media != null) {

	                if(media.getFormat().equals("csv")) {
	                	importMoveCSVFile(media);
	                }else {
	                	FDialog.error(m_WindowNo, form, "Error", " Please select 'csv' File");
	                	return;
	                }
	            } else {
	                FDialog.error(m_WindowNo, form, "Error", "No file selected");
	            }
	        }
	    }
		//=========== Sales
		else if(source == sales_periodField) {
			Listitem item = sales_periodField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            sales_periodID = knp.getKey();		            
		        } else if (value instanceof Integer) {
		        	sales_periodID = (Integer) value;
		        }
		    }
		    if(sales_periodID > 0 && sales_costCenterID > 0) {
		    	getSalesDetailsLineData();
		    }
		}
		else if(source == sales_costCenterField) {
			sales_costCenterID = 0;
		    Listitem item = sales_costCenterField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            sales_costCenterID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	sales_costCenterID = (Integer) value;
		        }
		    }	
		    if(sales_periodID > 0 && sales_costCenterID > 0) {
		    	getSalesDetailsLineData();
		    }
		}
		else if (source == sales_functionField) {
//			sales_functionID = 0;
		    Listitem item = sales_functionField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            sales_functionID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	sales_functionID = (Integer) value;
		        }
		    }
		    
		    sales_departmentField.removeAllItems();
		    sales_departmentField.setValue(null);
		    if(sales_functionID > 0) {
		    	KeyNamePair[] departmentFieldKeyNamePair = getDepartment(sales_functionID);
				for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
					sales_departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
				}
		    }
		}
		else if (source == sales_departmentField) {
			sales_departmentID = 0;
		    Listitem item = sales_departmentField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            sales_departmentID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	sales_departmentID = (Integer) value;
		        }
		    }
		}
		else if (source == sales_bpartnerField) {
			sales_bpartnerID = 0;
		    Listitem item = sales_bpartnerField.getSelectedItem();
		    if (item != null) {
		        Object value = item.getValue();
		        if (value instanceof KeyNamePair) {
		            KeyNamePair knp = (KeyNamePair) value;
		            sales_bpartnerID = knp.getKey();
		        } else if (value instanceof Integer) {
		        	sales_bpartnerID = (Integer) value;
		        }
		    }
		}
		else if (source == impSalesInfoBtn) {

	        if (e instanceof UploadEvent) {
	            UploadEvent uploadEvent = (UploadEvent) e;
	            Media media = uploadEvent.getMedia();         
	            if (media != null) {

	                if(media.getFormat().equals("csv")) {
	                	importSalesCSVFile(media);
	                }else {
	                	FDialog.error(m_WindowNo, form, "Error", " Please select 'csv' File");
	                	return;
	                }
	            } else {
	                FDialog.error(m_WindowNo, form, "Error", "No file selected");
	            }
	        }
	    }
		
		else if(source == deleteAllSalesInfoBtn) {
			
			try {
				FDialog.ask(m_WindowNo, form,"Do You Want To Delete All Data?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try {
								
									deleteAllSalesData();
									
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}
		
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} 
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if(expense_line_value.size() > 0) {
				isCheckExpenseInfo();
			}else if(purchase_line_value.size() > 0) {
				isCheckPurchaseInfo();
			}else if(bom_map.size() > 0) {
				isCheckProductionInfo();
			}
			else if(move_List.size() > 0) {
				isCheckMoveInfo();
			}else if(sales_List.size() > 0) {
				isCheckSalesInfo();
			}
			else {
				FDialog.info(m_WindowNo, form, "Message","No Data found.");				
	            return;
			}
		}
		else if (source instanceof Button)
		{
			
//			isCheck();
			
		}		
		
	}//onEvnet
	
	private void getExpenseDetailsLineData() throws Exception {// add name and id in the list
		
	    
		ArrayList expenseData = getExpenseLineData(periodID, costCenterID);
		if (expenseData == null || expenseData.isEmpty()) {
		    return;
		}
		expense_line_value_db.clear();
		expense_line_value_db.addAll(expenseData);
	    
	    expense_line_value.clear();
	    LineRows.getChildren().clear();

	    for(int i = 0; i < expense_line_value_db.size(); i++) {
	    	
	    	Vector l = (Vector) expense_line_value_db.get(i);
	    	
	    	//Cost Center (uploaded value check)
	    	int costCenterId = (int) l.get(0);	    		 
	        Object[] ccObject = getIDandNameByID("AD_Org", "Name", costCenterId);
	        costCenterId = (int) ccObject[0];
	        String actualCCName = (String) ccObject[1];	        
	        
	        //Function	 
	        int functionId = (int) l.get(1);
	        Object[] functionObj = getIDandNameByID("HR_Employee_Function", "Function", functionId);	        
	        String actualFunctionName = (String) functionObj[1];
	        
	        //Department
	        int departmentId = (int) l.get(2);
	        Object[] departmentObj = getIDandNameByID("HR_Employee_FunctionLine", "Department", departmentId);	        
	        String actualDepartmentName = (String) departmentObj[1];
	        
	        //COA
	        int coaId = (int) l.get(3);
	        Object[] coaObj = getIDandNameByID("C_ElementValue", "Name", coaId);	        
	        String actualCOAName = (String) coaObj[1];
	        
	        //Charge and Account Name
	        int chargeId = (int) l.get(4);	 
	        Object[] chargeObj = getIDandNameByID("C_Charge", "Name" , chargeId);	        
	        String actualChargeName = (String) chargeObj[1];
	        
	        String accname = "";
	        if (chargeId > 0) {
	        	Object[] accountObj = getAccountNameByChargeID(chargeId);				
	        	accname = (String) accountObj[1];
	        }
	        	        
	        BigDecimal dramount  = (BigDecimal) l.get(5);
	        BigDecimal cramount  = (BigDecimal) l.get(6);	        	    
	        	        
	        //Time Period (uploaded value check)	 
	        int periodId = (int) l.get(7);
	        String actualPeriodName = "";
	        Object[] periodObject = getIDandNameByID("C_Period", "Name", periodId);
	        periodId = (int) periodObject[0];
	        actualPeriodName = (String) periodObject[1];
	        
	        String description = (String) l.get(8);
	        String status = (String) l.get(9);
	      	        	        	               	        	        

	        Vector v = new Vector();
	        v.add(periodId);           //0
	        v.add(actualPeriodName);   //1
	        v.add(costCenterId);       //2
	        v.add(actualCCName);       //3
	        v.add(functionId);         //4
	        v.add(actualFunctionName); //5
	        v.add(departmentId);       //6
	        v.add(actualDepartmentName);//7
	        v.add(coaId);              //8
	        v.add(actualCOAName);      //9
	        v.add(chargeId);           //10
	        v.add(actualChargeName);   //11	        
	        v.add(accname);            //12
	        v.add(dramount);           //13
	        v.add(cramount);           //14
	        v.add(description);        //15
	        v.add(status);             //16(status)	        

	        expense_line_value.add(v);	        
	    }

	    // refresh grid
	    LineRows.getChildren().clear();
	    addLineForExpense();
	    
	}//getExpenseDetailsLineData
	
	private void getPurchaseDetailsLineData() throws Exception {// add name and id in the list
			    	    
	    ArrayList purchaseData = getPurchaseLineData(p_periodID, p_costCenterID);
		if (purchaseData == null || purchaseData.isEmpty()) {
		    return;
		}
		purchase_line_value_db.clear();
		purchase_line_value_db.addAll(purchaseData);
	    
	    purchase_line_value.clear();
	    LineRows.getChildren().clear();

	    for(int i = 0; i < purchaseData.size(); i++) {
	    	
	    	Vector l = (Vector) purchaseData.get(i);
	    	
	    	//Cost Center (uploaded value check)
	    	int costCenterId = (int) l.get(0);	    		 
	        Object[] ccObject = getIDandNameByID("AD_Org", "Name", costCenterId);
	        costCenterId = (int) ccObject[0];
	        String actualCCName = (String) ccObject[1];	        
	        
	        //Function	 
	        int functionId = (int) l.get(1);
	        Object[] functionObj = getIDandNameByID("HR_Employee_Function", "Function", functionId);	        
	        String actualFunctionName = (String) functionObj[1];
	        
	        //Department
	        int departmentId = (int) l.get(2);
	        Object[] departmentObj = getIDandNameByID("HR_Employee_FunctionLine", "Department", departmentId);	        
	        String actualDepartmentName = (String) departmentObj[1];
	        
	        //COA
	        int coaId = (int) l.get(3);
	        Object[] coaObj = getIDandNameByID("C_ElementValue", "Name", coaId);	        
	        String actualCOAName = (String) coaObj[1];
	        
	        //Charge and Account Name
	        int chargeId = (int) l.get(4);	 
	        Object[] chargeObj = getIDandNameByID("C_Charge", "Name" , chargeId);	        
	        String actualChargeName = (String) chargeObj[1];
	        
	        String accname = "";
	        if (chargeId > 0) {
	        	Object[] accountObj = getAccountNameByChargeID(chargeId);				
	        	accname = (String) accountObj[1];	        	
	        }
	        
	        //Product and UOM
	        int prodId = (int) l.get(5);	 
	        Object[] productObj = getIDandNameByID("M_Product", "Name", prodId);
	        String actualProdName = (String) productObj[1];
	        
	        String uomname = "";
	        Object[] uomObj = getUOMNameByProductID(prodId);
	        uomname = (String) uomObj[1];
//	        uomname = getUOMNameByProductID(prodId);	        
	        	        
	        BigDecimal qty  = (BigDecimal) l.get(6);
	        BigDecimal dramount  = (BigDecimal) l.get(7);
	        BigDecimal cramount  = (BigDecimal) l.get(8);
	        	        
	        //Time Period (uploaded value check)	 
	        int periodId = (int) l.get(9);
	        String actualPeriodName = "";
	        Object[] periodObject = getIDandNameByID("C_Period", "Name", periodId);
	        periodId = (int) periodObject[0];
	        actualPeriodName = (String) periodObject[1];	
	        
	        String description = (String) l.get(10);
	        String status = (String) l.get(11);
	      	        	        	               	        	        
	        Vector v = new Vector();
	        
	        v.add(periodId);          //0
	        v.add(actualPeriodName);  //1
	        v.add(costCenterId);      //2
	        v.add(actualCCName);      //3
	        v.add(functionId);        //4
	        v.add(actualFunctionName);//5
	        v.add(departmentId);      //6
	        v.add(actualDepartmentName);//7
	        v.add(coaId);               //8
	        v.add(actualCOAName);       //9
	        v.add(chargeId);          //10
	        v.add(actualChargeName);  //11
	        v.add(accname);           //12
	        v.add(prodId);            //13
	        v.add(actualProdName);    //14
	        v.add(uomname);           //15
	        v.add(qty);               //16
	        v.add(dramount);          //17	
	        v.add(cramount);          //18
	        v.add(description);       //19
	        v.add(BigDecimal.ZERO);   //20
	        v.add(status);            //21

	        purchase_line_value.add(v);	        
	    }
	    // refresh grid
	    LineRows.getChildren().clear();
	    addLineForPurchase();
	    
	}//getPurchaseDetailsLineData
	
	private void getProductionDetailsLineData() throws Exception {
		
		getProductionHeadData(prod_costCenterID, prod_productID);// mainProduct_List and old_production_head_id
		if (old_production_head_id == null || old_production_head_id.isEmpty()) {
		    return;
		}
//		old_production_head_id
		for(int i = 0; i < old_production_head_id.size(); i++) {
			int head_id = (int) old_production_head_id.get(i);
			ArrayList temp_bom_list = getProductionLineData(head_id);
			
			if (temp_bom_list == null || temp_bom_list.isEmpty()) {
			    return;
			}
			
			int bomQty = temp_bom_list.size();
			Vector head = (Vector) mainProduct_List.get(i);
			int m_priduct_id = (int)head.get(4);
			
			head.set(7, bomQty);
			mainProduct_List.set(i, head);
			
			ArrayList new_list = new ArrayList();
			for(int m = 0; m < temp_bom_list.size(); m++) {
				
				Vector tempbomLine = (Vector) temp_bom_list.get(m);
				
				int pp_bom_id = (int) tempbomLine.get(0);
				BigDecimal qty = (BigDecimal) tempbomLine.get(1);
				BigDecimal dramount = (BigDecimal) tempbomLine.get(2);
				BigDecimal cramount = (BigDecimal) tempbomLine.get(3);
				int budgetLine_id = (int) tempbomLine.get(4);
				
				Vector bomLine = new Vector();
				
				bomLine.add(pp_bom_id);
				
				Object[] valueNameObj = getValueAndName(m_priduct_id, pp_bom_id);
				String value = (String) valueNameObj[0];
				String name = (String) valueNameObj[1];
				String componentType = (String) valueNameObj[1];
				
				bomLine.add(value);
				bomLine.add(name);
				bomLine.add(componentType);
				bomLine.add(qty);
				bomLine.add(dramount);
				bomLine.add(cramount);
				
				old_production_line_id.add(budgetLine_id);
				new_list.add(bomLine);
								
			}
			bom_map.put(m_priduct_id, new_list);
		}

	    // refresh grid
	    LineRows.getChildren().clear();
	    addLineForProduction();
	    
	}//getProductionDetailsLineData
	
	private void getMoveDetailsLineData() throws Exception {
				
		old_move_data_id.clear();

		ArrayList purchaseData = new ArrayList();
		String sql = " SELECT AD_Org_ID, HR_Employee_Function_ID, User1_ID,"
				+ " M_Product_ID, Qty, toCostCenter_ID, Description, C_Period_ID, T_Budget_ID "
				+ " FROM T_Budget where toCostCenter_ID is not null and AD_Org_ID = ? and M_Product_ID=? "
				+ " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, move_costCenterID);
			pstmt.setInt(2, move_productID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
	            Vector line = new Vector();

	            line.add(rs.getInt("C_Period_ID"));            //0
	            line.add(rs.getInt("AD_Org_ID"));              //1
	            line.add(rs.getInt("HR_Employee_Function_ID"));//2
	            line.add(rs.getInt(3));                        //3
	            line.add(rs.getInt(4));                        //4
	            line.add(rs.getBigDecimal("Qty"));             //5
	            line.add(BigDecimal.ZERO);                     //6
	            line.add(rs.getInt("toCostCenter_ID"));        //7
	            line.add(rs.getString("Description"));         //8
       
	            old_move_data_id.add(rs.getInt("T_Budget_ID"));
	            
	            move_List.add(line);
	        }
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		addLineForMove();
	    
	}//getMoveDetailsLineData
	
	private void getSalesDetailsLineData() throws Exception {
		
		old_sales_data_id.clear();

		ArrayList purchaseData = new ArrayList();
		String sql = 
		        "SELECT AD_Org_ID, HR_Employee_Function_ID, User1_ID, " +
		        "M_Product_ID, Qty, rate, c_bpartner_id, amountdr, amountcr, revenueRate, Description, C_Period_ID, T_Budget_ID " +
		        "FROM T_Budget " +
		        "WHERE status IN ('IP') AND c_bpartner_id IS NOT NULL " +
		        "AND c_bpartner_id <> 0 " +
		        "AND AD_Org_ID = ? " +
		        "AND C_Period_ID = ?";

		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, sales_costCenterID);
			pstmt.setInt(2, sales_periodID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
	            Vector line = new Vector();

	            line.add(rs.getInt("C_Period_ID"));            //0
	            
	            line.add(rs.getInt("AD_Org_ID"));              //1
	            int costCenerId = rs.getInt("AD_Org_ID");
	            
	            line.add(rs.getInt("HR_Employee_Function_ID"));//2
	            line.add(rs.getInt(3));                        //3
	            line.add(rs.getInt(4));                        //4
	            int productId = rs.getInt(4);
	            
	            line.add(rs.getBigDecimal("Qty"));             //5
	            line.add(rs.getBigDecimal("rate"));            //6
	            line.add(rs.getInt("c_bpartner_id"));          //7
	            line.add(rs.getBigDecimal("amountdr"));        //8
	            line.add(rs.getBigDecimal("amountcr"));        //9
	            line.add(rs.getBigDecimal("revenueRate"));     //10
	            
	            line.add(rs.getString("Description"));         //11
       
	            old_sales_data_id.add(rs.getInt("T_Budget_ID"));
	            
	            sales_List.add(line);
	        }
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		addLineForSales();
	    
	}//getSalesDetailsLineData
	
	private Object[] getValueAndName(int p_id, int pp_bom_id) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String value = "";
		String name = "";
		String componentType = "";
		String sql = "SELECT "
		        + "    pob.Value, "
		        + "    pob.Name, "
		        + "    pbl.ComponentType "
		        + "FROM PP_Product_BOM pob "
		        + "JOIN PP_Product_BOMLine pbl "
		        + "    ON pob.PP_Product_BOM_ID = pbl.PP_Product_BOM_ID "
		        + "WHERE pob.M_Product_ID = ? "
		        + "AND pob.PP_Product_BOM_ID = ? "
		        + "AND pob.IsActive = 'Y' "
		        + "AND pbl.IsActive = 'Y'";

	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	    	pstmt = DB.prepareStatement(sql, null);
	    	pstmt.setInt(1, p_id);
			pstmt.setInt(2, pp_bom_id);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				value = rs.getString(1);
				name = rs.getString(2);
				componentType = rs.getString(3);				
			}else {
				p_accountNameLabel.setValue("");
			}
	    }catch(Exception e) {
	    	log.log(Level.SEVERE, sql, e);
			
	    }finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	    return new Object[] {value, name, componentType};
	}
	
	//get id and name when user import file
	private Object[] getIDandNameByName(String table, String column, String value) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int id = 0;
		String name = "";
	    String sql = "SELECT " + table + "_ID," + column + " FROM " + table + " WHERE isActive='Y' AND AD_Client_ID = ?"
	    		+ " AND LOWER(" + column + ") = LOWER(?) ";
	    
	    if(table.equals("C_Charge")) {
			sql = "SELECT " + table + "_ID," + column + " FROM " + table + " WHERE AD_Client_ID = ?"
		    		+ " AND LOWER(" + column + ") = LOWER(?) ";
		}
	    
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	    	pstmt = DB.prepareStatement(sql, null);
	    	pstmt.setInt(1, AD_Client_ID);
			pstmt.setString(2, value);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				id = rs.getInt(1);
				name = rs.getString(2);					

			}else {
				p_accountNameLabel.setValue("");
			}
	    }catch(Exception e) {
	    	log.log(Level.SEVERE, sql, e);
			
	    }finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	    return new Object[] {id, name};
	}
	
	////get id and name when user select
	private Object[] getIDandNameByID(String table, String column, int ID) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int id = 0;
		String name = "";
	    String sql = "SELECT " + table + "_ID," + column + " FROM " + table + " WHERE isActive='Y' AND AD_Client_ID = ?"
		          + " AND " + table + "_ID = ?";
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	    	pstmt = DB.prepareStatement(sql, null);
	    	pstmt.setInt(1, AD_Client_ID);
			pstmt.setInt(2, ID);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				id = rs.getInt(1);
				name = rs.getString(2);

			}else {
				p_accountNameLabel.setValue("Name not Found");
			}
	    }catch(Exception e) {
	    	log.log(Level.SEVERE, sql, e);
			
	    }finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	    return new Object[] {id, name};
	}
	
	private void importPurchaseCSVFile(Media media) throws Exception {
		
	    purchase_line_value.clear();

	    BufferedReader reader = new BufferedReader(new InputStreamReader(media.getStreamData()));

	    String line;
	    boolean header = true;
	    
	    int rowNo = 0;
	    while ((line = reader.readLine()) != null) {	    	
	        if (header) {	 
	            header = false;
	            continue;
	        }
	        rowNo++;
	        //String[] cols = line.split(",");
	        String[] cols = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
	        
	        if (cols.length < 12) {
	        	FDialog.error(m_WindowNo, form, "Error","Row " + rowNo + ": Invalid column count: expected 13 columns!");				
	            continue;
	        }
	        
	        //Time period (uploaded value check)
	        String periodname   = cols[0].trim();	 
	        Object[] periodObj = getIDandNameByName("C_Period", "Name", periodname);
	        int p_periodID = (int) periodObj[0];
	        String actualPeriodName = (String) periodObj[1];
	        
	        if (p_periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + periodname + "' Period is not found.");				
	            continue;
	        }
	        
	        //Cost Center (uploaded value check)
	        String ccname   = cols[1].trim();	 
	        Object[] ccObj = getIDandNameByName("AD_Org", "Name", ccname);
	        int p_costCenterID = (int) ccObj[0];
	        String actualCCName = (String) ccObj[1];
	        
	        if (p_costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + ccname + "' Cost Center is not found.");				
	            continue;
	        }
	        
	        //Function
	        String fname    = cols[2].trim();	 
	        Object[] functionObj = getIDandNameByName("HR_Employee_Function" , "Function", fname);
	        int p_functionID = (int) functionObj[0];
	        String actualFunctionName = (String) functionObj[1];
	        if (p_functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + fname + "' Function is not found.");				
	            continue;
	        }
	        
	        //Department
	        String departmentname    = cols[3].trim();	 
	        Object[] departmentObj = getIDandNameByName("HR_Employee_FunctionLine" , "Department", departmentname);
	        int p_departmentID = (int) departmentObj[0];
	        String actualDepartmentName = (String) departmentObj[1];
	        if (p_departmentID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + departmentname + "' Department is not found.");				
	            continue;
	        }
	        
	        //COA
	        String coacode = cols[4].trim();	
	        int p_coaID = 0;
	        String actualCOACode = "";
	        if(!coacode.isEmpty()) {
	        	Object[] coaObj = getIDandNameByName("c_elementvalue" , "Value", coacode);
		        p_coaID = (int) coaObj[0];
		        actualCOACode = (String) coaObj[1];
		        if (p_coaID <= 0) {
		        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + coacode + "' COA is not found.");				
		            continue;
		        }
	        }
	        
	        
	        //Charge and Account Name
	        String cname    = cols[5].trim();
	        int p_chargeID = 0;
	        String actualChargeName = "";
	        String accname = "";
	        if(!cname.isEmpty()) {
	        	Object[] chargeObj = getIDandNameByName("C_Charge", "Name", cname);
		        p_chargeID = (int) chargeObj[0];
		        actualChargeName = (String) chargeObj[1];
		        if (p_chargeID <= 0) {
		        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + cname + "' Charge is not found.");				
		            continue;
		        }else {
		        	Object[] accountObj = getAccountNameByChargeID(p_chargeID);				
		        	accname = (String) accountObj[1];
//		        	accname = getAccountNameByChargeID(p_chargeID);
		        }
	        }
	        
	      //Product and UOM
	        String productCode = "";

	        if (cols[6] != null && !cols[6].trim().isEmpty()) {
	            productCode = cols[6].trim();
	        }
	        Object[] productObj = getIDandNameByName("M_Product", "Value", productCode);
	        int p_productID = (int) productObj[0];
	        String actualProdName = (String) productObj[1];
	        String uomname = "";
	        if (p_productID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + productCode + "' product is not found.");				
	            continue;
	        }
	        else {
	        	Object[] uomObj = getUOMNameByProductID(p_productID);
		        uomname = (String) uomObj[1];
	        }
	        	        
	        String prodname = cols[7].trim();	
	        
	        BigDecimal qty = null;
	        BigDecimal rate = null;
	        BigDecimal dramt = null;
	        BigDecimal cramt = null;
	        
	        String des = "";
	        
	        if(!actualProdName.equals("Retained Earning")) {
		        
		        try {
	        	    qty = new BigDecimal(cols[8].trim());
	        	    rate = new BigDecimal(cols[9].trim());
//	        	 // 1. Get the allowed decimal places for this product
//	        	    int precision = MUOM.getPrecision(Env.getCtx(), p_productID);
//
//	        	    // 2. Adjust your imported rate/qty to match that precision
//	        	    // Use HALF_UP to round properly (e.g., 10.555 becomes 10.56 if precision is 2)
//	        	    qty = qty.setScale(precision, RoundingMode.HALF_UP);
//	        	    rate = rate.setScale(precision, RoundingMode.HALF_UP);
	        	} catch (Exception e) {
	        	    FDialog.error(m_WindowNo, form, "Error",
	        	        "Row NO:" + rowNo + " Invalid Quantity or Rate format" + "<br><font color=red> @ERROR@ <br>" + e +"</font>"+"\n");
	        	    continue;
	        	}		        

		        try {
		        	dramt = new BigDecimal(cols[10].trim());
		        	cramt = new BigDecimal(cols[11].trim());
	        	} catch (Exception e) {
	        	    FDialog.error(m_WindowNo, form, "Error",
	        	        "Row NO:" + rowNo + " Invalid Amount format" + "<br><font color=red> @ERROR@ <br>" + e +"</font>"+"\n");
	        	    continue;
	        	}
	        }else {
	        	qty  = new BigDecimal(0);
		        rate  = new BigDecimal(0);
		        
		        dramt = new BigDecimal(0);	
		        try {
		        	cramt = new BigDecimal(cols[11].trim());
	        	} catch (Exception e) {
	        	    FDialog.error(m_WindowNo, form, "Error",
	        	        "Row NO:" + rowNo + " Invalid Amount format" + "<br><font color=red> @ERROR@ <br>" + e +"</font>"+"\n");	        	  
	        	}
		        
		        if(cols.length == 13) {
		        	des = (String) cols[12].trim();
		        }
		        
		        break;
	        }	        	        		        	
	        	        
	        if(cols.length == 13) {
	        	des = (String) cols[12].trim();
	        }
	        
	        Vector v = new Vector();
	        v.add(p_periodID);       //0
	        v.add(actualPeriodName); //1
	        v.add(p_costCenterID);   //2
	        v.add(actualCCName);     //3
	        v.add(p_functionID);     //4
	        v.add(actualFunctionName);//5
	        v.add(p_departmentID);    //6
	        v.add(actualDepartmentName);//7
	        v.add(p_coaID);             //8
	        v.add(actualCOACode);       //9
	        v.add(p_chargeID);          //10
	        v.add(actualChargeName);    //11
	        v.add(accname);             //12
	        v.add(p_productID);         //13
	        v.add(prodname);            //14
	        v.add(uomname);             //15
	        v.add(qty);                 //16
	        v.add(dramt);               //17  
	        v.add(cramt);               //18
	        v.add(des);                 //19
	        v.add(rate);                //20
	        v.add("");                  //21 (status)

	        purchase_line_value.add(v);
	        
	    }

	    reader.close();

	    // refresh grid
	    LineRows.getChildren().clear();
	    addLineForPurchase();
	    
	}//importPurchaseCSVFile
	
	private void importExpenseCSVFile(Media media) throws Exception {
		
	    expense_line_value.clear();

	    BufferedReader reader = new BufferedReader(new InputStreamReader(media.getStreamData()));

	    String line;
	    boolean header = true;
	    
	    int rowNo = 0;
	    while ((line = reader.readLine()) != null) {	    	
	        if (header) {	 
	            header = false;
	            continue;
	        }
	        rowNo++;
	        String[] cols = line.split(",");
	        
	        if (cols.length < 8) {
	        	FDialog.error(m_WindowNo, form, "Error","Row " + rowNo + ": Invalid column count: expected 9 columns!");				
	            continue;
	        }
	        
	        //Time Period (uploaded value check)
	        String periodname   = cols[0].trim();	 
	        int periodID = 0;
	        String actualPeriodName = "";
	        Object[] periodObject = getIDandNameByName("C_Period", "Name", periodname);
	        periodID = (int) periodObject[0];
	        actualPeriodName = (String) periodObject[1];
	       
	        if (periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + periodname + "' Period is not found.");				
	            continue;
	        }
	        
	        //Cost Center (uploaded value check)
	        String ccname   = cols[1].trim();	 
	        int costCenterID = 0;
	        String actualCCName = "";
	        Object[] ccObject = getIDandNameByName("AD_Org", "Name", ccname);
	        costCenterID = (int) ccObject[0];
	        actualCCName = (String) ccObject[1];
	        if (costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + ccname + "' Cost Center is not found.");				
	            continue;
	        }
	        
	        //Function
	        String fname    = cols[2].trim();	 
	        Object[] functionObj = getIDandNameByName("HR_Employee_Function", "Function", fname);
	        int functionID = (int) functionObj[0];
	        String actualFunctionName = (String) functionObj[1];
	        if (functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + fname + "' Function is not found.");				
	            continue;
	        }
	        
	        //Department
	        String departmentname    = cols[3].trim();	 
	        Object[] departmentObj = getIDandNameByName("HR_Employee_FunctionLine", "Department", departmentname);
	        int departmentId = (int) departmentObj[0];
	        String actualDepartmentName = (String) departmentObj[1];	       
	        if (departmentId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + departmentname + "' Department is not found.");				
	            continue;
	        }

	        //COA
	        String coacode    = cols[4].trim();	
	        int coaId = 0;
	        String actualCOACode = "";
	        if(!coacode.isEmpty()) {
	        	Object[] coaObj = getIDandNameByName("c_elementvalue", "Value" , coacode);
		        coaId = (int) coaObj[0];
		        actualCOACode = (String) coaObj[1];

		        if (coaId <= 0) {
		        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + coacode + "' COA is not found.");				
		            continue;
		        }
	        }
	        
	        
	        //Charge and Account Name
	        String cname    = cols[5].trim();
	        int chargeId = 0;
	        String actualChargeName = "";
	        String accname = "";
	        if(!cname.isEmpty()) {
	        	Object[] chargeObj = getIDandNameByName("C_Charge", "Name" , cname);
		        chargeId = (int) chargeObj[0];
		        actualChargeName = (String) chargeObj[1];
		        accname = "";
		        if (chargeId <= 0) {
		        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + cname + "' Charge is not found.");				
		            continue;
		        }else {
		        	Object[] accountObj = getAccountNameByChargeID(chargeId);				
		        	accname = (String) accountObj[1];
		        }
	        }
	        	 	        	        	        
	        BigDecimal dramount  = new BigDecimal(cols[6].trim());
	        BigDecimal cramount  = new BigDecimal(cols[7].trim());
	        String des = "";
	        if(cols.length == 9) {
	        	des = (String) cols[8].trim();
	        }


	        Vector v = new Vector();
	        v.add(periodID);           //0
	        v.add(actualPeriodName);   //1
	        v.add(costCenterID);       //2
	        v.add(actualCCName);       //3
	        v.add(functionID);         //4
	        v.add(actualFunctionName); //5
	        v.add(departmentId);       //6
	        v.add(actualDepartmentName);//7
	        v.add(coaId);               //8
	        v.add(actualCOACode);       //9
	        v.add(chargeId);            //10
	        v.add(actualChargeName);    //11	        
	        v.add(accname);             //12
	        v.add(dramount);            //13
	        v.add(cramount);            //14
	        v.add(des);                 //15 (Description)
	        v.add("");                  //16(status)


	        expense_line_value.add(v);
	        
	    }

	    reader.close();

	    // refresh grid
	    LineRows.getChildren().clear();
	    addLineForExpense();
	    
	}//importExpenseCSVFile
	
	private void importProductionCSVFile(Media media) throws Exception {

		mainProduct_List.clear();
	    bom_List.clear();
	    bom_map.clear();
	    

	    BufferedReader reader = new BufferedReader(new InputStreamReader(media.getStreamData()));

	    String line;
	    boolean header = true;
	    
	    int rowNo = 0;
	    int preCostCenterId = 0;
	    int preMainProductId = 0;
	    ArrayList bomList = new ArrayList();
	    int numberOfmainProduct = -1;
	    int bomSize = 0;
	    while ((line = reader.readLine()) != null) {	    	
	        if (header) {	 
	            header = false;
	            continue;
	        }
	        
	        rowNo++;
	        String[] cols = line.split(",");
	        
	        if (cols.length != 14) {
	        	FDialog.error(m_WindowNo, form, "Error","Row " + rowNo + ": Invalid column count: expected 14 columns");				
	            continue;
	        }	        
	        
	         //Period (uploaded value check)
	        String periodname   = cols[0].trim();	 
	        int periodID = 0;
	        String actualPeriodName = "";
	        Object[] periodObject = getIDandNameByName("C_Period", "Name", periodname);
	        periodID = (int) periodObject[0];
	        actualPeriodName = (String) periodObject[1];
	        if (periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + periodname + "' Period is not found.");				
	            continue;
	        }
	        
	        //Cost Center (uploaded value check)
	        String ccname   = cols[1].trim();	 
	        int costCenterID = 0;
	        String actualCCName = "";
	        Object[] ccObject = getIDandNameByName("AD_Org", "Name", ccname);
	        costCenterID = (int) ccObject[0];
	        actualCCName = (String) ccObject[1];
	        if (costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + ccname + "' Cost Center is not found.");				
	            continue;
	        }
	        
	        //Function
	        String fname    = cols[2].trim();	 
	        Object[] functionObj = getIDandNameByName("HR_Employee_Function", "Function", fname);
	        int functionID = (int) functionObj[0];
	        String actualFunctionName = (String) functionObj[1];
	        if (functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + fname + "' Function is not found.");				
	            continue;
	        }
	        
	        //Department
	        String departmentname    = cols[3].trim();	 
	        Object[] departmentObj = getIDandNameByName("HR_Employee_FunctionLine", "Department", departmentname);
	        int departmentId = (int) departmentObj[0];
	        String actualDepartmentName = (String) departmentObj[1];	       
	        if (departmentId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + departmentname + "' Department is not found.");				
	            continue;
	        }
        
//	        //Product Code
	        String productCode    = cols[4].trim();	 
	        Object[] productObj = getIDandNameByName("M_Product", "Value", productCode);
	        int productId = (int) productObj[0];
	        String actualProductName = (String) productObj[1];	
	        BigDecimal rate = Env.ZERO;
	        if (productId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + productCode + "' Product is not found.");				
	            continue;
	        }else {
	        	boolean is_bom = isBOM(productId);
				if(!is_bom) {
					FDialog.warn(m_WindowNo, form, "Message", " '" + productId + "' This is not BOM product.");
					prod_qtyField.setValue(null);			
					continue;
				}
	        }
	        
	        BigDecimal dramount  = new BigDecimal(cols[6].trim());	 	        	        	        	        
	        BigDecimal qty  = new BigDecimal(cols[7].trim()); 
        
//	        //To Cost Center (uploaded value check)
	        String ppProductCode   = cols[8].trim();	 
	        int ppProductId = 0;
	        Object[] ppProductObject = getIDandNameByName("M_Product", "Value", ppProductCode);
	        ppProductId = (int) ppProductObject[0];
	        if (ppProductId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + ppProductCode + "' Product is not found.");				
	            continue;
	        }
	        
	        String ppProductName   = cols[9].trim();
	        String componentType   = cols[10].trim();
	        
	        BigDecimal ppqty  = new BigDecimal(cols[11].trim()); 
	        BigDecimal ppdramount  = new BigDecimal(cols[12].trim()); 
	        BigDecimal ppcramount  = new BigDecimal(cols[13].trim()); 
	        

	        if(preCostCenterId != costCenterID) {
	        	numberOfmainProduct = numberOfmainProduct + 1;
	        	bomSize = 1;
	        	Vector mainProductLine = new Vector();
				
	        	mainProductLine.add(periodID);    //0
				mainProductLine.add(costCenterID);//1
				mainProductLine.add(functionID);  //2
				mainProductLine.add(departmentId);//3
				mainProductLine.add(productId);   //4
				mainProductLine.add(dramount);    //5
				mainProductLine.add(qty);         //6
				mainProductLine.add(bomSize);     //7

		        mainProduct_List.add(mainProductLine);
	        }else {
	        	bomSize = bomSize + 1;
	        	Vector mainProductLine = (Vector) mainProduct_List.get(numberOfmainProduct);
	        	mainProductLine.set(7, bomSize);
	        	mainProduct_List.set(numberOfmainProduct, mainProductLine);
	        }
	        if(preMainProductId > 0) {
	        	if(preMainProductId != productId) {
	        		bom_map.put(preMainProductId, bomList);
	        		bomList.clear();
	        	}
	        }
	        
	        Vector bomLine = new Vector();
	        bomLine.add(ppProductId);
	        bomLine.add(ppProductCode);
	        bomLine.add(ppProductName);
	        bomLine.add(componentType);
	        bomLine.add(ppqty);
	        bomLine.add(ppdramount);
	        bomLine.add(ppcramount);
	        bomList.add(bomLine);
	        bom_List.add(bomLine);
	        
	        preCostCenterId = costCenterID;
	        preMainProductId = productId;
	        
	    }

	    bom_map.put(preMainProductId, bomList);
	    
	    reader.close();
	    
	    // refresh grid
	    LineRows.getChildren().clear();
	    addLineForProduction();
	    
	}//importProductionCSVFile
	
	private void importMoveCSVFile(Media media) throws Exception {
		
	    move_List.clear();

	    BufferedReader reader = new BufferedReader(new InputStreamReader(media.getStreamData()));

	    String line;
	    boolean header = true;
	    
	    int rowNo = 0;
	    while ((line = reader.readLine()) != null) {	    	
	        if (header) {	 
	            header = false;
	            continue;
	        }
	        rowNo++;
	        String[] cols = line.split(",");
	        
	        if (cols.length != 8) {
	        	FDialog.error(m_WindowNo, form, "Error","Row " + rowNo + ": Invalid column count: expected 8 columns");				
	            continue;
	        }	        
	        
	        //Period (uploaded value check)
	        String periodname   = cols[0].trim();	 
	        int periodID = 0;
	        String actualPeriodName = "";
	        Object[] periodObject = getIDandNameByName("C_Period", "Name", periodname);
	        periodID = (int) periodObject[0];
	        actualPeriodName = (String) periodObject[1];
	        if (periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + periodname + "' Period is not found.");				
	            continue;
	        }
	        
	        
	        //Cost Center (uploaded value check)
	        String ccname   = cols[1].trim();	 
	        int costCenterID = 0;
	        String actualCCName = "";
	        Object[] ccObject = getIDandNameByName("AD_Org", "Name", ccname);
	        costCenterID = (int) ccObject[0];
	        actualCCName = (String) ccObject[1];
	        if (costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + ccname + "' Cost Center is not found.");				
	            continue;
	        }
	        
	        //Function
	        String fname    = cols[2].trim();	 
	        Object[] functionObj = getIDandNameByName("HR_Employee_Function", "Function", fname);
	        int functionID = (int) functionObj[0];
	        String actualFunctionName = (String) functionObj[1];
	        if (functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + fname + "' Function is not found.");				
	            continue;
	        }
	        
	        //Department
	        String departmentname    = cols[3].trim();	 
	        Object[] departmentObj = getIDandNameByName("HR_Employee_FunctionLine", "Department", departmentname);
	        int departmentId = (int) departmentObj[0];
	        String actualDepartmentName = (String) departmentObj[1];	       
	        if (departmentId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + departmentname + "' Department is not found.");				
	            continue;
	        }
	        
	        //Product Code
	        String productCode    = cols[4].trim();	 
	        Object[] productObj = getIDandNameByName("M_Product", "Value", productCode);
	        int productId = (int) productObj[0];
	        String actualProductName = (String) productObj[1];	
	        BigDecimal rate = Env.ZERO;
	        if (productId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + productCode + "' Department is not found.");				
	            continue;
	        }else {
	        	rate = getRateByProductID(productId, costCenterID);
	        }
	        
	        
	        String productName    = cols[5].trim();	
	        	 	        	        	        	        
	        BigDecimal qty  = new BigDecimal(cols[6].trim());
	        
	        //To Cost Center (uploaded value check)
	        String toccname   = cols[7].trim();	 
	        int tocostCenterID = 0;
	        String toactualCCName = "";
	        Object[] toccObject = getIDandNameByName("AD_Org", "Name", toccname);
	        tocostCenterID = (int) toccObject[0];
	        toactualCCName = (String) toccObject[1];
	        if (tocostCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + toccname + "' Cost Center is not found.");				
	            continue;
	        }


	        Vector v = new Vector();
	        
	        v.add(periodID);     //0
	        v.add(costCenterID); //1
	        v.add(functionID);   //2
	        v.add(departmentId); //3
	        v.add(productId);    //4
	        v.add(qty);          //5
	        v.add(rate);         //6
	        v.add(tocostCenterID);//7
	        v.add("");           //8 (Description)

	        move_List.add(v);
	        
	    }

	    reader.close();

	    // refresh grid
	    LineRows.getChildren().clear();
	    addLineForMove();
	    
	}//importMoveCSVFile
	
	private void importSalesCSVFile(Media media) throws Exception {
		
	    sales_List.clear();

	    BufferedReader reader = new BufferedReader(new InputStreamReader(media.getStreamData()));

	    String line;
	    boolean header = true;
	    
	    int rowNo = 0;
	    while ((line = reader.readLine()) != null) {	    	
	        if (header) {	 
	            header = false;
	            continue;
	        }
	        rowNo++;
	        //String[] cols = line.split(",");
	        String[] cols = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
	        
	        if (cols.length != 12) {
	        	FDialog.error(m_WindowNo, form, "Error","Row " + rowNo + ": Invalid column count: expected 12 columns");				
	            continue;
	        }	        
	        
	        //Period (uploaded value check)
	        String periodname   = cols[0].trim();	 
	        int periodID = 0;
	        String actualPeriodName = "";
	        Object[] periodObject = getIDandNameByName("C_Period", "Name", periodname);
	        periodID = (int) periodObject[0];
	        actualPeriodName = (String) periodObject[1];
	        if (periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + periodname + "' Period is not found.");				
	            continue;
	        }
	        
	         //BPartner Code
	        String bpartnerCode    = cols[1].trim();	 
	        Object[] bpartnerObj = getIDandNameByName("C_BPartner", "Value", bpartnerCode);
	        int bpartnerId = (int) bpartnerObj[0];
	        String actualBPName = (String) bpartnerObj[1];	
	        if (bpartnerId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + bpartnerCode + "' BPartner is not found.");				
	            continue;
	        }
	        
	        //Cost Center (uploaded value check)
	        String ccname   = cols[2].trim();	 
	        int costCenterID = 0;
	        String actualCCName = "";
	        Object[] ccObject = getIDandNameByName("AD_Org", "Name", ccname);
	        costCenterID = (int) ccObject[0];
	        actualCCName = (String) ccObject[1];
	        if (costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + ccname + "' Cost Center is not found.");				
	            continue;
	        }
	        
	        //Function
	        String fname    = cols[3].trim();	 
	        Object[] functionObj = getIDandNameByName("HR_Employee_Function", "Function", fname);
	        int functionID = (int) functionObj[0];
	        String actualFunctionName = (String) functionObj[1];
	        if (functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + fname + "' Function is not found.");				
	            continue;
	        }
	        
	        //Department
	        String departmentname    = cols[4].trim();	 
	        Object[] departmentObj = getIDandNameByName("HR_Employee_FunctionLine", "Department", departmentname);
	        int departmentId = (int) departmentObj[0];
	        String actualDepartmentName = (String) departmentObj[1];	       
	        if (departmentId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + departmentname + "' Department is not found.");				
	            continue;
	        }
	        
	        //Product Code
	        String productCode    = cols[5].trim();	 
	        Object[] productObj = getIDandNameByName("M_Product", "Value", productCode);
	        int productId = (int) productObj[0];
	        String actualProductName = (String) productObj[1];		        
	        if (productId <= 0) {
	        	FDialog.error(m_WindowNo, form, "Error","Row NO:" + rowNo + " '" + productCode + "' Product is not found.");				
	            continue;
	        }
	        
	        //BigDecimal price = getRateByProductID(productId, costCenterID);

	        BigDecimal qty  = null;
	        try {
        	    qty = new BigDecimal(cols[7].trim());
        	} catch (Exception e) {
        	    FDialog.error(m_WindowNo, form, "Error",
        	        "Row NO:" + rowNo + " Invalid Quantity format" + "<br><font color=red> @ERROR@ <br>" + e +"</font>"+"\n");
        	    continue;
        	}
	        BigDecimal COGSRate = new BigDecimal(cols[8].trim());
	        BigDecimal dramount  = new BigDecimal(cols[9].trim());
	        BigDecimal revenueRate = new BigDecimal(cols[10].trim());
	        BigDecimal cramount  = new BigDecimal(cols[11].trim());


	        Vector v = new Vector();
	        
	        v.add(periodID);     //0
	        v.add(costCenterID); //1
	        v.add(functionID);   //2
	        v.add(departmentId); //3
	        v.add(productId);    //4
	        v.add(qty);          //5
	        v.add(COGSRate);         //6
	        v.add(bpartnerId);   //7
	        v.add(dramount);     //8
	        v.add(cramount);     //9
	        v.add(revenueRate);  //10
	        v.add("");           //11

	        sales_List.add(v);
	        
	    }

	    reader.close();

	    // refresh grid
	    LineRows.getChildren().clear();
	    addLineForSales();
	    
	}//importSalesCSVFile

	
	private void clearExpenseFieldandVariableData() {
		
		periodField.setValue(null);
		periodID = 0;
		
		costCenterField.setValue(null);
		costCenterID = 0;
		
		functionField.setValue(null);
		functionID = 0;
		
		departmentField.setValue(null);
		departmentID = 0;
		
		COAField.setValue(null);
		COAID = 0;
		
		chargeField.setValue(null);
		chargeID = 0;
		
		accountNameLabel.setValue(null);
		
		DRAmountField.setValue(null);
		DRAmount = BigDecimal.ZERO;
		
		CRAmountField.setValue(null);
		CRAmount = BigDecimal.ZERO;
		
		descriptionField.setValue(null);
		
		totalDrAmountField.setValue(null);
		totalCrAmountField.setValue(null);
		differenceAmountField.setValue(null);
		
	}//clearExpenseFieldandVariableData
	
	private void clearPurchaseFieldandVariableData() {
		
		p_costCenterField.setValue(null);
		p_costCenterID = 0;
		
		p_functionField.setValue(null);
		p_functionID = 0;
		
		p_departmentField.setValue(null);
		p_departmentID = 0;
		
		p_COAField.setValue(null);
		p_COAID = 0;
		
		p_chargeField.setValue(null);
		p_chargeID = 0;
		
		p_accountNameLabel.setValue(null);
		
		p_productSearchField.setValue(null);
		p_productID = 0;
		
		p_UOMLabel.setValue(null);
		
		p_qtyField.setValue(null);
		p_qty = BigDecimal.ZERO;		
		
		p_DRAmountField.setValue(null);
		p_DRAmount = BigDecimal.ZERO;
		
		p_CRAmountField.setValue(null);
		p_CRAmount = BigDecimal.ZERO;
		
		p_periodField.setValue(null);
		p_periodID = 0;
		
		p_descriptionField.setValue(null);
		
		totalDrAmountField.setValue(null);
		totalCrAmountField.setValue(null);
		differenceAmountField.setValue(null);
	}//clearPurchaseFieldandVariableData
	
	private void clearProductionFieldandVariableData() {
		
		prod_costCenterField.setValue(null);
		prod_costCenterID = 0;
		
		prod_functionField.setValue(null);
		prod_functionID = 0;
		
		prod_departmentField.setValue(null);
		prod_departmentID = 0;
				
		prod_productSearchField.setValue(null);
		prod_productID = 0;
		
		prod_UOMLabel.setValue(null);
		
		prod_qtyField.setValue(null);
		prod_qty = BigDecimal.ZERO;	
		
		prod_totalDRAmount = BigDecimal.ZERO;
		prod_totalQty = BigDecimal.ZERO;
		
		totalDrAmountField.setValue(null);
		totalCrAmountField.setValue(null);
		differenceAmountField.setValue(null);

	}//clearProductFieldandVariableData
	
	private void clearMoveFieldandVariableData() {
		
		move_periodField.setValue(null);
		move_periodID = 0;
		
		move_costCenterField.setValue(null);
		move_costCenterID = 0;
		
		move_to_costCenterField.setValue(null);
		move_to_costCenterID = 0;
		
		move_functionField.setValue(null);
		move_functionID = 0;
		
		move_departmentField.setValue(null);
		move_departmentID = 0;
				
		move_productSearchField.setValue(null);
		move_productID = 0;
		
		move_UOMLabel.setValue(null);
		
		move_qtyField.setValue(null);
		move_qty = BigDecimal.ZERO;	
		
		move_rateField.setValue(null);
		move_rate = BigDecimal.ZERO;
		
		move_descriptionField.setValue(null);
		
		totalDrAmountField.setValue(null);
		totalCrAmountField.setValue(null);
		differenceAmountField.setValue(null);

	}//clearMoveFieldandVariableData
	
	private void clearSalesFieldandVariableData() {
		
		sales_periodField.setValue(null);
		sales_periodID = 0;
		
		sales_costCenterField.setValue(null);
		sales_costCenterID = 0;		
		
		sales_functionField.setValue(null);
		sales_functionID = 0;
		
		sales_departmentField.setValue(null);
		sales_departmentID = 0;
		
		sales_bpartnerField.setValue(null);
		sales_bpartnerID = 0;
		
		sales_productSearchField.setValue(null);
		sales_productID = 0;
				
		sales_qtyField.setValue(null);
		sales_qty = BigDecimal.ZERO;	
		
		sales_COGSRateField.setValue(null);
		sales_COGSRate = BigDecimal.ZERO;
		
		sales_RevenueRateField.setValue(null);
		sales_RevenueRate = BigDecimal.ZERO;
		
		sales_DRAmountField.setValue(null);
		sales_DRAmount = BigDecimal.ZERO;
		
		sales_CRAmountField.setValue(null);
		sales_CRAmount = BigDecimal.ZERO;
		
		sales_descriptionField.setValue(null);
		
		totalDrAmountField.setValue(null);
		totalCrAmountField.setValue(null);
		differenceAmountField.setValue(null);

	}//clearSalesFieldandVariableData
	
	private void addLineHeaderForExpense() {
	    LineRow = new Row();
	    
	    LineRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
	    
	    Label h = new Label("Period");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);
	    
	    h = new Label("Cost Center");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);

	    h = new Label("Function");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);	    	    
	    
	    h = new Label("Department");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);
	    	    
	    h = new Label("COA");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);
	    
	    h = new Label("Charge");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);
	    	    
	    h = new Label("Account Name");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);
	    
	    h = new Label("Dr Amount");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);
	    
	    h = new Label("Cr Amount");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);
	    
	    h = new Label("Description");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendChild(h);
	    
	    h = new Label("EDIT");
	    h.setStyle("color: green; font-weight: bold;");
	    LineRow.appendChild(h);
	    
	    h = new Label("DELETE");
	    h.setStyle("color: red; font-weight: bold;");
	    LineRow.appendChild(h);

	    LineRows.appendChild(LineRow);
	}//addLineHeaderForExpense
	
	private void addLineForExpense() {
		
		lineGRD.setParent(grpLinePanel);		
		lineGRD.setHeight("250px");
		lineGRD.setStyle("overflow:auto;");
		LineRows.getChildren().clear();
		DecimalFormat df = new DecimalFormat("#,##0.00");

		addLineHeaderForExpense();	
		
		totalDrAmount = BigDecimal.ZERO;
		totalCrAmount = BigDecimal.ZERO;
		differenceAmount = BigDecimal.ZERO;
		
		for(int i = 0; i < expense_line_value.size(); i++) {
			
			LineRow = new Row();
			
			if (i % 2 == 0)
				LineRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				LineRow.setStyle("border-width:0.1px;background: #F5F5F5");
			
			
			Vector line = (Vector) expense_line_value.get(i);
			
			String periodname = (String) line.get(1);
			String ccname = (String) line.get(3);
			String fname = (String) line.get(5);
			String departmentname = (String) line.get(7);
			System.out.println("department:" + departmentname);
			int coaId = (int) line.get(8);
			String coaname = getCOAName(coaId);
			
			String chargename = (String) line.get(11);
			String accountname = (String) line.get(12);
			
			BigDecimal dramount = (BigDecimal) line.get(13);
			BigDecimal cramount = (BigDecimal) line.get(14);
			if(i == expense_line_value.size() - 1) {
				
				totalDrAmount = totalDrAmount.add(dramount);
				totalCrAmount = totalCrAmount.add(cramount);
				
				BigDecimal difference = totalDrAmount.subtract(totalCrAmount).abs();
				
				totalDrAmountField.setValue(totalDrAmount);
				totalCrAmountField.setValue(totalCrAmount);
				differenceAmountField.setValue(difference);
			}else {
				totalDrAmount = totalDrAmount.add(dramount);
				totalCrAmount = totalCrAmount.add(cramount);
			}

			String des = (String) line.get(15);
			String status = (String) line.get(16);
		    
			LineRow.appendCellChild(new Label(periodname));
			LineRow.appendCellChild(new Label(ccname));		    
		    LineRow.appendCellChild(new Label(fname));
		    Label a = new Label(departmentname);
		    LineRow.appendCellChild(a);
		    LineRow.appendCellChild(new Label(coaname));
		    LineRow.appendCellChild(new Label(chargename));		    
		    LineRow.appendCellChild(new Label(accountname));
		    LineRow.appendCellChild(new Label(df.format(dramount)));
		    LineRow.appendCellChild(new Label(df.format(cramount)));
		    LineRow.appendCellChild(new Label(des));
		    
		    Button editLineBtn = new Button();
		    editLineBtn.setId("deleteBtn_" + i);
		    editLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
		    editLineBtn.setIconSclass("z-icon-edit");	
		    if(status.equals("CO")) {
		    	editLineBtn.setEnabled(false);
		    }else {
		    	editLineBtn.setEnabled(true);
		    }
		    final int editIndex = i;
	        final Row currentRow = LineRow;
	        editLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, form, "Confirm Edit", 
	                            "Are you sure you want to Edit this line " + (editIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            editLine(editIndex, currentRow, "ExpenseLine");
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(editLineBtn, 1);
		    
		    		    
		    Button deleteLineBtn = new Button();
	        deleteLineBtn.setId("deleteBtn_" + i);
	        deleteLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
	        deleteLineBtn.setIconSclass("z-icon-trash");
	        if(status.equals("CO")) {
	        	deleteLineBtn.setEnabled(false);
		    }else {
		    	deleteLineBtn.setEnabled(true);
		    }
	        final int rowIndex = i;
	        
	        deleteLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, form, "Confirm Delete", 
	                            "Are you sure you want to delete this line " + (rowIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            deleteLine(rowIndex, currentRow, "ExpenseLine");
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(deleteLineBtn, 1);
		    
		    
		    LineRows.appendChild(LineRow);
		}
		DRAmountField.setValue(null);
		CRAmountField.setValue(null);
	    
	}//addLineForExpense
	
	private void editLine(int rowIndex, Row row, String name) {//this function are used for both, separated by name
		
	    try {
	    	if(name.equals("ExpenseLine")) {
	    		if (rowIndex >= 0 && rowIndex < expense_line_value.size()) {
	    			Vector line = (Vector) expense_line_value.get(rowIndex);
	    			
	    			periodID = (int) line.get(0);
	    			String periodname = (String) line.get(1);
	    			costCenterID = (int) line.get(2);
	    			String ccname = (String) line.get(3);
	    			functionID = (int) line.get(4);
	    			String fname = (String) line.get(5);
	    			
	    			departmentID = (int) line.get(6);
	    			String departmentname = (String) line.get(7);
	    			
	    			COAID = (int) line.get(8);
	    			String coaname = (String) line.get(9);
	    			
	    			chargeID = (int) line.get(10);
	    			String cname = (String) line.get(11);	    			
	    			String accname = (String) line.get(12);
	    			
	    			DRAmount = (BigDecimal)line.get(13);
	    			CRAmount = (BigDecimal)line.get(14);
	    			
	    			String des = (String) line.get(15);
	    				    		
		        	expense_line_value.remove(rowIndex);
		        	
	    			periodField.setValue(periodname);
		        	Events.postEvent(new Event(Events.ON_SELECT, periodField));//call onEvent method (enable all field)
		        			       
		        	periodField.setValue(periodname);
		        	costCenterField.setValue(ccname);
		        	
		        	functionField.setValue(fname);
		        	Events.postEvent(new Event(Events.ON_SELECT, functionField));
		        	
		        	departmentField.setValue(departmentname);
		        	
		        	COAField.setValue(coaname);
		        	
		        	chargeField.setValue(cname);
		        	accountNameLabel.setValue(accname);
		        	DRAmountField.setValue(DRAmount);
		        	CRAmountField.setValue(CRAmount);	
		        	descriptionField.setValue(des);
		        }
	    	}
	    	
	    	if(name.equals("PurchaseLine")) {
	    		if (rowIndex >= 0 && rowIndex < purchase_line_value.size()) {
	    			Vector line = (Vector) purchase_line_value.get(rowIndex);
	    			
	    			p_periodID = (int) line.get(0);
	    			String periodname = (String) line.get(1);
	    			
	    			p_costCenterID = (int) line.get(2);
	    			String ccname = (String) line.get(3);
	    			
	    			p_functionID = (int) line.get(4);
	    			String fname = (String) line.get(5);
	    			
	    			p_departmentID = (int) line.get(6);
	    			String departmentname = (String) line.get(7);
	    			
	    			p_COAID = (int) line.get(8);
	    			String coaname = (String) line.get(9);
	    			
	    			p_chargeID = (int) line.get(10);
	    			String cname = (String) line.get(11);
	    			
	    			String accname = (String) line.get(12);
	    			
	    			p_productID = (int) line.get(13);	    			
	    			String prodname = (String) line.get(14);
	    			
	    			String uomname = (String) line.get(15);
	    			
	    			p_qty = (BigDecimal) line.get(16);
	    			 
	    			p_DRAmount = (BigDecimal) line.get(17);
	    			p_CRAmount = (BigDecimal) line.get(18);
	    			
	    			String des = (String) line.get(19);
	    			
	    			p_rate = (BigDecimal) line.get(20);
	    			
		        	purchase_line_value.remove(rowIndex);	
		        	
		        	p_periodField.setValue(periodname);
		        	Events.postEvent(new Event(Events.ON_SELECT, p_periodField));//call onEvent method (enable all field)
		        	
		        	p_costCenterField.setValue(ccname);
		        	p_functionField.setValue(fname);
		        	Events.postEvent(new Event(Events.ON_SELECT, p_functionField));
		        	
		        	p_departmentField.removeAllItems();
		            KeyNamePair[] departments = getDepartment(p_functionID);
		            for (int i = 0; i < departments.length; i++) {
		            	p_departmentField.appendItem(departments[i].getName(), departments[i]);
		    			if (p_departmentID == departments[i].getKey()) {
		    				p_departmentField.setSelectedIndex(i);
		    			}
		    		}
		        	
		        	p_COAField.removeAllItems();
		            KeyNamePair[] coa = getCOA();
		            for (int i = 0; i < coa.length; i++) {
		            	p_COAField.appendItem(coa[i].getName(), coa[i]);
		    			if (coa != null && p_COAID == coa[i].getKey()) {
		    				p_COAField.setSelectedIndex(i);
		    			}
		    		}
		        	p_chargeField.setValue(cname);
		        	p_accountNameLabel.setValue(accname);
		        	p_productSearchField.setValue(p_productID);
		        	p_UOMLabel.setValue(uomname);
		        	p_qtyField.setValue(p_qty);
		        	p_rateField.setValue(p_rate);
		        	
		        	if(p_qty != null && p_rate != null) {
		        		p_amountField.setValue(p_qty.multiply(p_rate));
		        	}
		        	p_DRAmountField.setValue(p_DRAmount);
		        	p_CRAmountField.setValue(p_CRAmount);
		        	
		        	p_descriptionField.setValue(des);
	        	
		        }
	    	}
	        	        
	        // Remove row from UI
//	        row.detach();	        	        
	        
	    } catch (Exception e) {
	        log.log(Level.SEVERE, "Error editin line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to edit line: " + e.getMessage());
	    }
	}//editLine
	
	private void editProductionLine(int rowIndex, Row row) {
		try {
			if (rowIndex >= 0 && rowIndex < mainProduct_List.size()) {
				
				Vector v = (Vector) mainProduct_List.get(rowIndex);
				
				prod_periodID = (int) v.get(0);
				prod_costCenterID = (int) v.get(1);
				prod_functionID = (int) v.get(2);
				prod_departmentID = (int) v.get(3);
				prod_productID = (int) v.get(4);
				prod_totalDRAmount = (BigDecimal) v.get(5);
				prod_totalQty = (BigDecimal) v.get(6);	
				
				mainProduct_List.remove(rowIndex);
	        	if (rowIndex >= 0 && rowIndex < old_production_head_id.size()) {
	        		edit_main_product_id = (int) old_production_head_id.get(rowIndex);
	        		old_production_head_id.remove(rowIndex);
	        	}				
				
				ArrayList bomList = new ArrayList();
				if (bom_map.containsKey(prod_productID))
					bomList = (ArrayList) bom_map.get(prod_productID);
				
				WBudgetProductPopup ss = new WBudgetProductPopup(m_WindowNo, prod_costCenterID, prod_productID, prod_totalQty, bomList);
												
				ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {
											
						if (ss.getList() != null && ss.getList().size() > 0) {
//							ordrLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: green");
							
							ArrayList newBom = ss.getList();
							
//							bom_List.addAll(newBom);
							bom_map.put(prod_productID, newBom);
							
							prod_totalDRAmount = Env.ZERO;
							prod_totalDRAmount = ss.getTotalDRAmount();
							
							prod_totalQty = Env.ZERO;
							prod_totalQty = ss.getTotalQty();
							prod_qtyField.setValue(prod_totalQty);
							
							Vector mainProductLine = new Vector();
							
							mainProductLine.add(prod_periodID);     //0
							mainProductLine.add(prod_costCenterID); //1
							mainProductLine.add(prod_functionID);   //2
							mainProductLine.add(prod_departmentID); //3
							mainProductLine.add(prod_productID);    //4
							mainProductLine.add(prod_totalDRAmount);//5
							mainProductLine.add(prod_totalQty);     //6
							mainProductLine.add(newBom.size());     //7						
							
							mainProduct_List.add(mainProductLine);
							old_production_head_id.add(edit_main_product_id);
							edit_main_product_id = 0;
							
							addLineForProduction();						
						}else {
							addLineForProduction();
						}
					}
				});												        		        		        		            	       		        		        	
	        }
		}catch(Exception e) {
			log.log(Level.SEVERE, "Error editin line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to edit line: " + e.getMessage());
		}
	}//editProductionLine
	
	private void editMoveLine(int rowIndex, Row row) {
		try {
			if (rowIndex >= 0 && rowIndex < move_List.size()) {
    			Vector line = (Vector) move_List.get(rowIndex);
    							
    			
    			
    			move_periodID = (int) line.get(0);
    	        String periodName = "";
    	        if(move_periodID > 0) {
    	        	
    	        	Object[] periodObject = getIDandNameByID("C_Period", "Name", move_periodID);
    		        periodName = (String) periodObject[1];
    	        }
    	        move_periodField.setValue(periodName);
    			
    			
    			move_costCenterID = (int) line.get(1);
    	        String ccName = "";
    	        if(move_costCenterID > 0) {
    	        	
    	        	Object[] ccObject = getIDandNameByID("AD_Org", "Name", move_costCenterID);
    		        ccName = (String) ccObject[1];
    	        }
    	        move_costCenterField.setValue(ccName);
    	        
    	        
    	        move_functionID = (int) line.get(2);
    	        String functionName = "";
    	        if(move_functionID > 0) {
    	        	Object[] functionObject = getIDandNameByID("HR_Employee_Function", "Function", move_functionID);
    		        functionName = (String) functionObject[1];
    	        }
    	        move_functionField.setValue(functionName);
    	        
    	        move_departmentID = (int) line.get(3);
    	        move_departmentField.removeAllItems();
	            KeyNamePair[] departments = getDepartment(move_functionID);
	            for (int i = 0; i < departments.length; i++) {
	            	move_departmentField.appendItem(departments[i].getName(), departments[i]);
	    			if (move_departmentID == departments[i].getKey()) {
	    				move_departmentField.setSelectedIndex(i);
	    			}
	    		}
	            
    	        
    	        move_productID = (int) line.get(4);
    	        move_productSearchField.setValue(move_productID);
//    	        String productName = "";
//    	        if(move_productID > 0) {
//    	        	Object[] productObject = getIDandNameByID("M_Product", "Name", move_productID);
//    	        	productName = (String) productObject[1];
//    	        }
    	        	        
    	        BigDecimal qty = (BigDecimal) line.get(5);
    	        move_qtyField.setValue(qty);
    	        
    	        BigDecimal rate = (BigDecimal) line.get(6);
    	        move_rateField.setValue(rate);
    	        
    	        move_to_costCenterID = (int) line.get(7);
    	        String toccName = "";
    	        if(move_to_costCenterID > 0) {
    	        	
    	        	Object[] toccObject = getIDandNameByID("AD_Org", "Name", move_to_costCenterID);
    		        toccName = (String) toccObject[1];
    	        }
    	        move_to_costCenterField.setValue(toccName);    			   			    			    			   			    			    			    		
    			
	        	move_List.remove(rowIndex);	
	        	
	        		        		            	       		        		        	
	        }
		}catch(Exception e) {
			log.log(Level.SEVERE, "Error editin line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to edit line: " + e.getMessage());
		}
	}//editMoveLine
	
	private void editSalesLine(int rowIndex, Row row) {
		try {
			if (rowIndex >= 0 && rowIndex < sales_List.size()) {
    			Vector line = (Vector) sales_List.get(rowIndex);
    							
    			sales_periodID = (int) line.get(0);
    	        String periodName = "";
    	        if(sales_periodID > 0) {
    	        	
    	        	Object[] periodObject = getIDandNameByID("C_Period", "Name", sales_periodID);
    		        periodName = (String) periodObject[1];
    	        }
    	        sales_periodField.setValue(periodName);
    			
    			
    			sales_costCenterID = (int) line.get(1);
    	        String ccName = "";
    	        if(sales_costCenterID > 0) {
    	        	
    	        	Object[] ccObject = getIDandNameByID("AD_Org", "Name", sales_costCenterID);
    		        ccName = (String) ccObject[1];
    	        }
    	        sales_costCenterField.setValue(ccName);
    	        
    	        
    	        sales_functionID = (int) line.get(2);
    	        String functionName = "";
    	        if(sales_functionID > 0) {
    	        	Object[] functionObject = getIDandNameByID("HR_Employee_Function", "Function", sales_functionID);
    		        functionName = (String) functionObject[1];
    	        }
    	        sales_functionField.setValue(functionName);
    	        
    	        sales_departmentID = (int) line.get(3);
    	        sales_departmentField.removeAllItems();
	            KeyNamePair[] departments = getDepartment(sales_functionID);
	            for (int i = 0; i < departments.length; i++) {
	            	sales_departmentField.appendItem(departments[i].getName(), departments[i]);
	    			if (sales_departmentID == departments[i].getKey()) {
	    				sales_departmentField.setSelectedIndex(i);
	    			}
	    		}
	               	        
    	        sales_productID = (int) line.get(4);
    	        sales_productSearchField.setValue(sales_productID);
    	        	        
    	        BigDecimal qty = (BigDecimal) line.get(5);
    	        sales_qtyField.setValue(qty);
    	        
    	        BigDecimal COGSRate = (BigDecimal) line.get(6);
    	        sales_COGSRateField.setValue(COGSRate);
    	        
    	        sales_bpartnerID = (int) line.get(7);
    	        String bpName = "";
    	        if(sales_costCenterID > 0) {
    	        	
    	        	Object[] bpObject = getIDandNameByID("C_BPartner", "Name", sales_bpartnerID);
    		        bpName = (String) bpObject[1];
    	        }
    	        sales_bpartnerField.setValue(bpName);
    	        
    	        sales_DRAmount = (BigDecimal) line.get(8);
    	        sales_DRAmountField.setValue(sales_DRAmount);
    	        
    	        sales_CRAmount = (BigDecimal) line.get(9);
    	        sales_CRAmountField.setValue(sales_CRAmount);
    	        
    	        BigDecimal revenueRate = (BigDecimal) line.get(10);
    	        sales_RevenueRateField.setValue(revenueRate);
    	        
    	        String des = (String) line.get(11);
    	        sales_descriptionField.setValue(des);
    			   			    			    			   			    			    			    		   			
	        	sales_List.remove(rowIndex);	
	        	
	        		        		            	       		        		        	
	        }
		}catch(Exception e) {
			log.log(Level.SEVERE, "Error editin line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to edit line: " + e.getMessage());
		}
	}//editSalesLine

	private void deleteLine(int rowIndex, Row row, String name) {//this function are used for both, separated by name
		
	    try {
	    	if(name.equals("ExpenseLine")) {
	    		if (rowIndex >= 0 && rowIndex < expense_line_value.size()) {  
		        	
	    			if(rowIndex >= 0 && rowIndex < old_expense_data_id.size()) {
		        		int id = (int) old_expense_data_id.get(rowIndex);
		        		if(!deleteRowFromDB(id)) {
		        			FDialog.error(m_WindowNo, null, "Error", "Failed to delete line!");
		        			return;
		        		}else {
		        			System.out.println("delete row no:" + rowIndex);
		        			old_expense_data_id.remove(rowIndex);
		        			expense_line_value.remove(rowIndex);
		        			
		        			// Remove row from UI
		        	        row.detach();
		        		}
		        	}else {
		        		expense_line_value.remove(rowIndex);
	        			
	        			// Remove row from UI
	        	        row.detach();
		        	}
		        }
	    		addLineForExpense();
	    	}
	    	if(name.equals("PurchaseLine")) {
	    		if (rowIndex >= 0 && rowIndex < purchase_line_value.size()) {  
		        	
	    			if(rowIndex >= 0 && rowIndex < old_purchase_data_id.size()) {
		        		int id = (int) old_purchase_data_id.get(rowIndex);
		        		if(!deleteRowFromDB(id)) {
		        			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete line!");
		        			return;
		        		}else {
		        			System.out.println("delete row no:" + rowIndex);
		        			old_purchase_data_id.remove(rowIndex);
		        			purchase_line_value.remove(rowIndex);
		        			
		        			// Remove row from UI
		        	        row.detach();
		        		}
		        	}else {
		        		purchase_line_value.remove(rowIndex);
	        			
	        			// Remove row from UI
	        	        row.detach();
		        	}
		        }
	    		addLineForPurchase();
	    	}	        	        
	        
	    } catch (Exception e) {
	        log.log(Level.SEVERE, "Error deleting line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to delete line: " + e.getMessage());
	    }
	}//deleteLine
	
	private void deleteProductionLine(int rowIndex, Row row) {
		
	    try {
	    	if (rowIndex >= 0 && rowIndex < mainProduct_List.size()) {  	        	
	        	
	    		Vector v = (Vector) mainProduct_List.get(rowIndex);
	    		int productId = (int) v.get(4);
	    		bom_map.remove(productId);
	        	
	        	int id = (int) old_production_head_id.get(rowIndex);
        		if(!deleteProductHeadFromDB(id)) {
        			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete Head!");
//        			return;
        		}else {
        			if(!deleteProductLineFromDB(id)) {
	        			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete BOM line!");
//	        			return;
	        		}
        		}
	        	mainProduct_List.remove(rowIndex);
	        	if (rowIndex >= 0 && rowIndex < old_production_head_id.size()) {
	        		old_production_head_id.remove(rowIndex);
	        	}
	        }	    	
	        	        
	        // Remove row from UI
	        row.detach();
	        addLineForProduction();
	        
	    } catch (Exception e) {
	        log.log(Level.SEVERE, "Error deleting line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to delete line: " + e.getMessage());
	    }
	}//deleteProductionLine

//	private void deleteProductionLine(int rowIndex, Row row) {
//		
//	    try {
//	    	if (rowIndex >= 0 && rowIndex < mainProduct_List.size()) {  
//	        	int deleteStart = 0;
//	        	int deleteEnd = 0;
//	        	for(int i = 0; i <= rowIndex; i++) {
//	        		Vector l = (Vector) mainProduct_List.get(i);
//	        		int bomSize = (int) l.get(6);
//	        		deleteEnd = deleteEnd + bomSize;
//	        		if(i == rowIndex) deleteStart = deleteEnd - bomSize;
//	        	}
//	        	if (bom_List.size() >= deleteStart) {
//	        		bom_List.subList(deleteStart, deleteEnd).clear();
//	        	}
//	        	mainProduct_List.remove(rowIndex);
//	        }	    	
//	        	        
//	        // Remove row from UI
//	        row.detach();	        	        
//	        
//	    } catch (Exception e) {
//	        log.log(Level.SEVERE, "Error deleting line", e);
//	        FDialog.error(m_WindowNo, null, "Error", "Failed to delete line: " + e.getMessage());
//	    }
//	}//deleteProductionLine
	
	private void deleteMoveLine(int rowIndex, Row row) {
		
	    try {	    	
	    	if (rowIndex >= 0 && rowIndex < move_List.size()) {  
	        	
    			if(rowIndex >= 0 && rowIndex < old_move_data_id.size()) {
	        		int id = (int) old_move_data_id.get(rowIndex);
	        		if(!deleteRowFromDB(id)) {
	        			FDialog.error(m_WindowNo, null, "Error", "Failed to delete line!");
	        			return;
	        		}else {
	        			System.out.println("delete row no:" + rowIndex);
	        			old_move_data_id.remove(rowIndex);
	        			move_List.remove(rowIndex);
	        			
	        			// Remove row from UI
	        	        row.detach();
	        		}
	        	}else {
	        		move_List.remove(rowIndex);
        			
        			// Remove row from UI
        	        row.detach();
	        	}
	        }
	    	addLineForMove();
	    		    		        	        	        	        	        	        
	    } catch (Exception e) {
	        log.log(Level.SEVERE, "Error deleting line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to delete line: " + e.getMessage());
	    }
	}//deleteMoveLine
	
	private void deleteSalesLine(int rowIndex, Row row) {
		
	    try {	    	
	    	if (rowIndex >= 0 && rowIndex < sales_List.size()) {  
	        	
    			if(rowIndex >= 0 && rowIndex < old_sales_data_id.size()) {
	        		int id = (int) old_sales_data_id.get(rowIndex);
	        		if(!deleteRowFromDB(id)) {
	        			FDialog.error(m_WindowNo, null, "Error", "Failed to delete line!");
	        			return;
	        		}else {
	        			System.out.println("delete row no:" + rowIndex);
	        			old_sales_data_id.remove(rowIndex);
	        			sales_List.remove(rowIndex);
	        			
	        			// Remove row from UI
	        	        row.detach();
	        		}
	        	}else {
	        		sales_List.remove(rowIndex);
        			
        			// Remove row from UI
        	        row.detach();
	        	}
	        }
	    	addLineForSales();
	    		    		        	        	        	        	        	        
	    } catch (Exception e) {
	        log.log(Level.SEVERE, "Error deleting line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to delete line: " + e.getMessage());
	    }
	}//deleteSalesLine
	
	private void addLineHeaderForPurchase() {
	    LineRow = new Row();
	    
	    LineRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
	    
	    Label h = new Label("Period");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("Cost Center");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);

	    h = new Label("Function");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Depatment");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("COA");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Charge");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Account Name");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Product Code");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("Product Name");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("UOM");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("Qty");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("Rate");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("Dr Amt");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("Cr Amt");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);	    	    
	    
	    h = new Label("EDIT");
	    h.setStyle("color: green; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("DELETE");
	    h.setStyle("color: red; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);

	    LineRows.appendChild(LineRow);
	}//addLineHeaderForPurchase
	
	private void addLineForPurchase() {
		
		lineGRD.setParent(grpLinePanel);		
		lineGRD.setHeight("250px");
		lineGRD.setStyle("overflow:auto;");
		LineRows.getChildren().clear();
		DecimalFormat df = new DecimalFormat("#,##0.00");
		
		addLineHeaderForPurchase();
		
		totalDrAmount = BigDecimal.ZERO;
		totalCrAmount = BigDecimal.ZERO;
		differenceAmount = BigDecimal.ZERO;		
				
		for(int i = 0; i < purchase_line_value.size(); i++) {
			LineRow = new Row();
			
			if (i % 2 == 0)
				LineRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				LineRow.setStyle("border-width:0.1px;background: #F5F5F5");
			
			
			Vector line = (Vector) purchase_line_value.get(i);
			
			String periodname = (String) line.get(1);
			String ccname = (String) line.get(3);
			String fname = (String) line.get(5);
			String departmentname = (String) line.get(7);
			int coaId = (int) line.get(8);
			String coaname = getCOAName(coaId);
			//String coaname = (String) line.get(9);
			String chargename = (String) line.get(11);
			String accountname = (String) line.get(12);
			int prodId = (int) line.get(13);
			String prodCode = getProdCode(prodId);
			String prodname = (String) line.get(14);
			String uomname = (String) line.get(15);
			
			BigDecimal qty = (BigDecimal) line.get(16);
			
			BigDecimal dramount = (BigDecimal) line.get(17);
			if(dramount == null) dramount = Env.ZERO;
			
			BigDecimal cramount = (BigDecimal) line.get(18);
			if(cramount == null) cramount = Env.ZERO;
			
			if(i == purchase_line_value.size() - 1) {
				
				totalDrAmount = totalDrAmount.add(dramount);
				totalCrAmount = totalCrAmount.add(cramount);
				
				BigDecimal difference = totalDrAmount.subtract(totalCrAmount).abs();
				
				totalDrAmountField.setValue(totalDrAmount);
				totalCrAmountField.setValue(totalCrAmount);
				differenceAmountField.setValue(difference);
			}else {
				totalDrAmount = totalDrAmount.add(dramount);
				totalCrAmount = totalCrAmount.add(cramount);
			}
			
			BigDecimal rate = (BigDecimal) line.get(20);
			if(dramount != null && qty != null&& dramount.compareTo(Env.ZERO) > 0 && qty.compareTo(Env.ZERO) != 0) 
				rate = dramount.divide(qty, 4, RoundingMode.HALF_UP);
			if(cramount != null && qty != null && cramount.compareTo(Env.ZERO) > 0 && qty.compareTo(Env.ZERO) != 0) 
				rate = cramount.divide(qty, 4, RoundingMode.HALF_UP);
			
			BigDecimal p_amount = BigDecimal.ZERO;
			
			String status = (String) line.get(21);
		    
			LineRow.appendCellChild(new Label(periodname), 1);
			LineRow.appendCellChild(new Label(ccname), 2);		    
		    LineRow.appendCellChild(new Label(fname), 2);
		    LineRow.appendCellChild(new Label(departmentname), 2);
		    LineRow.appendCellChild(new Label(coaname), 2);
		    LineRow.appendCellChild(new Label(chargename), 2);		    
		    LineRow.appendCellChild(new Label(accountname), 2);
		    LineRow.appendCellChild(new Label(prodCode), 1);
		    LineRow.appendCellChild(new Label(prodname), 2);		    
		    LineRow.appendCellChild(new Label(uomname), 1);
		    LineRow.appendCellChild(new Label(df.format(qty)), 1);	
		    LineRow.appendCellChild(new Label(df.format(rate)), 1);
		    LineRow.appendCellChild(new Label(df.format(dramount)), 1);
		    LineRow.appendCellChild(new Label(df.format(cramount)), 1);
//		    LineRow.appendCellChild(new Label(df.format(p_amount)), 1);
		    
		    Button editLineBtn = new Button();
		    editLineBtn.setId("deleteBtn_" + i);
		    editLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
		    editLineBtn.setIconSclass("z-icon-edit");
		    if(status.equals("CO")) {
		    	editLineBtn.setEnabled(false);
		    }else {
		    	editLineBtn.setEnabled(true);
		    }
		    final int editIndex = i;
	        final Row currentRow = LineRow;
	        editLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, form, "Confirm Edit", 
	                            "Are you sure you want to Edit this line " + (editIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            editLine(editIndex, currentRow, "PurchaseLine");
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(editLineBtn, 1);
		    
		    		    
		    Button deleteLineBtn = new Button();
	        deleteLineBtn.setId("deleteBtn_" + i);
	        deleteLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
	        deleteLineBtn.setIconSclass("z-icon-trash");
	        if(status.equals("CO")) {
	        	deleteLineBtn.setEnabled(false);
		    }else {
		    	deleteLineBtn.setEnabled(true);
		    }
	        final int rowIndex = i;
	        
	        deleteLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, form, "Confirm Delete", 
	                            "Are you sure you want to delete this line " + (rowIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            deleteLine(rowIndex, currentRow, "PurchaseLine");
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(deleteLineBtn, 1);
		    	    
		    LineRows.appendChild(LineRow);
		}
		p_qtyField.setValue(null);

		p_DRAmountField.setValue(null);
		p_CRAmountField.setValue(null);
	    
	}//addLineForPurchase
	
	private void addLineHeaderForProduction() {
	    LineRow = new Row();
	    
	    LineRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
	    
	    Label h = new Label("Cost Center");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);

	    h = new Label("Function");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Depatment");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);	    
	    
	    h = new Label("Product Name");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Qty");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("DR Amount");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("CR Amount");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("EDIT");
	    h.setStyle("color: green; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("DELETE");
	    h.setStyle("color: red; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);

	    LineRows.appendChild(LineRow);
	}//addLineHeaderForProduct
	
	private void addLineForProduction() {
		
		lineGRD.setParent(grpLinePanel);		
		lineGRD.setHeight("400px");
		lineGRD.setStyle("overflow:auto;");
		LineRows.getChildren().clear();
		DecimalFormat df = new DecimalFormat("#,##0.00");
		
		addLineHeaderForProduction();	
		
		for(int i = 0; i < mainProduct_List.size(); i++) {			
			LineRow = new Row();
			
			if (i % 2 == 0)
				LineRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				LineRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		
			Vector line = (Vector) mainProduct_List.get(i);
			
			
			int costCenterID = (int) line.get(1);
	        String actualCCName = "";
	        if(costCenterID > 0) {
	        	
	        	Object[] ccObject = getIDandNameByID("AD_Org", "Name", costCenterID);
		        actualCCName = (String) ccObject[1];
	        }
	        
	        int functionID = (int) line.get(2);
	        String functionName = "";
	        if(functionID > 0) {
	        	Object[] functionObject = getIDandNameByID("HR_Employee_Function", "Function", functionID);
		        functionName = (String) functionObject[1];
	        }
	        
	        int departmentID = (int) line.get(3);
	        String departmentName = "";
	        if(departmentID > 0) {
	        	Object[] departmentObject = getIDandNameByID("HR_Employee_FunctionLine", "Department", departmentID);
		        departmentName = (String) departmentObject[1];
	        }
	        
	        int productID = (int) line.get(4);
	        String productName = "";
	        if(productID > 0) {
	        	Object[] productObject = getIDandNameByID("M_Product", "Name", productID);
	        	productName = (String) productObject[1];
	        }	        				
	        
	        BigDecimal dramount = (BigDecimal) line.get(5);
			BigDecimal qty = (BigDecimal) line.get(6);
	
			LineRow.appendCellChild(new Label(actualCCName), 2);		    
		    LineRow.appendCellChild(new Label(functionName), 2);
		    LineRow.appendCellChild(new Label(departmentName), 2);
		    LineRow.appendCellChild(new Label(productName), 2);		    
		    LineRow.appendCellChild(new Label(df.format(qty)), 1);	
		    LineRow.appendCellChild(new Label(df.format(dramount)), 1);
		    LineRow.appendCellChild(new Label(df.format(0)), 1);
	    
		    Button editLineBtn = new Button();
		    editLineBtn.setId("editBtn_" + i);
		    editLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
		    editLineBtn.setIconSclass("z-icon-edit");
		    final int editIndex = i;
	        final Row currentRow = LineRow;
	        editLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {
	
	                FDialog.ask(m_WindowNo, form, "Confirm Edit", 
	                            "Are you sure you want to Edit this line " + (editIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            editProductionLine(editIndex, currentRow);
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(editLineBtn, 1);
	    
	    		    
		    Button deleteLineBtn = new Button();
	        deleteLineBtn.setId("deleteBtn_" + i);
	        deleteLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
	        deleteLineBtn.setIconSclass("z-icon-trash");
	        final int rowIndex = i;
	        
	        deleteLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {
	
	                FDialog.ask(m_WindowNo, form, "Confirm Delete", 
	                            "Are you sure you want to delete this line " + (rowIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                        	deleteProductionLine(rowIndex, currentRow);
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(deleteLineBtn, 1);
	    	    
	        LineRows.appendChild(LineRow);
		}
		
		
		prod_qtyField.setValue(null);				
	    
	}//addLineForProduction
	
	private void addLineHeaderForMove() {
		
		LineRow = new Row();
	    
		LineRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
	    
	    Label h = new Label("Cost Center");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);

	    h = new Label("Function");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Depatment");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);

	    
	    h = new Label("Product Name");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Qty");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("Rate");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("To CostCenter");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    	    	   	    
	    h = new Label("EDIT");
	    h.setStyle("color: green; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("DELETE");
	    h.setStyle("color: red; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);

	    LineRows.appendChild(LineRow);
	}//addLineHeaderForMove
	
	private void addLineForMove() {
		
//		headerGRD.setParent(grpLinePanel);
//		headerRows.getChildren().clear();
		
		lineGRD.setParent(grpLinePanel);		
		lineGRD.setHeight("400px");
		lineGRD.setStyle("overflow:auto;");
		
		LineRows.getChildren().clear();
		DecimalFormat df = new DecimalFormat("#,##0.00");
		
		addLineHeaderForMove();		
		
		for(int i = 0; i < move_List.size(); i++) {
			LineRow = new Row();
			
			if (i % 2 == 0)
				LineRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				LineRow.setStyle("border-width:0.1px;background: #F5F5F5");
			
			
			Vector line = (Vector) move_List.get(i);
						
			
			int costCenterID = (int) line.get(1);
	        String ccName = "";
	        if(costCenterID > 0) {
	        	
	        	Object[] ccObject = getIDandNameByID("AD_Org", "Name", costCenterID);
		        ccName = (String) ccObject[1];
	        }
	        
	        int functionID = (int) line.get(2);
	        String functionName = "";
	        if(functionID > 0) {
	        	Object[] functionObject = getIDandNameByID("HR_Employee_Function", "Function", functionID);
		        functionName = (String) functionObject[1];
	        }
	        
	        int departmentID = (int) line.get(3);
	        String departmentName = "";
	        if(departmentID > 0) {
	        	Object[] departmentObject = getIDandNameByID("HR_Employee_FunctionLine", "Department", departmentID);
		        departmentName = (String) departmentObject[1];
	        }
	        
	        int productID = (int) line.get(4);
	        String productName = "";
	        if(productID > 0) {
	        	Object[] productObject = getIDandNameByID("M_Product", "Name", productID);
	        	productName = (String) productObject[1];
	        }
	        	        
	        BigDecimal qty = (BigDecimal) line.get(5);
	        BigDecimal rate = (BigDecimal) line.get(6);
	        
	        int tocostCenterID = (int) line.get(7);
	        String toccName = "";
	        if(tocostCenterID > 0) {
	        	
	        	Object[] toccObject = getIDandNameByID("AD_Org", "Name", tocostCenterID);
		        toccName = (String) toccObject[1];
	        }
			
		    
			LineRow.appendCellChild(new Label(ccName), 2);
			LineRow.appendCellChild(new Label(functionName), 2);		    
		    LineRow.appendCellChild(new Label(departmentName), 2);
		    LineRow.appendCellChild(new Label(productName), 2);
		    LineRow.appendCellChild(new Label(df.format(qty)), 1);
		    LineRow.appendCellChild(new Label(df.format(rate)), 1);
		    LineRow.appendCellChild(new Label(toccName), 2);		    
		    
		    Button editLineBtn = new Button();
		    editLineBtn.setId("deleteBtn_" + i);
		    editLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
		    editLineBtn.setIconSclass("z-icon-edit");
		    
		    final int editIndex = i;
	        final Row currentRow = LineRow;
	        editLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, form, "Confirm Edit", 
	                            "Are you sure you want to Edit this line " + (editIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            editMoveLine(editIndex, currentRow);
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(editLineBtn, 1);
		    
		    		    
		    Button deleteLineBtn = new Button();
	        deleteLineBtn.setId("deleteBtn_" + i);
	        deleteLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
	        deleteLineBtn.setIconSclass("z-icon-trash");
	    
	        final int rowIndex = i;
	        
	        deleteLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, form, "Confirm Delete", 
	                            "Are you sure you want to delete this line " + (rowIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            deleteMoveLine(rowIndex, currentRow);
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(deleteLineBtn, 1);
		    	    
		    LineRows.appendChild(LineRow);
		}
	    
	}//addLineForMove
	
	private void addLineHeaderForSales() {
		
		LineRow = new Row();
	    
		LineRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
	    
		Label h = new Label("BPartner");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Cost Center");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);

	    h = new Label("Function");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    
	    h = new Label("Depatment");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);

	    
	    h = new Label("Product Name");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    	    
	    h = new Label("Qty");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("COGSRate");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    	    
	    
	    h = new Label("DRAmt");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    	
	    
	    h = new Label("Rev Rate");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("CRAmt");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("Description");
	    h.setStyle("color: blue; font-weight: bold;");
	    LineRow.appendCellChild(h, 2);
	    	    	   	    
	    h = new Label("EDIT");
	    h.setStyle("color: green; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);
	    
	    h = new Label("DELETE");
	    h.setStyle("color: red; font-weight: bold;");
	    LineRow.appendCellChild(h, 1);

	    LineRows.appendChild(LineRow);
	}//addLineHeaderForSales
	
	private void addLineForSales() {
		
//		headerGRD.setParent(grpLinePanel);
//		headerRows.getChildren().clear();
		
		lineGRD.setParent(grpLinePanel);		
		lineGRD.setHeight("250px");
		lineGRD.setStyle("overflow:auto;");
		
		LineRows.getChildren().clear();
		DecimalFormat df = new DecimalFormat("#,##0.00");
		
		addLineHeaderForSales();		
		
		
		for(int i = 0; i < sales_List.size(); i++) {
			LineRow = new Row();
			
			if (i % 2 == 0)
				LineRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				LineRow.setStyle("border-width:0.1px;background: #F5F5F5");
			
			
			Vector line = (Vector) sales_List.get(i);
						
			
			int costCenterID = (int) line.get(1);
	        String ccName = "";
	        if(costCenterID > 0) {
	        	
	        	Object[] ccObject = getIDandNameByID("AD_Org", "Name", costCenterID);
		        ccName = (String) ccObject[1];
	        }
	        
	        int functionID = (int) line.get(2);
	        String functionName = "";
	        if(functionID > 0) {
	        	Object[] functionObject = getIDandNameByID("HR_Employee_Function", "Function", functionID);
		        functionName = (String) functionObject[1];
	        }
	        
	        int departmentID = (int) line.get(3);
	        String departmentName = "";
	        if(departmentID > 0) {
	        	Object[] departmentObject = getIDandNameByID("HR_Employee_FunctionLine", "Department", departmentID);
		        departmentName = (String) departmentObject[1];
	        }
	        
	        int productID = (int) line.get(4);
	        String productName = "";
	        if(productID > 0) {
	        	Object[] productObject = getIDandNameByID("M_Product", "Name", productID);
	        	productName = (String) productObject[1];
	        }
	        	        
	        BigDecimal qty = (BigDecimal) line.get(5);
	        //BigDecimal rate = (BigDecimal) line.get(6);
	        
	        int bpartnerId = (int) line.get(7);
	        String bpname = "";
	        if(bpartnerId > 0) {
	        	Object[] bpObject = getIDandNameByID("C_Bpartner", "Name", bpartnerId);
	        	bpname = (String) bpObject[1];
	        }
	        
	        BigDecimal dramount = (BigDecimal) line.get(8);
	        if(dramount == null) dramount = Env.ZERO;
	        BigDecimal COGSRate = dramount.divide(qty, 4, RoundingMode.HALF_UP);
	        
	        BigDecimal cramount = (BigDecimal) line.get(9);
	        if(cramount == null) cramount = Env.ZERO;	        
	        BigDecimal revenueRate = cramount.divide(qty, 4, RoundingMode.HALF_UP);
	        
	        String des = (String) line.get(11);
			
	        LineRow.appendCellChild(new Label(bpname), 2);
			LineRow.appendCellChild(new Label(ccName), 2);
			LineRow.appendCellChild(new Label(functionName), 2);		    
		    LineRow.appendCellChild(new Label(departmentName), 2);
		    LineRow.appendCellChild(new Label(productName), 2);
		    LineRow.appendCellChild(new Label(df.format(qty)), 1);
		    LineRow.appendCellChild(new Label(df.format(COGSRate)), 1);	
		    LineRow.appendCellChild(new Label(df.format(dramount)), 1);
		    LineRow.appendCellChild(new Label(df.format(revenueRate)), 1);
		    LineRow.appendCellChild(new Label(df.format(cramount)), 1);		
		    LineRow.appendCellChild(new Label(des), 2);
		    
		    Button editLineBtn = new Button();
		    editLineBtn.setId("deleteBtn_" + i);
		    editLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
		    editLineBtn.setIconSclass("z-icon-edit");
		    
		    final int editIndex = i;
	        final Row currentRow = LineRow;
	        editLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, form, "Confirm Edit", 
	                            "Are you sure you want to Edit this line " + (editIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            editSalesLine(editIndex, currentRow);
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(editLineBtn, 1);
		    
		    		    
		    Button deleteLineBtn = new Button();
	        deleteLineBtn.setId("deleteBtn_" + i);
	        deleteLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
	        deleteLineBtn.setIconSclass("z-icon-trash");
	    
	        final int rowIndex = i;
	        
	        deleteLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, form, "Confirm Delete", 
	                            "Are you sure you want to delete this line " + (rowIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            deleteSalesLine(rowIndex, currentRow);
	                        }
	                    }
	                });
	            }
	        });
	        LineRow.appendCellChild(deleteLineBtn, 1);
		    	    
		    LineRows.appendChild(LineRow);
		}
		sales_selling_rateField.setValue(null);			    
	}//addLineForSales
	
	private void isCheckExpenseInfo()
	{

//		Set<String> dbLookupSet = new HashSet<>();
//
//		for (Object obj : expense_line_value_db) {
//		    Vector v2 = (Vector) obj;
//		    
//		    // Create a unique string identifying this row
//		    // Format: period|cc|f|d|coa|c|dr|cr
//		    String key = v2.get(7) + "|" + v2.get(0) + "|" + v2.get(1) + "|" + 
//		                 v2.get(2) + "|" + v2.get(3) + "|" + v2.get(4) + "|" + 
//		                 ((BigDecimal)v2.get(5)).stripTrailingZeros().toPlainString() + "|" + 
//		                 ((BigDecimal)v2.get(6)).stripTrailingZeros().toPlainString();
//		                 
//		    dbLookupSet.add(key);
//		}
//
//		Iterator<Vector> it = expense_line_value.iterator();
//		while (it.hasNext()) {
//		    Vector v1 = it.next();
//		    
//		    String key1 = v1.get(0) + "|" + v1.get(2) + "|" + v1.get(4) + "|" + 
//		                  v1.get(6) + "|" + v1.get(8) + "|" + v1.get(10) + "|" + 
//		                  ((BigDecimal)v1.get(13)).stripTrailingZeros().toPlainString() + "|" + 
//		                  ((BigDecimal)v1.get(14)).stripTrailingZeros().toPlainString();
//		    
//		    if (dbLookupSet.contains(key1)) {
//		        it.remove(); // Fast and safe removal
//		    }
//		}

		int previousPeriod = 0;
		int previousCostCenter = 0;
		BigDecimal totalDrAmt = Env.ZERO;
		BigDecimal totalCrAmt = Env.ZERO;
		for(int i = 0; i < expense_line_value.size(); i++) {
			
			Vector l = (Vector) expense_line_value.get(i);
			int period = (int) l.get(0);
			if(period <= 0) {
				FDialog.error(m_WindowNo, form, "Error"," Period ID is not found.");
				return;
			}
			
			if(i != 0 && previousPeriod != period) {
				FDialog.error(m_WindowNo, form, "Error","Only one period can be saved at a time!");
				return;
			}
			previousPeriod = period;
			
			if((int)l.get(2) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			int costcenter = (int) l.get(2);
			if(i != 0 && previousCostCenter != costcenter) {
				FDialog.error(m_WindowNo, form, "Error","Only one Cost Center can be saved at a time!");
				return;
			}
			previousCostCenter = costcenter;
			
			if((int)l.get(4) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Function ID is not found.");
				return;
			}
			
			if((int)l.get(6) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Department ID is not found.");
				return;
			}
			
			if((int)l.get(10) <= 0 && (int) l.get(8) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Charge ID or COA ID is not found.");
				return;
			}
			
			BigDecimal da = (BigDecimal)l.get(13);
			if(da == null) da = Env.ZERO;
			totalDrAmt = totalDrAmt.add(da);
			
			BigDecimal ca = (BigDecimal)l.get(14);
			if(ca == null) ca = Env.ZERO;
			totalCrAmt = totalCrAmt.add(ca);
	
			if(da.compareTo(BigDecimal.ZERO) == 0 && ca.compareTo(BigDecimal.ZERO) == 0) {
				FDialog.error(m_WindowNo, form, "Error", "Please Enter Debit or Credit Amount.");
			}
		}
		
		if(totalDrAmt.compareTo(totalCrAmt) != 0) {
			FDialog.error(m_WindowNo, form, "Error","Debit Amount and Credit Amount are not the same.");
			return;
		}
		
		try {
			FDialog.ask(m_WindowNo, form,"Do You Want To save?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try {
								
								expense_line_save();
								
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}		
				
	}//isCheckExpenseInfo
	
	private void isCheckPurchaseInfo()
	{

//		Set<String> dbLookupSet = new HashSet<>();
//
//		for (Object obj : purchase_line_value_db) {
//		    Vector v2 = (Vector) obj;
//
//		    String key = v2.get(9) + "|" + v2.get(0) + "|" + v2.get(1) + "|" + 
//		                 v2.get(2) + "|" + v2.get(3) + "|" + v2.get(4) + "|" + v2.get(5) + "|" +
//		                 ((BigDecimal)v2.get(6)).stripTrailingZeros().toPlainString() + "|" + 
//		                 ((BigDecimal)v2.get(7)).stripTrailingZeros().toPlainString() + "|" + 
//		                 ((BigDecimal)v2.get(8)).stripTrailingZeros().toPlainString();
//		                 
//		    dbLookupSet.add(key);
//		}
//
//		Iterator<Vector> it = purchase_line_value.iterator();
//		while (it.hasNext()) {
//		    Vector v1 = it.next();
//
//		    String key1 = v1.get(0) + "|" + v1.get(2) + "|" + v1.get(4) + "|" + 
//		                  v1.get(6) + "|" + v1.get(8) + "|" + v1.get(10) + "|" + v1.get(13) + "|" +
//		                  ((BigDecimal)v1.get(16)).stripTrailingZeros().toPlainString() + "|" + 
//		                  ((BigDecimal)v1.get(17)).stripTrailingZeros().toPlainString() + "|" + 
//		                  ((BigDecimal)v1.get(18)).stripTrailingZeros().toPlainString();
//		    
//		    if (dbLookupSet.contains(key1)) {
//		        it.remove(); 
//		    }
//		}
		
		int previousPeriod = 0;
		int previousCostCenter = 0;
		BigDecimal totalDrAmt = Env.ZERO;
		BigDecimal totalCrAmt = Env.ZERO;
		for(int i = 0; i < purchase_line_value.size(); i++) {
			Vector l = (Vector) purchase_line_value.get(i);
			
			int period = (int) l.get(0);
			if((int)l.get(0) <= 0) {
				FDialog.error(m_WindowNo, form, "Error"," Period ID is not found.");
				return;
			}			
			if(i != 0 && previousPeriod != period) {
				FDialog.error(m_WindowNo, form, "Error","Only one period can be saved at a time!");
				return;
			}
			previousPeriod = period;
			
			if((int)l.get(2) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			int costcenter = (int) l.get(2);
			if(i != 0 && previousCostCenter != costcenter) {
				FDialog.error(m_WindowNo, form, "Error","Only one Cost Center can be saved at a time!");
				return;
			}
			previousCostCenter = costcenter;
			
			if((int)l.get(4) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Function ID is not found.");
				return;
			}
			
			if((int)l.get(10) <= 0 && (int)l.get(8) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","COA ID and Charge ID is not found.");
				return;
			}
			
			if((int)l.get(13) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product ID is not found.");
				return;
			}
			
			String productName = (String) l.get(14);
			
			BigDecimal qty = (BigDecimal)l.get(16);
			if(!productName.equals("Retained Earning") && qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Qty is not found.");
				return;
			}
			
			BigDecimal dramt = (BigDecimal)l.get(17);
			if(dramt == null) dramt = Env.ZERO;
			totalDrAmt = totalDrAmt.add(dramt);
			
			BigDecimal cramt = (BigDecimal)l.get(18);
			if(cramt == null) cramt = Env.ZERO;
			totalCrAmt = totalCrAmt.add(cramt);
			
			if(!productName.equals("Retained Earning") && dramt.compareTo(BigDecimal.ZERO) < 0 && cramt.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Amount is not found.");
				return;
			}
			
//			if(i >= 0 && i < old_purchase_data_id.size()) {// delete existing row
//        		int id = (int) old_purchase_data_id.get(i);
//        		if(!deleteRowFromDB(id)) {
//        			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete Existing line no:" + (i+1));
//        			return;
//        		}else {
//        			System.out.println("delete row no:" + i);
//        			
//        			
//        		}
//        	}
		}
		if(totalDrAmt.compareTo(totalCrAmt) != 0) {
			FDialog.error(m_WindowNo, form, "Error","DR Amont and CR Amount are not the same.");
			return;
		}
		
		try {
			FDialog.ask(m_WindowNo, form,"Do You Want To save?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try {
								purchase_line_save();
								
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}		
				
	}//isCheckPurchaseInfo
	
	private void isCheckProductionInfo()
	{

		int m = 0;
		int previousPeriod = 0;
		int previousCostCenter = 0;
		for(int i = 0; i < mainProduct_List.size(); i++) {
			
			Vector mLine = (Vector) mainProduct_List.get(i);
			
			int prod_periodId = (int) mLine.get(0);
			int prod_ccId = (int) mLine.get(1);
			int prod_functionId = (int) mLine.get(2);
			int prod_departmentId = (int) mLine.get(3);	
			int prod_pId = (int) mLine.get(4);
			BigDecimal totalDrAmt = (BigDecimal) mLine.get(5);
			BigDecimal totalQty = (BigDecimal) mLine.get(6);
			int bomSize = (int) mLine.get(7);
			
			if(prod_pId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product ID is not found.");
				return;
			}
			
			if(prod_periodId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Period ID is not found.");
				return;
			}			
			if(i != 0 && previousPeriod != prod_periodId) {
				FDialog.error(m_WindowNo, form, "Error","Only one period can be saved at a time!");
				return;
			}
			previousPeriod = prod_periodId;
			
			if(prod_ccId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			if(i != 0 && previousCostCenter != prod_ccId) {
				FDialog.error(m_WindowNo, form, "Error","Only one Cost Center can be saved at a time!");
				return;
			}
			previousCostCenter = prod_ccId;
			
			if(totalQty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Qty is not found.");
				return;
			}
			
			if(bom_map.containsKey(prod_pId)) {
				
				ArrayList list1 = (ArrayList) bom_map.get(prod_pId);
				for(int a = 0; a < list1.size(); a++) {
					
					
					Vector l = (Vector) list1.get(0);
					
					int pp_bom_id = (int) l.get(0);
					String value = (String) l.get(1);
					String name = (String) l.get(2);
					String componentType = (String) l.get(3);
					BigDecimal qty = (BigDecimal)l.get(4);
					BigDecimal dramount = (BigDecimal)l.get(5);
					BigDecimal cramount = (BigDecimal)l.get(6);					
					
					if(pp_bom_id <= 0) {
						FDialog.error(m_WindowNo, form, "Error","BOM Product ID is not found.");
						return;
					}						
					
					if(value == null) {
						FDialog.error(m_WindowNo, form, "Error"," Product value is not found.");
						return;
					}
					
					if(name == null) {
						FDialog.error(m_WindowNo, form, "Error"," Product name is not found.");
						return;
					}
					
					
					if(dramount.compareTo(BigDecimal.ZERO) < 0 && cramount.compareTo(BigDecimal.ZERO) < 0) {
						FDialog.error(m_WindowNo, form, "Error","Amount is not found.");
						return;
					}
					
				}
												
			}else {
				FDialog.error(m_WindowNo, form, "Error","BOM Product is not found.");
				return;
			}

		}
		
		try {
			FDialog.ask(m_WindowNo, form,"Do You Want To save?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try {
								production_line_save();
								
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}		
				
	}//isCheckProductionInfo
	
	private void isCheckMoveInfo()
	{

//		Set<String> dbLookupSet = new HashSet<>();
//
//		for (Object obj : purchase_line_value_db) {
//		    Vector v2 = (Vector) obj;
//
//		    String key = v2.get(9) + "|" + v2.get(0) + "|" + v2.get(1) + "|" + 
//		                 v2.get(2) + "|" + v2.get(3) + "|" + v2.get(4) + "|" + v2.get(5) + "|" +
//		                 ((BigDecimal)v2.get(6)).stripTrailingZeros().toPlainString() + "|" + 
//		                 ((BigDecimal)v2.get(7)).stripTrailingZeros().toPlainString() + "|" + 
//		                 ((BigDecimal)v2.get(8)).stripTrailingZeros().toPlainString();
//		                 
//		    dbLookupSet.add(key);
//		}
//
//		Iterator<Vector> it = purchase_line_value.iterator();
//		while (it.hasNext()) {
//		    Vector v1 = it.next();
//
//		    String key1 = v1.get(0) + "|" + v1.get(2) + "|" + v1.get(4) + "|" + 
//		                  v1.get(6) + "|" + v1.get(8) + "|" + v1.get(10) + "|" + v1.get(13) + "|" +
//		                  ((BigDecimal)v1.get(16)).stripTrailingZeros().toPlainString() + "|" + 
//		                  ((BigDecimal)v1.get(17)).stripTrailingZeros().toPlainString() + "|" + 
//		                  ((BigDecimal)v1.get(18)).stripTrailingZeros().toPlainString();
//		    
//		    if (dbLookupSet.contains(key1)) {
//		        it.remove(); 
//		    }
//		}		

		int previousPeriod = 0;
		int previousCostCenter = 0;
		for(int i = 0; i < move_List.size(); i++) {
			Vector l = (Vector) move_List.get(i);
			
			int period = (int) l.get(0);
			if((int)l.get(0) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Period ID is not found.");
				return;
			}
			if(i != 0 && previousPeriod != period) {
				FDialog.error(m_WindowNo, form, "Error","Only one period can be saved at a time!");
				return;
			}
			previousPeriod = period;
			
			if((int)l.get(1) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			int costcenter = (int) l.get(1);
			if(i != 0 && previousCostCenter != costcenter) {
				FDialog.error(m_WindowNo, form, "Error","Only one Cost Center can be saved at a time!");
				return;
			}
			previousCostCenter = costcenter;
			
			if((int)l.get(2) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Function ID is not found.");
				return;
			}
			if((int)l.get(3) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Department ID is not found.");
				return;
			}
			
			if((int)l.get(4) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product ID is not found.");
				return;
			}
			
			int accountId = getAccountIdByProductID((int)l.get(4));
			if(accountId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Account ID is not found.");
				return;
			}
			
			BigDecimal qty = (BigDecimal)l.get(5);
			if(qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Qty is not found.");
				return;
			}
			if((int)l.get(7) <= 0) {
				FDialog.error(m_WindowNo, form, "Error"," TO Cost Center ID is not found.");
				return;
			}
			
//			if(i >= 0 && i < old_move_data_id.size()) {// delete existing row
//        		int id = (int) old_move_data_id.get(i);
//        		if(!deleteRowFromDB(id)) {
//        			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete Existing line no:" + (i+1));
//        			return;
//        		}else {
//        			System.out.println("delete row no:" + i);        			       			
//        		}
//        	}
		}
		
		try {
			FDialog.ask(m_WindowNo, form,"Do You Want To save?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try {
								move_line_save();
								
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}		
				
	}//isCheckMoveInfo
	
	private void isCheckSalesInfo()
	{

//		Set<String> dbLookupSet = new HashSet<>();
//
//		for (Object obj : purchase_line_value_db) {
//		    Vector v2 = (Vector) obj;
//
//		    String key = v2.get(9) + "|" + v2.get(0) + "|" + v2.get(1) + "|" + 
//		                 v2.get(2) + "|" + v2.get(3) + "|" + v2.get(4) + "|" + v2.get(5) + "|" +
//		                 ((BigDecimal)v2.get(6)).stripTrailingZeros().toPlainString() + "|" + 
//		                 ((BigDecimal)v2.get(7)).stripTrailingZeros().toPlainString() + "|" + 
//		                 ((BigDecimal)v2.get(8)).stripTrailingZeros().toPlainString();
//		                 
//		    dbLookupSet.add(key);
//		}
//
//		Iterator<Vector> it = purchase_line_value.iterator();
//		while (it.hasNext()) {
//		    Vector v1 = it.next();
//
//		    String key1 = v1.get(0) + "|" + v1.get(2) + "|" + v1.get(4) + "|" + 
//		                  v1.get(6) + "|" + v1.get(8) + "|" + v1.get(10) + "|" + v1.get(13) + "|" +
//		                  ((BigDecimal)v1.get(16)).stripTrailingZeros().toPlainString() + "|" + 
//		                  ((BigDecimal)v1.get(17)).stripTrailingZeros().toPlainString() + "|" + 
//		                  ((BigDecimal)v1.get(18)).stripTrailingZeros().toPlainString();
//		    
//		    if (dbLookupSet.contains(key1)) {
//		        it.remove(); 
//		    }
//		}		

		int previousPeriod = 0;
		int previousCostCenter = 0;
		for(int i = 0; i < sales_List.size(); i++) {
			Vector l = (Vector) sales_List.get(i);
			
			if((int)l.get(0) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Period ID is not found.");
				return;
			}
			int period = (int) l.get(0);
			if(i != 0 && previousPeriod != period) {
				FDialog.error(m_WindowNo, form, "Error","Only one period can be saved at a time!");
				return;
			}
			previousPeriod = period;
			
			if((int)l.get(1) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			int costcenter = 0;
			if(i != 0 && previousCostCenter != costcenter) {
				FDialog.error(m_WindowNo, form, "Error","Only one Cost Center can be saved at a time!");
				return;
			}
			previousCostCenter = costcenter;
			
			if((int)l.get(2) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Function ID is not found.");
				return;
			}
			if((int)l.get(3) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Department ID is not found.");
				return;
			}
			
			if((int)l.get(4) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product ID is not found.");
				return;
			}
			
			int accountId1 = getCOGSId((int) l.get(4));
			if(accountId1 <= 0) {
				FDialog.error(m_WindowNo, form, "Error","P_COGS_Acct ID is not found.");
				return;
			}
			
			int accountId2 = getRevenueId((int) l.get(4));			
			if(accountId2 <= 0) {
				FDialog.error(m_WindowNo, form, "Error","P_Revenue_Acct ID is not found.");
				return;
			}
			
			int accountId3 = getREId(Retained_Earning_code);			
			if(accountId3 <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Account is not found for this RE :" + Retained_Earning_code);
				return;
			}

			BigDecimal qty = (BigDecimal)l.get(5);
			if(qty == null) qty = Env.ZERO;
			if(qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Qty is not found.");
				return;
			}
			
			if((int)l.get(7) <= 0) {
				FDialog.error(m_WindowNo, form, "Error","BPartner ID is not found.");
				return;
			}			
			
			BigDecimal cramount = (BigDecimal)l.get(9);
			if(cramount == null) cramount = Env.ZERO;			
			if(cramount.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Amount is not found.");
				return;
			}
			
			BigDecimal price = (BigDecimal)l.get(10);
			if(price == null) price = Env.ZERO;			
			if(price.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Price is not found.");
				return;
			}
			
			
			
//			if(i >= 0 && i < old_sales_data_id.size()) {// delete existing row
//        		int id = (int) old_sales_data_id.get(i);
//        		if(!deleteRowFromDB(id)) {
//        			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete Existing line no:" + (i+1));
//        			return;
//        		}else {
//        			System.out.println("delete row no:" + i);
//        			
//        			
//        		}
//        	}
		}
		
		try {
			FDialog.ask(m_WindowNo, form,"Do You Want To save?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try {
								sales_line_save();
								
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}		
				
	}//isCheckSalesInfo
	
	
	private void removeDuplicateExpenseLine(
			int periodId,
	        int costCenterId,
	        int functionId,
	        int departmentId,
	        int coaId,
	        int chargeId,
	        String accname) {

		for (int i = 0; i < expense_line_value.size(); i++) {
		    Vector existingLine = (Vector) expense_line_value.get(i);

		    if (existingLine.get(0).equals(periodId) && 
		        existingLine.get(2).equals(costCenterId) && 
		        existingLine.get(4).equals(functionId) && 
		        existingLine.get(6).equals(departmentId) &&
		        existingLine.get(8).equals(coaId) &&
		        existingLine.get(10).equals(chargeId) &&
		        existingLine.get(12).equals(accname)) {

		        expense_line_value.remove(i);
		        break; 
		    }
		}		
	}
	private void removeDuplicatePurchaseLine(
			int periodId,
			int costCenterId, 
			int functionId, 
			int departmentId,
			int coaId,
			int chargeId, 
			int prodId) {

		for (int i = 0; i < purchase_line_value.size(); i++) {
		    Vector existingLine = (Vector) purchase_line_value.get(i);

		    if (existingLine.get(0).equals(periodId) && 
		    	existingLine.get(2).equals(costCenterId) && 
		        existingLine.get(4).equals(functionId) && 
		        existingLine.get(6).equals(departmentId) && 
		        existingLine.get(8).equals(coaId) && 
		        existingLine.get(10).equals(chargeId) && 
		        existingLine.get(13).equals(prodId)) {

		        purchase_line_value.remove(i);
		        break; 
		    }
		}		
	}//removeDuplicatePurchaseLine
	
	private void removeDuplicateMoveLine(			
			int costCenterId, 
			int functionId, 
			int departmentId, 
			int prodId,
			int toCostcenterId) {

		for (int i = 0; i < move_List.size(); i++) {
		    Vector existingLine = (Vector) move_List.get(i);

		    if (existingLine.get(1).equals(costCenterId) && 
		    	existingLine.get(2).equals(functionId) && 
		        existingLine.get(3).equals(departmentId) && 
		        existingLine.get(4).equals(prodId) && 
		        existingLine.get(7).equals(toCostcenterId)) {

		        move_List.remove(i);
		        break; 
		    }
		}		
	}//removeDuplicateMoveLine
	
	private void removeDuplicateSalesLine(			
			int periodId,
			int costCenterId,
			int functionId, 
			int departmentId, 
			int prodId,
			int bpartnerId) {

		for (int i = 0; i < sales_List.size(); i++) {
		    Vector existingLine = (Vector) sales_List.get(i);

		    if (existingLine.get(0).equals(periodId) &&
		    	existingLine.get(1).equals(costCenterId) && 
		    	existingLine.get(2).equals(functionId) && 
		        existingLine.get(3).equals(departmentId) && 
		        existingLine.get(4).equals(prodId) &&
		        existingLine.get(7).equals(bpartnerId)) {

		        sales_List.remove(i);
		        break; 
		    }
		}		
	}//removeDuplicateSalesLine

	@Override
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		
		//===================Mahbub start
		if(source == DRAmountField) {
			
			DRAmount = BigDecimal.ZERO;
			DRAmount = (BigDecimal) DRAmountField.getValue();
			CRAmount = BigDecimal.ZERO;
			
			if(DRAmount == null || CRAmount == null) return;
			
			if (CRAmount.compareTo(BigDecimal.ZERO) < 0 && DRAmount.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Credit Amount or Debit Amount.");
				return;
	        }
	        System.out.println("periodId:" + periodID);
	        if(periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Period.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        if(costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Cos Center.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        if(functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Function.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        if(departmentID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Department.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        if(chargeID <= 0 && COAID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select COA OR Charge.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        

	        String periodname = periodField.getSelectedItem() != null ? 
	        		            periodField.getSelectedItem().getLabel() : "";
	        String ccname = costCenterField.getSelectedItem() != null ? 
	                        costCenterField.getSelectedItem().getLabel() : "";
	        String fname = functionField.getSelectedItem() != null ? 
	                       functionField.getSelectedItem().getLabel() : "";
	        String departmentname = departmentField.getSelectedItem() != null ? 
                                    departmentField.getSelectedItem().getLabel() : "";
	        String coaname = COAField.getSelectedItem() != null ? 
                             COAField.getSelectedItem().getLabel() : "";
	        String cname = chargeField.getSelectedItem() != null ? 
	                       chargeField.getSelectedItem().getLabel() : "";
	        String accname = accountNameLabel.getValue();
	        
	        String description = descriptionField.getValue() != null ? 
                                 descriptionField.getValue() : "";
	        
	        removeDuplicateExpenseLine(periodID, costCenterID, functionID, departmentID, COAID, chargeID, accname);

	        Vector v = new Vector();
	        v.add(periodID);           //0
	        v.add(periodname);         //1
	        v.add(costCenterID);       //2
	        v.add(ccname);             //3
	        v.add(functionID);         //4
	        v.add(fname);              //5
	        v.add(departmentID);       //6
	        v.add(departmentname);     //7
	        v.add(COAID);              //8
	        v.add(coaname);            //9
	        v.add(chargeID);           //10
	        v.add(cname);              //11	        
	        v.add(accname);            //12
	        v.add(DRAmount);           //13
	        v.add(CRAmount);           //14
	        v.add(description);        //15
	        v.add("");                 //16(status)	        
	        
	        expense_line_value.add(v);
	        
	        addLineForExpense();
		}
		if(source == CRAmountField) {
			CRAmount = BigDecimal.ZERO;
			CRAmount = (BigDecimal) CRAmountField.getValue();
			DRAmount = BigDecimal.ZERO;
			
			if(DRAmount == null || CRAmount == null) return;
			
			if (CRAmount.compareTo(BigDecimal.ZERO) < 0 && DRAmount.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Credit Amount or Debit Amount.");
				return;
	        }
	        
	        if(periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Period.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        if(costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Cos Center.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        if(functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Function.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        if(departmentID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Department.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        if(chargeID <= 0 && COAID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select COA OR Charge.");
	        	CRAmountField.setValue(null);
				return;
	        }
	        

	        String periodname = periodField.getSelectedItem() != null ? 
	        		            periodField.getSelectedItem().getLabel() : "";
	        String ccname = costCenterField.getSelectedItem() != null ? 
	                        costCenterField.getSelectedItem().getLabel() : "";
	        String fname = functionField.getSelectedItem() != null ? 
	                       functionField.getSelectedItem().getLabel() : "";
	        String departmentname = departmentField.getSelectedItem() != null ? 
                                    departmentField.getSelectedItem().getLabel() : "";
	        String coaname = COAField.getSelectedItem() != null ? 
                             COAField.getSelectedItem().getLabel() : "";
	        String cname = chargeField.getSelectedItem() != null ? 
	                       chargeField.getSelectedItem().getLabel() : "";
	        String accname = accountNameLabel.getValue();
	        
	        String description = descriptionField.getValue() != null ? 
                                 descriptionField.getValue() : "";
	        
	        removeDuplicateExpenseLine(periodID, costCenterID, functionID, departmentID, COAID, chargeID, accname);

	        Vector v = new Vector();
	        v.add(periodID);           //0
	        v.add(periodname);         //1
	        v.add(costCenterID);       //2
	        v.add(ccname);             //3
	        v.add(functionID);         //4
	        v.add(fname);              //5
	        v.add(departmentID);       //6
	        v.add(departmentname);     //7
	        v.add(COAID);              //8
	        v.add(coaname);            //9
	        v.add(chargeID);           //10
	        v.add(cname);              //11	        
	        v.add(accname);            //12
	        v.add(DRAmount);           //13
	        v.add(CRAmount);           //14
	        v.add(description);        //15
	        v.add("");                 //16(status)	        
	        
	        expense_line_value.add(v);
	        
	        addLineForExpense();
		}
		if(source == p_productSearchField){
			
			p_productID = 0;
			if (value != null) {
				p_productID = Integer.parseInt(value.toString());
			}
			if(p_productID > 0){
				String uomname = "";
				Object[] uomObj = getUOMNameByProductID(p_productID);
		        uomname = (String) uomObj[1];
//				String uomname = getUOMNameByProductID(p_productID);
				p_UOMLabel.setValue(uomname);	
				
				if(p_costCenterID > 0) {
					BigDecimal rate = getRateByProductID(p_productID, p_costCenterID);
					if(rate != null) {
						p_rateField.setValue(rate);
					}
				}
			}
		}
		else if(source == p_qtyField) {
			
			Object drObj = p_qtyField.getValue();
			if (drObj != null)
				p_qty = new BigDecimal(drObj.toString().replace(",", ""));
			
			if(p_qty == null) p_qty = BigDecimal.ZERO;
			
			DecimalFormat df = new DecimalFormat("#,##0.00");
			
			Object drObj2 = p_rateField.getValue();
			if (drObj2 != null)
				p_rate = new BigDecimal(drObj2.toString().replace(",", ""));
			

			if(p_rate == null) p_rate = BigDecimal.ZERO;

			if(p_rate.compareTo(BigDecimal.ZERO) > 0 && p_qty.compareTo(BigDecimal.ZERO) > 0) {
				
				BigDecimal totalAmount = p_rate.multiply(p_qty);
				if(totalAmount == null) totalAmount = BigDecimal.ZERO;

				p_amountField.setValue(totalAmount);
				//p_amountField.setValue(df.format(totalAmount));
			}
		}
		else if(source == p_rateField) {
			
			Object drObj = p_rateField.getValue();
			if (drObj != null)
				p_rate = new BigDecimal(drObj.toString().replace(",", ""));
		
			if(p_rate == null) p_rate = BigDecimal.ZERO;
			
			if(p_rate.compareTo(BigDecimal.ZERO) > 0 && p_qty.compareTo(BigDecimal.ZERO) > 0) {
				BigDecimal totalAmount = p_rate.multiply(p_qty).setScale(2, RoundingMode.HALF_UP);
				if(totalAmount == null) totalAmount = BigDecimal.ZERO;
				p_amountField.setValue(totalAmount);
			}
		}
		
		else if(source == p_DRAmountField) {

			p_DRAmount = (BigDecimal) p_DRAmountField.getValue();
			p_CRAmount = BigDecimal.ZERO;
			
			if(p_DRAmount == null || p_CRAmount == null) return;
			
			if (p_DRAmount.compareTo(BigDecimal.ZERO) < 0 && p_CRAmount.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Credit Amount or Debit Amount.");
				return;
	        }
			
			if(p_periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Period.");
	        	p_DRAmountField.setValue(null);
				return;
	        }
	        if(p_costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Cost Center.");
	        	p_DRAmountField.setValue(null);
				return;
	        }
	        if(p_functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Function.");
	        	p_DRAmountField.setValue(null);				
	        	return;
	        }
	        if(p_departmentID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Department.");
	        	p_DRAmountField.setValue(null);				
	        	return;
	        }
	        if(p_chargeID <= 0 && p_COAID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select COA or Charge.");
	        	p_DRAmountField.setValue(null);
				return;
	        }
	        if(p_productID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Product.");
	        	p_DRAmountField.setValue(null);
				return;
	        }
	        if(p_qty.compareTo(BigDecimal.ZERO) <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please enter qty.");
	        	p_DRAmountField.setValue(null);
				return;
	        }

	        BigDecimal rate = p_DRAmount.divide(p_qty, 2, RoundingMode.HALF_UP);
	
	        String periodname = p_periodField.getSelectedItem() != null ? 
	        		            p_periodField.getSelectedItem().getLabel() : "";
	        String ccname = p_costCenterField.getSelectedItem() != null ? 
	                        p_costCenterField.getSelectedItem().getLabel() : "";
	        String fname = p_functionField.getSelectedItem() != null ? 
	                       p_functionField.getSelectedItem().getLabel() : "";
	        String departmentname = p_departmentField.getSelectedItem() != null ? 
	        		       p_departmentField.getSelectedItem().getLabel() : "";
	        String cname = p_chargeField.getSelectedItem() != null ? 
	                       p_chargeField.getSelectedItem().getLabel() : "";
	        String accname = p_accountNameLabel.getValue();
	        
	        String coaname = "";
	        Object[] p_coaObj = getIDandNameByID("c_elementValue", "Name", p_COAID);
	        coaname = (String) p_coaObj[1];
	        
	        String prodname = "";
	        Object[] p_productObj = getIDandNameByID("M_Product", "Name", p_productID);
	        prodname = (String) p_productObj[1];

	        String uomname = p_UOMLabel.getValue();
	        
	        String description = p_descriptionField.getValue() != null ?
	        		             p_descriptionField.getValue() : "";

	        removeDuplicatePurchaseLine(p_periodID, p_costCenterID, p_functionID, p_departmentID, p_COAID, p_chargeID, p_productID);
	        
	        Vector l = new Vector();
	        l.add(p_periodID);    //0
	        l.add(periodname);    //1
	        l.add(p_costCenterID);//2
	        l.add(ccname);        //3
	        l.add(p_functionID);  //4
	        l.add(fname);         //5
	        l.add(p_departmentID);//6
	        l.add(departmentname);//7
	        l.add(p_COAID);       //8
	        l.add(coaname);       //9
	        l.add(p_chargeID);    //10
	        l.add(cname);         //11
	        l.add(accname);       //12
	        l.add(p_productID);   //13
	        l.add(prodname);      //14
	        l.add(uomname);       //15
	        l.add(p_qty);		  //16
	        l.add(p_DRAmount);	  //17	
	        l.add(p_CRAmount);    //18
	        l.add(description);   //19
	        l.add(rate);          //20
	        l.add("");     //status 21
	        
	        purchase_line_value.add(l);
	        
	        addLineForPurchase();
		}
		
		else if(source == p_CRAmountField) {

			p_CRAmount = (BigDecimal) p_CRAmountField.getValue();
			p_DRAmount = BigDecimal.ZERO;
			
			if(p_DRAmount == null || p_CRAmount == null) return;
			
			if (p_DRAmount.compareTo(BigDecimal.ZERO) < 0 && p_CRAmount.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Credit Amount or Debit Amount.");
				return;
	        }
			
			if(p_periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Period.");
	        	p_CRAmountField.setValue(null);
				return;
	        }
	        if(p_costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Cost Center.");
	        	p_CRAmountField.setValue(null);
				return;
	        }
	        if(p_functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Function.");
	        	p_CRAmountField.setValue(null);			
	        	return;
	        }
	        if(p_departmentID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Department.");
	        	p_CRAmountField.setValue(null);			
	        	return;
	        }
	        if(p_chargeID <= 0 && p_COAID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select COA or Charge.");
	        	p_CRAmountField.setValue(null);
				return;
	        }
	        if(p_productID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Product.");
	        	p_CRAmountField.setValue(null);
				return;
	        }
	        if(p_qty.compareTo(BigDecimal.ZERO) <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please enter qty.");
	        	p_CRAmountField.setValue(null);
				return;
	        }
	        BigDecimal rate = p_CRAmount.divide(p_qty, 4, RoundingMode.HALF_UP);
	
	        String periodname = p_periodField.getSelectedItem() != null ? 
	        		            p_periodField.getSelectedItem().getLabel() : "";
	        String ccname = p_costCenterField.getSelectedItem() != null ? 
	                        p_costCenterField.getSelectedItem().getLabel() : "";
	        String fname = p_functionField.getSelectedItem() != null ? 
	                       p_functionField.getSelectedItem().getLabel() : "";
	        String departmentname = p_departmentField.getSelectedItem() != null ? 
	        		       p_departmentField.getSelectedItem().getLabel() : "";
	        String cname = p_chargeField.getSelectedItem() != null ? 
	                       p_chargeField.getSelectedItem().getLabel() : "";
	        String accname = p_accountNameLabel.getValue();
	        
	        String coaname = "";
	        Object[] p_coaObj = getIDandNameByID("c_elementValue", "Name", p_COAID);
	        coaname = (String) p_coaObj[1];
	        
	        String prodname = "";
	        Object[] p_productObj = getIDandNameByID("M_Product", "Name", p_productID);
	        prodname = (String) p_productObj[1];

	        String uomname = p_UOMLabel.getValue();	 
	        
	        String description = p_descriptionField.getValue() != null ?
		             p_descriptionField.getValue() : "";

	        removeDuplicatePurchaseLine(p_periodID, p_costCenterID, p_functionID, p_departmentID, p_COAID, p_chargeID, p_productID);
	        
	        Vector l = new Vector();
	        l.add(p_periodID);    //0
	        l.add(periodname);    //1
	        l.add(p_costCenterID);//2
	        l.add(ccname);        //3
	        l.add(p_functionID);  //4
	        l.add(fname);         //5
	        l.add(p_departmentID);//6
	        l.add(departmentname);//7
	        l.add(p_COAID);       //8
	        l.add(coaname);       //9
	        l.add(p_chargeID);    //10
	        l.add(cname);         //11
	        l.add(accname);       //12
	        l.add(p_productID);   //13
	        l.add(prodname);      //14
	        l.add(uomname);       //15
	        l.add(p_qty);		  //16
	        l.add(p_DRAmount);	  //17	
	        l.add(p_CRAmount);    //18
	        l.add(description);   //19
	        l.add(rate);          //20
	        l.add("");     //status 21
	        
	        purchase_line_value.add(l);
	        
	        addLineForPurchase();
		}
		
        if(source == prod_productSearchField){
			
			prod_productID = 0;
			if (value != null) {
				prod_productID = Integer.parseInt(value.toString());
			}
			if(prod_productID > 0){
				Object[] uomObj = getUOMNameByProductID(prod_productID);			
				String uomname = (String) uomObj[1];
				prod_UOMLabel.setValue(uomname);				
			}
			
			if(prod_costCenterID > 0 && prod_productID > 0) {

				try {
					getProductionDetailsLineData();
				}catch(Exception e1) {
					
				}
		    }
		}
		else if(source == prod_qtyField) {

			boolean is_bom = isBOM(prod_productID);
			if(!is_bom) {
				FDialog.warn(m_WindowNo, form, "Message", "This is not BOM product.");
				prod_qtyField.setValue(null);			
	        	return;
			}
			if(prod_periodID <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Period.");
				prod_qtyField.setValue(null);			
	        	return;
			}
			if(prod_costCenterID <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Cost Center.");
				prod_qtyField.setValue(null);			
	        	return;
			}
			prod_qty = (BigDecimal) prod_qtyField.getValue();
			
			ArrayList bomList = new ArrayList();
			if (bom_map.containsKey(prod_productID))
				bomList = (ArrayList) bom_map.get(prod_productID);
			
						
			WBudgetProductPopup ss = new WBudgetProductPopup(m_WindowNo, prod_costCenterID, prod_productID, prod_qty, bomList);
			
			ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
										
					if (ss.getList() != null && ss.getList().size() > 0) {
//						ordrLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: green");
						
						ArrayList newBom = ss.getList();
						
//						bom_List.addAll(newBom);
						bom_map.put(prod_productID, newBom);
						
						prod_totalDRAmount = Env.ZERO;
						prod_totalDRAmount = ss.getTotalDRAmount();
						
						prod_totalQty = Env.ZERO;
						prod_totalQty = ss.getTotalQty();
						prod_qtyField.setValue(prod_totalQty);
						
						Vector mainProductLine = new Vector();
						
						mainProductLine.add(prod_periodID);     //0
						mainProductLine.add(prod_costCenterID); //1
						mainProductLine.add(prod_functionID);   //2
						mainProductLine.add(prod_departmentID); //3
						mainProductLine.add(prod_productID);    //4
						mainProductLine.add(prod_totalDRAmount);//5
						mainProductLine.add(prod_totalQty);     //6
						mainProductLine.add(newBom.size());     //7						
						
						mainProduct_List.add(mainProductLine);
						
						addLineForProduction();						
					}
				}
			});
		}
        
      //=========== For Move
  		if(source == move_productSearchField){
  			
  			move_productID = 0;
  			if (value != null) {
  				move_productID = Integer.parseInt(value.toString());
  			}
  			if(move_productID > 0){
  				Object[] uomObj = getUOMNameByProductID(move_productID);
  				String uomname = (String) uomObj[1];
  				move_UOMLabel.setValue(uomname); 				  				 				
  			}
  			if(move_costCenterID > 0 && move_productID > 0) {
  				
  				BigDecimal rate = getRateByProductID(move_productID, move_costCenterID);
  				if(rate != null) move_rateField.setValue(rate);
  				
		    	old_move_data_id.clear();
		    	try {
		    		getMoveDetailsLineData();
		    	}catch(Exception ex) {
		    		
		    	}		    	
		    }
  		}
  		else if(source == move_qtyField) {
  			move_qty = (BigDecimal) move_qtyField.getValue();
  			if(move_qty == null || move_qty.compareTo(BigDecimal.ZERO) < 0) move_qty = BigDecimal.ZERO;
  		}
  		//====== Sales
  		if(source == sales_productSearchField){
			
			sales_productID = 0;
			if (value != null) {
				sales_productID = Integer.parseInt(value.toString());
			}		

			if(sales_costCenterID > 0 && sales_productID > 0) {
		    	
				BigDecimal price = getRateByProductID(sales_productID, sales_costCenterID);
				if(price != null) {
					sales_COGSRateField.setValue(price);
					sales_RevenueRateField.setValue(price);
				}										    	
		    }
		}
		else if(source == sales_qtyField) {
									
			sales_qty = (BigDecimal) sales_qtyField.getValue();
			if(sales_qty == null || sales_qty.compareTo(BigDecimal.ZERO) < 0) sales_qty = BigDecimal.ZERO;
			
			sales_COGSRate = (BigDecimal) sales_COGSRateField.getValue();
			if(sales_COGSRate == null || sales_COGSRate.compareTo(BigDecimal.ZERO) < 0) sales_COGSRate = BigDecimal.ZERO;			
			sales_DRAmountField.setValue(sales_qty.multiply(sales_COGSRate));
			
			sales_RevenueRate = (BigDecimal) sales_RevenueRateField.getValue();
			if(sales_RevenueRate == null || sales_RevenueRate.compareTo(BigDecimal.ZERO) < 0) sales_RevenueRate = BigDecimal.ZERO;						
			sales_CRAmountField.setValue(sales_qty.multiply(sales_RevenueRate));
			
//			if(sales_periodID <= 0) {
//	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Period.");
//	        	sales_DRAmountField.setValue(null);
//				return;
//	        }
//	        if(sales_costCenterID <= 0) {
//	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Cos Center.");
//	        	sales_DRAmountField.setValue(null);
//				return;
//	        }
//	        if(sales_functionID <= 0) {
//	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Function.");
//	        	sales_DRAmountField.setValue(null);
//				return;
//	        }
//	        if(sales_departmentID <= 0) {
//	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Department.");
//	        	sales_DRAmountField.setValue(null);
//				return;
//	        }
//	        if(sales_productID <= 0) {
//				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Product.");
//				sales_DRAmountField.setValue(null);		
//	        	return;
//			}
//
//	        BigDecimal price = getRateByProductID(sales_productID, sales_costCenterID);
//			
//	        sales_qty = (BigDecimal) sales_qtyField.getValue();
//			if(sales_qty == null || sales_qty.compareTo(BigDecimal.ZERO) < 0) sales_qty = BigDecimal.ZERO;
//		    if(sales_qty.compareTo(BigDecimal.ZERO) <= 0) {
//				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please Enter Qty.");
//				sales_DRAmountField.setValue(null);		
//	        	return;
//			}
//		    
//		    sales_CRAmount = sales_qty.multiply(sales_rate);
//			sales_CRAmountField.setValue(sales_CRAmount);
//			if (sales_CRAmount.compareTo(BigDecimal.ZERO) < 0) {
//				sales_DRAmountField.setValue(null);
//				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Credit Amount.");
//				return;
//	        }
//	        	        
//		    removeDuplicateSalesLine(sales_periodID, 
//		    		sales_costCenterID, sales_functionID, sales_departmentID, sales_productID, sales_bpartnerID);
//		    
//		    Vector l = new Vector();
//		    
//		    l.add(sales_periodID);      //0
//		    l.add(sales_costCenterID);  //1
//		    l.add(sales_functionID);    //2
//		    l.add(sales_departmentID);  //3
//		    l.add(sales_productID);     //4
//		    l.add(sales_qty);           //5
//		    l.add(sales_rate);          //6
//		    l.add(sales_bpartnerID);    //7
//		    l.add(sales_DRAmount);      //8
//		    l.add(sales_CRAmount);      //9
//		    l.add(price);               //10
//		    l.add(sales_descriptionField.getValue());//11
//		    
//		    sales_List.add(l);
//		    
//		    addLineForSales();
		}
		else if(source == sales_COGSRateField) {
			
			sales_COGSRate = (BigDecimal) sales_COGSRateField.getValue();
			if(sales_COGSRate == null) sales_COGSRate = Env.ZERO;
			
			sales_qty = (BigDecimal) sales_qtyField.getValue();
			if(sales_qty == null) sales_qty = Env.ZERO;
			
			sales_DRAmountField.setValue(sales_COGSRate.multiply(sales_qty));
			
			sales_RevenueRate = (BigDecimal) sales_RevenueRateField.getValue();
			if(sales_RevenueRate == null) sales_RevenueRate = Env.ZERO;
			if(sales_RevenueRate.compareTo(BigDecimal.ZERO) > 0) {
		        
			        if(sales_periodID <= 0) {
			        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Period.");
			        	sales_CRAmountField.setValue(null);
						return;
			        }
			        if(sales_costCenterID <= 0) {
			        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Cos Center.");
			        	sales_CRAmountField.setValue(null);
						return;
			        }
			        if(sales_functionID <= 0) {
			        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Function.");
			        	sales_CRAmountField.setValue(null);
						return;
			        }
			        if(sales_departmentID <= 0) {
			        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Department.");
			        	sales_CRAmountField.setValue(null);
						return;
			        }
			        if(sales_productID <= 0) {
						FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Product.");
						sales_CRAmountField.setValue(null);		
			        	return;
					}
		        
			        //BigDecimal price = getRateByProductID(sales_productID, sales_costCenterID);
			        
			        sales_qty = (BigDecimal) sales_qtyField.getValue();
					if(sales_qty == null || sales_qty.compareTo(BigDecimal.ZERO) == 0) sales_qty = BigDecimal.ZERO;
				    if(sales_qty.compareTo(BigDecimal.ZERO) <= 0) {
						FDialog.warn(m_WindowNo, form, "FillMandatory", "Please Enter Qty.");
						sales_CRAmountField.setValue(null);		
			        	return;
					}
				    sales_DRAmount = sales_qty.multiply(sales_COGSRate);
					sales_DRAmountField.setValue(sales_DRAmount);
					if (sales_DRAmount.compareTo(BigDecimal.ZERO) == 0) {
						sales_DRAmountField.setValue(null);
						FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Dabit Amount.");
						return;
			        }
				
				    sales_CRAmount = sales_qty.multiply(sales_RevenueRate);
					sales_CRAmountField.setValue(sales_CRAmount);
					if (sales_CRAmount.compareTo(BigDecimal.ZERO) == 0) {
						sales_DRAmountField.setValue(null);
						FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Credit Amount.");
						return;
			        }
			        	        
				    removeDuplicateSalesLine(sales_periodID, 
				    		sales_costCenterID, sales_functionID, sales_departmentID, sales_productID, sales_bpartnerID);
				    
				    Vector l = new Vector();
			    
				    l.add(sales_periodID);      //0
				    l.add(sales_costCenterID);  //1
				    l.add(sales_functionID);    //2
				    l.add(sales_departmentID);  //3
				    l.add(sales_productID);     //4
				    l.add(sales_qty);           //5
				    l.add(sales_COGSRate);      //6
				    l.add(sales_bpartnerID);    //7
				    l.add(sales_DRAmount);      //8
				    l.add(sales_CRAmount);      //9
				    l.add(sales_RevenueRate);   //10
				    l.add(sales_descriptionField.getValue());//11
				    
				    sales_List.add(l);
				    
				    addLineForSales();
				}
		}
		else if(source == sales_RevenueRateField) {
			
			sales_RevenueRate = (BigDecimal) sales_RevenueRateField.getValue();
			
			if(sales_RevenueRate == null || sales_RevenueRate.compareTo(BigDecimal.ZERO) < 0) {
				sales_RevenueRate = BigDecimal.ZERO;
			}else {
										        
		        if(sales_periodID <= 0) {
		        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Period.");
		        	sales_CRAmountField.setValue(null);
					return;
		        }
		        if(sales_costCenterID <= 0) {
		        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Cos Center.");
		        	sales_CRAmountField.setValue(null);
					return;
		        }
		        if(sales_functionID <= 0) {
		        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Function.");
		        	sales_CRAmountField.setValue(null);
					return;
		        }
		        if(sales_departmentID <= 0) {
		        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Department.");
		        	sales_CRAmountField.setValue(null);
					return;
		        }
		        if(sales_productID <= 0) {
					FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Product.");
					sales_CRAmountField.setValue(null);		
		        	return;
				}
		        
		        //BigDecimal price = getRateByProductID(sales_productID, sales_costCenterID);
		        
		        sales_qty = (BigDecimal) sales_qtyField.getValue();
				if(sales_qty == null || sales_qty.compareTo(BigDecimal.ZERO) == 0) sales_qty = BigDecimal.ZERO;
			    if(sales_qty.compareTo(BigDecimal.ZERO) <= 0) {
					FDialog.warn(m_WindowNo, form, "FillMandatory", "Please Enter Qty.");
					sales_CRAmountField.setValue(null);		
		        	return;
				}
			    sales_DRAmount = sales_qty.multiply(sales_COGSRate);
				sales_DRAmountField.setValue(sales_DRAmount);
				if (sales_DRAmount.compareTo(BigDecimal.ZERO) == 0) {
					sales_DRAmountField.setValue(null);
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Dabit Amount.");
					return;
		        }
				
			    sales_CRAmount = sales_qty.multiply(sales_RevenueRate);
				sales_CRAmountField.setValue(sales_CRAmount);
				if (sales_CRAmount.compareTo(BigDecimal.ZERO) == 0) {
					sales_DRAmountField.setValue(null);
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Credit Amount.");
					return;
		        }
		        	        
			    removeDuplicateSalesLine(sales_periodID, 
			    		sales_costCenterID, sales_functionID, sales_departmentID, sales_productID, sales_bpartnerID);
			    
			    Vector l = new Vector();
			    
			    l.add(sales_periodID);      //0
			    l.add(sales_costCenterID);  //1
			    l.add(sales_functionID);    //2
			    l.add(sales_departmentID);  //3
			    l.add(sales_productID);     //4
			    l.add(sales_qty);           //5
			    l.add(sales_COGSRate);      //6
			    l.add(sales_bpartnerID);    //7
			    l.add(sales_DRAmount);      //8
			    l.add(sales_CRAmount);      //9
			    l.add(sales_RevenueRate);   //10
			    l.add(sales_descriptionField.getValue());//11
			    
			    sales_List.add(l);
			    
			    addLineForSales();
			}						
		}
		else if(source == sales_CRAmountField) {
			
			sales_CRAmount = BigDecimal.ZERO;
			sales_DRAmount = Env.ZERO;
			sales_CRAmount = (BigDecimal) sales_CRAmountField.getValue();
			sales_DRAmount = (BigDecimal) sales_DRAmountField.getValue();
			
			if(sales_DRAmount == null || sales_CRAmount == null) {
				return;
			}
			
			if (sales_CRAmount.compareTo(BigDecimal.ZERO) == 0 && sales_DRAmount.compareTo(BigDecimal.ZERO) == 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Credit Amount or Debit Amount.");
				sales_CRAmountField.setValue(null);
				return;
	        }
	        
	        if(sales_periodID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Period.");
	        	sales_CRAmountField.setValue(null);
				return;
	        }
	        if(sales_costCenterID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Cos Center.");
	        	sales_CRAmountField.setValue(null);
				return;
	        }
	        if(sales_functionID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Function.");
	        	sales_CRAmountField.setValue(null);
				return;
	        }
	        if(sales_departmentID <= 0) {
	        	FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Department.");
	        	sales_CRAmountField.setValue(null);
				return;
	        }
	        if(sales_productID <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please select Product.");
				sales_selling_rateField.setValue(null);			
	        	return;
			}

	        //BigDecimal price = getRateByProductID(sales_productID, sales_costCenterID);
	        
	        sales_qty = (BigDecimal) sales_qtyField.getValue();
			if(sales_qty == null || sales_qty.compareTo(BigDecimal.ZERO) < 0) sales_qty = BigDecimal.ZERO;
		    if(sales_qty.compareTo(BigDecimal.ZERO) <= 0) {
				FDialog.warn(m_WindowNo, form, "FillMandatory", "Please Enter Qty.");
				sales_CRAmountField.setValue(null);			
	        	return;
			}
		    
		    sales_COGSRate = (BigDecimal) sales_COGSRateField.getValue();
		    if(sales_COGSRate == null || sales_COGSRate.compareTo(BigDecimal.ZERO) < 0 ) {
		    	sales_COGSRate = BigDecimal.ZERO;
			}
		    
		    sales_RevenueRate = (BigDecimal) sales_RevenueRateField.getValue();
		    if(sales_RevenueRate == null || sales_RevenueRate.compareTo(BigDecimal.ZERO) < 0 ) {
		    	sales_RevenueRate = BigDecimal.ZERO;
			}
	        	        
		    removeDuplicateSalesLine(sales_periodID, 
		    		sales_costCenterID, sales_functionID, sales_departmentID, sales_productID, sales_bpartnerID);
		    
		    Vector l = new Vector();
		    
		    l.add(sales_periodID);      //0
		    l.add(sales_costCenterID);  //1
		    l.add(sales_functionID);    //2
		    l.add(sales_departmentID);  //3
		    l.add(sales_productID);     //4
		    l.add(sales_qty);           //5
		    l.add(sales_COGSRate);      //6
		    l.add(sales_bpartnerID);    //7
		    l.add(sales_DRAmount);      //8
		    l.add(sales_CRAmount);      //9
		    l.add(sales_RevenueRate);  //10
		    l.add(sales_descriptionField.getValue());//11
		    
		    sales_List.add(l);
		    
		    addLineForSales();
		}
		
	}	//valueChange
		
	private void dynParameter() throws Exception 
	{
		Properties ctx = Env.getCtx();
		
		int AD_Column_ID = 1402;
		MLookup lookupP = MLookupFactory.get (Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID, DisplayType.Search);
		p_productSearchField = new WSearchEditor("M_Product_ID", true, false, true, lookupP);
		p_productSearchField.addValueChangeListener(this);
		
		prod_productSearchField = new WSearchEditor("M_Product_ID", true, false, true, lookupP);
		prod_productSearchField.addValueChangeListener(this);
		
		move_productSearchField = new WSearchEditor("M_Product_ID", true, false, true, lookupP);
		move_productSearchField.addValueChangeListener(this);
		
		sales_productSearchField = new WSearchEditor("M_Product_ID", true, false, true, lookupP);
		sales_productSearchField.addValueChangeListener(this);

	}
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private void createSelectionPanel()
	{
		form.getChildren().clear();
		form.appendChild(grpSelectionPanel);
		form.appendChild(tabbedPane);

		tabbedPane.appendChild(tabs);
		tabbedPane.appendChild(tabpanels);

		addTabPanel();
		addPartPanel();
		
		grpSelectionPanel.setStyle("background-color: #f0eeff");
				
		
		confirmPanel.setEnabled("Ok", true);

	}
		
		
	private Tab part1Tab_h = new Tab();
	private Tab part2Tab_h = new Tab();
	private Tab part3Tab_h = new Tab();
	private Tab part4Tab_h = new Tab();
	private Tab part5Tab_h = new Tab();

	private Tabpanel part1Tab = new Tabpanel();
	private Tabpanel part2Tab = new Tabpanel();
	private Tabpanel part3Tab = new Tabpanel();
	private Tabpanel part4Tab = new Tabpanel();
	private Tabpanel part5Tab = new Tabpanel();


	private void addTabPanel() {

		part1Tab_h.addEventListener(Events.ON_SELECT, this);
		part1Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 1: EXPENSE").replaceAll("[&]", ""));
		part1Tab_h.setStyle("font-weight:bold");

		part2Tab_h.addEventListener(Events.ON_SELECT, this);
		part2Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 2: PURCHASE").replaceAll("[&]", ""));
		part2Tab_h.setStyle("font-weight:bold");
		
		part3Tab_h.addEventListener(Events.ON_SELECT, this);
		part3Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 3: PRODUCTION").replaceAll("[&]", ""));
		part3Tab_h.setStyle("font-weight:bold");
		
		part4Tab_h.addEventListener(Events.ON_SELECT, this);
		part4Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 4: MOVE").replaceAll("[&]", ""));
		part4Tab_h.setStyle("font-weight:bold");
		
		part5Tab_h.addEventListener(Events.ON_SELECT, this);
		part5Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 5: SALES").replaceAll("[&]", ""));
		part5Tab_h.setStyle("font-weight:bold");

		tabs.appendChild(part1Tab_h);
		tabs.appendChild(part2Tab_h);
		tabs.appendChild(part3Tab_h);
		tabs.appendChild(part4Tab_h);
		tabs.appendChild(part5Tab_h);


		// tabpanels // sequence maintain
		tabpanels.appendChild(part1Tab);
		tabpanels.appendChild(part2Tab);
		tabpanels.appendChild(part3Tab);
		tabpanels.appendChild(part4Tab);
		tabpanels.appendChild(part5Tab);

	}
	
	private void addPartPanel() {
		noteDetailsMap.clear();
		addPart1();
		addPart2();
		addPart3();
		addPart4();
		addPart5();
		addTotalAmtBox();
	}
	
	private Groupbox grpSelectionPanel1 = new Groupbox();
	private Panel parameterPanel1 = new Panel();

	private void addPart1() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel1.getChildren().clear();
		Caption c1 = new Caption("EXPENSE INFO");
		grpSelectionPanel1.appendChild(c1);
		grpSelectionPanel1.appendChild(parameterPanel1);
		parameterPanel1.appendChild(parameterLayout);
		part1Tab.appendChild(grpSelectionPanel1);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		Label t = new Label("Period");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		periodField.setRows(1);
		periodField.setMold("select");
		KeyNamePair[] periodFieldKeyNamePair = getPeriod();
		for (int i = 0; i < periodFieldKeyNamePair.length; i++) {
			periodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);
		}
		row1.appendCellChild(periodField, 4);
		periodField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(periodField, "100%");
		

		t = new Label("Cost Center");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		costCenterField.setRows(1);
		costCenterField.setMold("select");
		KeyNamePair[] costCenterFieldKeyNamePair = getCostCenter();
		for (int i = 0; i < costCenterFieldKeyNamePair.length; i++) {
			costCenterField.appendItem(costCenterFieldKeyNamePair[i].getName(), costCenterFieldKeyNamePair[i]);
		}
		row1.appendCellChild(costCenterField, 4);
		costCenterField.setEnabled(false);
		costCenterField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(costCenterField, "100%");
	
		t = new Label("Function");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		functionField.setRows(1);
		functionField.setMold("select");
		KeyNamePair[] functionFieldKeyNamePair = getFunction();
		for (int i = 0; i < functionFieldKeyNamePair.length; i++) {
			functionField.appendItem(functionFieldKeyNamePair[i].getName(), functionFieldKeyNamePair[i]);
		}
		row1.appendCellChild(functionField, 4);
		functionField.setEnabled(false);
		functionField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(functionField, "100%");
		
		
		
		t = new Label("Department"); // value come base on function
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		departmentField.setRows(1);
		departmentField.setMold("select");
		KeyNamePair[] departmentFieldKeyNamePair = getDepartment(functionID);
		for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
			departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(departmentField, 4);
		departmentField.setEnabled(false);
		departmentField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(departmentField, "100%");
		
		

		t = new Label("COA");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		COAField.setRows(1);
		COAField.setMold("select");
		KeyNamePair[] COAFieldKeyNamePair = getCOA();
		for (int i = 0; i < COAFieldKeyNamePair.length; i++) {
			COAField.appendItem(COAFieldKeyNamePair[i].getName(), COAFieldKeyNamePair[i]);
		}
		row1.appendCellChild(COAField, 4);
		COAField.setEnabled(false);
		COAField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(COAField, "100%");
		

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");
		
		t = new Label("Charge");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		chargeField.setRows(1);
		chargeField.setMold("select");
		KeyNamePair[] chargeFieldKeyNamePair = getCharge();
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++) {
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}
		row1.appendCellChild(chargeField, 4);
		chargeField.setEnabled(false);
		chargeField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(chargeField, "100%");
				


		t = new Label("Account Name");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		accountNameLabel.setValue(" ");
		row1.appendCellChild(accountNameLabel, 4);
		ZKUpdateUtil.setWidth(accountNameLabel, "100%");


		t = new Label("DR Amount");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(DRAmountField.getComponent(), 4);
		DRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(DRAmountField.getComponent(), "100%");
		

		t = new Label("CR Amount");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(CRAmountField.getComponent(), 4);
		CRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(CRAmountField.getComponent(), "100%");
		
		
		impExpenseInfoBtn.addEventListener(Events.ON_UPLOAD, this);
		impExpenseInfoBtn.setUpload("true,maxsize=-1,native");
		row1.appendCellChild(impExpenseInfoBtn, 8);
		ZKUpdateUtil.setWidth(impExpenseInfoBtn, "100%");
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");
		
		t = new Label("Description");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(descriptionField, 28);
		ZKUpdateUtil.setWidth(descriptionField, "100%");
		
		deleteAllExpenseInfoBtn.addEventListener(Events.ON_CLICK, this);
		row1.appendCellChild(deleteAllExpenseInfoBtn, 8);
		ZKUpdateUtil.setWidth(deleteAllExpenseInfoBtn, "100%");
		
	}//addPart1

	private Groupbox grpSelectionPanel2 = new Groupbox();
	Panel parameterPanel2 = new Panel();

	private void addPart2() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel2.getChildren().clear();
		Caption c1 = new Caption("PURCHASE INFO");
		grpSelectionPanel2.appendChild(c1);
		grpSelectionPanel2.appendChild(parameterPanel2);
		parameterPanel2.appendChild(parameterLayout);
		part2Tab.appendChild(grpSelectionPanel2);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		
		
		Label t = new Label("Period");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		p_periodField.setRows(1);
		p_periodField.setMold("select");
		KeyNamePair[] periodFieldKeyNamePair = getPeriod();
		for (int i = 0; i < periodFieldKeyNamePair.length; i++) {
			p_periodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);
		}
		row1.appendCellChild(p_periodField, 4);
		p_periodField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(p_periodField, "100%");
		

		t = new Label("Cost Center");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		p_costCenterField.setRows(1);
		p_costCenterField.setMold("select");
		p_costCenterField.removeAllItems();
		KeyNamePair[] costCenterFieldKeyNamePair = getCostCenter();
		for (int i = 0; i < costCenterFieldKeyNamePair.length; i++) {
			p_costCenterField.appendItem(costCenterFieldKeyNamePair[i].getName(), costCenterFieldKeyNamePair[i]);
		}
		row1.appendCellChild(p_costCenterField, 4);
		p_costCenterField.setEnabled(false);
		p_costCenterField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(p_costCenterField, "100%");
		

		t = new Label("Function");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		p_functionField.setRows(1);
		p_functionField.setMold("select");
		p_functionField.removeAllItems();
		KeyNamePair[] functionFieldKeyNamePair = getFunction();
		for (int i = 0; i < functionFieldKeyNamePair.length; i++) {
			p_functionField.appendItem(functionFieldKeyNamePair[i].getName(), functionFieldKeyNamePair[i]);
		}
		row1.appendCellChild(p_functionField, 4);
		p_functionField.setEnabled(false);
		p_functionField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(p_functionField, "100%");
		
		
		t = new Label("Department"); // value come base on function
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		p_departmentField.setRows(1);
		p_departmentField.setMold("select");
		KeyNamePair[] departmentFieldKeyNamePair = getDepartment(p_functionID);
		for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
			p_departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(p_departmentField, 4);
		p_departmentField.setEnabled(false);
		p_departmentField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(p_departmentField, "100%");

		
		t = new Label("COA");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		p_COAField.setRows(1);
		p_COAField.setMold("select");
		KeyNamePair[] COAFieldKeyNamePair = getCOA();
		for (int i = 0; i < COAFieldKeyNamePair.length; i++) {
			p_COAField.appendItem(COAFieldKeyNamePair[i].getName(), COAFieldKeyNamePair[i]);
		}
		row1.appendCellChild(p_COAField, 4);
		p_COAField.setEnabled(false);
		p_COAField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(p_COAField, "100%");
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Charge");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		p_chargeField.setRows(1);
		p_chargeField.setMold("select");
		p_chargeField.removeAllItems();
		KeyNamePair[] chargeFieldKeyNamePair = getCharge();
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++) {
			p_chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}
		row1.appendCellChild(p_chargeField, 4);
		p_chargeField.setEnabled(false);
		p_chargeField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(p_chargeField, "100%");

		
		
		t = new Label("Account Name");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		p_accountNameLabel.setValue(" ");
		row1.appendCellChild(p_accountNameLabel, 4);
		ZKUpdateUtil.setWidth(p_accountNameLabel, "100%");
		
		t = new Label("Product");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		p_productSearchField.setReadWrite(false);
		row1.appendCellChild(p_productSearchField.getComponent(), 4);
		ZKUpdateUtil.setWidth(p_productSearchField.getComponent(), "100%");
		
		t = new Label("UOM");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(p_UOMLabel, 4);
		ZKUpdateUtil.setWidth(p_UOMLabel, "100");
		
		impPurchaseInfoBtn.addEventListener(Events.ON_UPLOAD, this);
		impPurchaseInfoBtn.setUpload("true,maxsize=-1,native");
		row1.appendCellChild(impPurchaseInfoBtn, 8);
		ZKUpdateUtil.setWidth(impPurchaseInfoBtn, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		
		t = new Label("Qty");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(p_qtyField.getComponent(), 4);
		p_qtyField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(p_qtyField.getComponent(), "100");
		
		t = new Label("Rate");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(p_rateField.getComponent(), 4);
		p_rateField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(p_rateField.getComponent(), "100");
		
		t = new Label("Amount");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(p_amountField.getComponent(), 4);
		p_amountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(p_amountField.getComponent(), "100");
		
		t = new Label("DR Amount");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(p_DRAmountField.getComponent(), 4);
		p_DRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(p_DRAmountField.getComponent(), "100");
		
		t = new Label("CR Amount");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(p_CRAmountField.getComponent(), 4);
		p_CRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(p_CRAmountField.getComponent(), "100");
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");
		
		t = new Label("Description");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(p_descriptionField, 28);
		ZKUpdateUtil.setWidth(p_descriptionField, "100%");
		
		deleteAllPurchaseInfoBtn.addEventListener(Events.ON_CLICK, this);
		row1.appendCellChild(deleteAllPurchaseInfoBtn, 8);
		ZKUpdateUtil.setWidth(deleteAllPurchaseInfoBtn, "100%");
	}//addPart2
	
	private void addTotalAmtBox() {//only for purchase
		
		grpTotal.getChildren().clear();
		TotalRows.getChildren().clear();
		
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
//		TotalLabel.setStyle("font-weight: bold");
		
		Label t = new Label("TOTAL DR AMOUNT:");
		TotalRow.appendCellChild(t.rightAlign(), 2);
		TotalRow.appendCellChild(totalDrAmountField.getComponent(), 2);
		
//		budgetAmountTotalLabel.setStyle("font-weight: bold");
		t = new Label("Total CR AMOUNT");
		TotalRow.appendCellChild(t.rightAlign(), 2);
		TotalRow.appendCellChild(totalCrAmountField.getComponent(), 2);
		
		t = new Label("DIFFERENCE");
		t.setStyle("color: red; font-weight: bold;");
		TotalRow.appendCellChild(t.rightAlign(), 2);
		TotalRow.appendCellChild(differenceAmountField.getComponent(), 2);

		
		t = new Label();
		TotalRow.appendCellChild(t.rightAlign(), 5);
		
		
	}//addTotalAmtBox
	
	private Groupbox grpSelectionPanel3 = new Groupbox();
	Panel parameterPanel3 = new Panel();

	private void addPart3() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel3.getChildren().clear();
		Caption c1 = new Caption("PRODUCT INFO");
		grpSelectionPanel3.appendChild(c1);
		grpSelectionPanel3.appendChild(parameterPanel3);
		parameterPanel3.appendChild(parameterLayout);
		part3Tab.appendChild(grpSelectionPanel3);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		
		
		Label t = new Label("Period");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		prod_periodField.setRows(1);
		prod_periodField.setMold("select");
		KeyNamePair[] periodFieldKeyNamePair = getPeriod();
		for (int i = 0; i < periodFieldKeyNamePair.length; i++) {
			prod_periodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);
		}
		row1.appendCellChild(prod_periodField, 4);
		prod_periodField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(prod_periodField, "100%");
		

		t = new Label("Cost Center");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		prod_costCenterField.setRows(1);
		prod_costCenterField.setMold("select");
		prod_costCenterField.removeAllItems();
		KeyNamePair[] costCenterFieldKeyNamePair = getCostCenter();
		for (int i = 0; i < costCenterFieldKeyNamePair.length; i++) {
			prod_costCenterField.appendItem(costCenterFieldKeyNamePair[i].getName(), costCenterFieldKeyNamePair[i]);
		}
		row1.appendCellChild(prod_costCenterField, 4);
		prod_costCenterField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(prod_costCenterField, "100%");
		

		t = new Label("Function");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		prod_functionField.setRows(1);
		prod_functionField.setMold("select");
		prod_functionField.removeAllItems();
		KeyNamePair[] functionFieldKeyNamePair = getFunction();
		for (int i = 0; i < functionFieldKeyNamePair.length; i++) {
			prod_functionField.appendItem(functionFieldKeyNamePair[i].getName(), functionFieldKeyNamePair[i]);
		}
		row1.appendCellChild(prod_functionField, 4);
		prod_functionField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(prod_functionField, "100%");
		
		
		t = new Label("Department"); // value come base on function
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		prod_departmentField.setRows(1);
		prod_departmentField.setMold("select");
		KeyNamePair[] departmentFieldKeyNamePair = getDepartment(prod_functionID);
		for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
			prod_departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(prod_departmentField, 4);
		prod_departmentField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(prod_departmentField, "100%");
				
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");
		

		t = new Label("Produce Product");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(prod_productSearchField.getComponent(), 4);
		ZKUpdateUtil.setWidth(prod_productSearchField.getComponent(), "100%");
		
		t = new Label("UOM");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(prod_UOMLabel, 4);
		ZKUpdateUtil.setWidth(prod_UOMLabel, "100");
						
		
		t = new Label("Qty");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(prod_qtyField.getComponent(), 4);
		prod_qtyField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(prod_qtyField.getComponent(), "100");		
		
		
		impProductionInfoBtn.addEventListener(Events.ON_UPLOAD, this);
		impProductionInfoBtn.setUpload("true,maxsize=-1,native");
		row1.appendCellChild(impProductionInfoBtn, 8);
		ZKUpdateUtil.setWidth(impProductionInfoBtn, "100%");

		
	}//addPart3
	
	private Groupbox grpSelectionPanel4 = new Groupbox();
	Panel parameterPanel4 = new Panel();

	private void addPart4() {		
		
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel4.getChildren().clear();
		Caption c1 = new Caption("MOVE INFO");
		grpSelectionPanel4.appendChild(c1);
		grpSelectionPanel4.appendChild(parameterPanel4);
		parameterPanel4.appendChild(parameterLayout);
		part4Tab.appendChild(grpSelectionPanel4);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		
		
		Label t = new Label("Period");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		move_periodField.setRows(1);
		move_periodField.setMold("select");
		KeyNamePair[] periodFieldKeyNamePair = getPeriod();
		for (int i = 0; i < periodFieldKeyNamePair.length; i++) {
			move_periodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);
		}
		row1.appendCellChild(move_periodField, 4);
		move_periodField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(move_periodField, "100%");


		t = new Label("Cost Center");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		move_costCenterField.setRows(1);
		move_costCenterField.setMold("select");
		move_costCenterField.removeAllItems();
		KeyNamePair[] costCenterFieldKeyNamePair = getCostCenter();
		for (int i = 0; i < costCenterFieldKeyNamePair.length; i++) {
			move_costCenterField.appendItem(costCenterFieldKeyNamePair[i].getName(), costCenterFieldKeyNamePair[i]);
		}
		row1.appendCellChild(move_costCenterField, 4);
		move_costCenterField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(move_costCenterField, "100%");
		

		t = new Label("Function");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		move_functionField.setRows(1);
		move_functionField.setMold("select");
		move_functionField.removeAllItems();
		KeyNamePair[] functionFieldKeyNamePair = getFunction();
		for (int i = 0; i < functionFieldKeyNamePair.length; i++) {
			move_functionField.appendItem(functionFieldKeyNamePair[i].getName(), functionFieldKeyNamePair[i]);
		}
		row1.appendCellChild(move_functionField, 4);
		move_functionField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(move_functionField, "100%");
						
		
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		
		t = new Label("Product");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(move_productSearchField.getComponent(), 4);
		ZKUpdateUtil.setWidth(move_productSearchField.getComponent(), "100%");
		
		t = new Label("UOM");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(move_UOMLabel, 4);
		ZKUpdateUtil.setWidth(move_UOMLabel, "100");
		
		
		t = new Label("Department"); // value come base on function
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		move_departmentField.setRows(1);
		move_departmentField.setMold("select");
		KeyNamePair[] departmentFieldKeyNamePair = getDepartment(move_functionID);
		for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
			move_departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(move_departmentField, 4);
		move_departmentField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(move_departmentField, "100%");
		


		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		
		t = new Label("Qty");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(move_qtyField.getComponent(), 4);
		move_qtyField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(move_qtyField.getComponent(), "100");	
		
		t = new Label("Rate");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(move_rateField.getComponent(), 4);
		move_rateField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(move_rateField.getComponent(), "100");
		
		t = new Label("To Cost Center");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		move_to_costCenterField.setRows(1);
		move_to_costCenterField.setMold("select");
		move_to_costCenterField.removeAllItems();
		KeyNamePair[] costCenterFieldKeyNamePair2 = getCostCenter();
		for (int i = 0; i < costCenterFieldKeyNamePair2.length; i++) {
			move_to_costCenterField.appendItem(costCenterFieldKeyNamePair2[i].getName(), costCenterFieldKeyNamePair2[i]);
		}
		row1.appendCellChild(move_to_costCenterField, 4);
		move_to_costCenterField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(move_to_costCenterField, "100%");
		
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");
		
		t = new Label("Description");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(move_descriptionField, 16);
		ZKUpdateUtil.setWidth(move_descriptionField, "100%");
		
		impMoveInfoBtn.addEventListener(Events.ON_UPLOAD, this);
		impMoveInfoBtn.setUpload("true,maxsize=-1,native");
		row1.appendCellChild(impMoveInfoBtn, 4);
		ZKUpdateUtil.setWidth(impMoveInfoBtn, "100%");
						
		
	}//addPart4
	
	private Groupbox grpSelectionPanel5 = new Groupbox();
	Panel parameterPanel5 = new Panel();

	private void addPart5() {		
		
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel5.getChildren().clear();
		Caption c1 = new Caption("SALES INFO");
		grpSelectionPanel5.appendChild(c1);
		grpSelectionPanel5.appendChild(parameterPanel5);
		parameterPanel5.appendChild(parameterLayout);
		part5Tab.appendChild(grpSelectionPanel5);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		

		Label t = new Label("Period");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		sales_periodField.setRows(1);
		sales_periodField.setMold("select");
		KeyNamePair[] periodFieldKeyNamePair = getPeriod();
		for (int i = 0; i < periodFieldKeyNamePair.length; i++) {
			sales_periodField.appendItem(periodFieldKeyNamePair[i].getName(), periodFieldKeyNamePair[i]);
		}
		row1.appendCellChild(sales_periodField, 4);
		sales_periodField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(sales_periodField, "100%");

		
		t = new Label("Cost Center");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		sales_costCenterField.setRows(1);
		sales_costCenterField.setMold("select");
		sales_costCenterField.removeAllItems();
		KeyNamePair[] costCenterFieldKeyNamePair = getCostCenter();
		for (int i = 0; i < costCenterFieldKeyNamePair.length; i++) {
			sales_costCenterField.appendItem(costCenterFieldKeyNamePair[i].getName(), costCenterFieldKeyNamePair[i]);
		}
		row1.appendCellChild(sales_costCenterField, 4);
		sales_costCenterField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(sales_costCenterField, "100%");
		

		t = new Label("Function");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		sales_functionField.setRows(1);
		sales_functionField.setMold("select");
		sales_functionField.removeAllItems();
		KeyNamePair[] functionFieldKeyNamePair = getFunction();
		for (int i = 0; i < functionFieldKeyNamePair.length; i++) {
			sales_functionField.appendItem(functionFieldKeyNamePair[i].getName(), functionFieldKeyNamePair[i]);
		}
		row1.appendCellChild(sales_functionField, 4);
		sales_functionField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(sales_functionField, "100%");
		
		
		
		
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("BPartner");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		
		
		sales_bpartnerField.setRows(1);
		sales_bpartnerField.setMold("select");
		KeyNamePair[] bpartnerFieldKeyNamePair = getBPartner();
		for (int i = 0; i < bpartnerFieldKeyNamePair.length; i++) {
			sales_bpartnerField.appendItem(bpartnerFieldKeyNamePair[i].getName(), bpartnerFieldKeyNamePair[i]);
		}
		row1.appendCellChild(sales_bpartnerField, 4);
		sales_bpartnerField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(sales_bpartnerField, "100%");
		
		
		t = new Label("Product");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(sales_productSearchField.getComponent(), 4);
		ZKUpdateUtil.setWidth(sales_productSearchField.getComponent(), "100%");
		
//		t = new Label("UOM");
//		row1.appendCellChild(t, 4);
//		t.setStyle("font-weight:bold");
//		row1.appendCellChild(move_UOMLabel, 4);
//		ZKUpdateUtil.setWidth(move_UOMLabel, "100");
		
		
		
		t = new Label("Department");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		sales_departmentField.setRows(1);
		sales_departmentField.setMold("select");
		KeyNamePair[] departmentFieldKeyNamePair = getDepartment(sales_functionID);
		for (int i = 0; i < departmentFieldKeyNamePair.length; i++) {
			sales_departmentField.appendItem(departmentFieldKeyNamePair[i].getName(), departmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(sales_departmentField, 4);
		sales_departmentField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(sales_departmentField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		
		t = new Label("Qty");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(sales_qtyField.getComponent(), 4);
		sales_qtyField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(sales_qtyField.getComponent(), "100");	
		
		
		t = new Label("COGS Rate");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(sales_COGSRateField.getComponent(), 4);
		sales_COGSRateField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(sales_COGSRateField.getComponent(), "100");
		
		
		t = new Label("DR Amount");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(sales_DRAmountField.getComponent(), 4);
		sales_DRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(sales_DRAmountField.getComponent(), "100");
		
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");
		
		t = new Label("");
		row1.appendCellChild(t, 8);
		
		t = new Label("Revenue Rate");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(sales_RevenueRateField.getComponent(), 4);
		sales_RevenueRateField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(sales_RevenueRateField.getComponent(), "100");
				
		
		t = new Label("CR Amount");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(sales_CRAmountField.getComponent(), 4);
		sales_CRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(sales_CRAmountField.getComponent(), "100");
				
		
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		
		t = new Label("Description");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(sales_descriptionField, 14);
		ZKUpdateUtil.setWidth(sales_descriptionField, "100%");
		
		impSalesInfoBtn.addEventListener(Events.ON_UPLOAD, this);
		impSalesInfoBtn.setUpload("true,maxsize=-1,native");
		row1.appendCellChild(impSalesInfoBtn, 3);
		ZKUpdateUtil.setWidth(impSalesInfoBtn, "100%");
		
		deleteAllSalesInfoBtn.addEventListener(Events.ON_CLICK, this);
		row1.appendCellChild(deleteAllSalesInfoBtn, 3);
		ZKUpdateUtil.setWidth(deleteAllSalesInfoBtn, "100%");
						
		
	}//addPart5
	
	//============= For Total
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	
	private void createMainPanel() 
	{
//		form.getChildren().clear();
		
		grpHeaderPanel.setStyle("width:98%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);		
		
		grpLinePanel.setStyle("height:50%; width:98%;top:29%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		form.appendChild(grpLinePanel);
		
		grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:97.5%;top:88%;");
		form.appendChild(grpTotal);
				
		confirmPanel.setStyle("height:12px; width:12.5%;top:94%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
	}
	
	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}
		
			
	private void expense_line_save() throws Exception 
	{
		BigDecimal totalDrAmt = Env.ZERO;
		BigDecimal totalCrAmt = Env.ZERO;
		for(int i = 0; i < expense_line_value.size(); i++) {
			
			Vector l = (Vector) expense_line_value.get(i);
			
			int costCenterId = (int) l.get(2); // AD_Org_ID
			String costCenterName = (String) l.get(3);
			int functionId = (int) l.get(4);
			int departmentId = (int) l.get(6);
			
			int coaId = (int) l.get(8);
			
			int chargeId = (int) l.get(10);	
			int accountId = 0;
			if(chargeId > 0) {
				Object[] accountObj = getAccountNameByChargeID(chargeId);
				accountId = (int) accountObj[0];
			}else {
				accountId = coaId;
			}
			
			
			BigDecimal dramount = (BigDecimal) l.get(13);
			if(dramount == null) dramount = Env.ZERO;
			totalDrAmt = totalDrAmt.add(dramount);
			
			BigDecimal cramount = (BigDecimal) l.get(14);
			if(cramount == null) cramount = Env.ZERO;
			totalCrAmt = totalCrAmt.add(cramount);
			
			String description = (String) l.get(15);
			if(description == null || description.isEmpty()) {
				description = descriptionField.getValue();
			}			
			
			if(costCenterId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			
			if(functionId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Function ID is not found.");
				return;
			}
			
			if(departmentId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Department ID is not found.");
				return;
			}												
			
//			if(dramount.compareTo(BigDecimal.ZERO) < 0) {
//				FDialog.error(m_WindowNo, form, "Error"," Debit Amount is not found.");
//				return;
//			}
//			
//			if(cramount.compareTo(BigDecimal.ZERO) < 0) {
//				FDialog.error(m_WindowNo, form, "Error","Credit Amount is not found.");
//				return;
//			}
			
			if(accountId < 0) {
				FDialog.error(m_WindowNo, form, "Error","Account ID is not found.");
				return;
			}
		}
		
		if(totalDrAmt.compareTo(totalCrAmt) != 0) {
			FDialog.error(m_WindowNo, form, "Error","Debit Amount and Credit Amount are not the same.");
			return;
		}
		
		Boolean IsCommit = true;
		info = "";

		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBudgetApprovalExpense"), true);	      	
	      	trx.start();
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());	      		
			}
	      	else 
	      	{ // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}				
				FDialog.info(m_WindowNo, form, info + "<br>" + "Budget Not Save");
			}
	    	if (trx.isActive()) 
			{
	    			    		
	    		MJournal mJournal = null;
				MJournalLine mJournalLine = null;
				
				int setC_Currency_ID = 322;
				int setC_AcctSchema_ID = 1000000;
				int setC_ConversionType_ID = 114;
				int setC_DocType_ID = 1000111;  //ad_client_id = 1000000 and name = 'Budget'
				int setGL_Category_ID = 1000027; //ad_client_id = 1000000 and name = 'Budget'
				
				Vector lp = (Vector) expense_line_value.get(0);
				int ccId = (int) lp.get(2);//cost center id ---> ad_org_id
				int C_Period_ID = (int) lp.get(0);
				String periodName = (String) lp.get(1);	
				
				String sql = "SELECT StartDate FROM C_Period WHERE C_Period_ID=?";
				Timestamp DateTrx = DB.getSQLValueTS(get_TrxName(), sql, C_Period_ID);
				//Timestamp DateTrx = Env.getContextAsDate(Env.getCtx(), "#Date");
				
				mJournal = new MJournal(Env.getCtx(), 0, get_TrxName());
				
		      	mJournal.setPostingType("B");
		      	mJournal.setAD_Org_ID(ccId);
		      	mJournal.setGL_Category_ID(setGL_Category_ID);//Standard
				mJournal.setDateAcct(DateTrx);
				mJournal.setDateDoc(DateTrx);
				mJournal.setC_DocType_ID(setC_DocType_ID);//GL Journal
				mJournal.setC_Period_ID(C_Period_ID);
				mJournal.setC_Currency_ID(setC_Currency_ID);//322-BDT/
				
				mJournal.setC_AcctSchema_ID(setC_AcctSchema_ID);//KaziFarmsGroup UN/34 Taka
				mJournal.setC_ConversionType_ID(setC_ConversionType_ID);
				mJournal.setDescription("Expense Budget -- C_Period_ID: " + C_Period_ID + " And Period Name: " + periodName);
		      	
				boolean isSavemJournal = mJournal.save();
		      	
				if(!isSavemJournal)
				{

					IsCommit = false;
		      		info = info + "\n<font color=red size=3>Error : mJournal Not Save.\n" + "" +
							"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
				}
				
				if(IsCommit) {
					
					int line = 10;
					
					for(int i = 0; i < expense_line_value.size(); i++) {					
						Vector l = (Vector) expense_line_value.get(i);
						
						int costCenterId = (int) l.get(2); // AD_Org_ID
						String costCenterName = (String) l.get(3);
						int functionId = (int) l.get(4);
						int departmentId = (int) l.get(6);
						
						int coaId = (int) l.get(8);
						
						int chargeId = (int) l.get(10);	
						int accountId = 0;
						if(chargeId > 0) {
							Object[] accountObj = getAccountNameByChargeID(chargeId);
							accountId = (int) accountObj[0];
						}else {
							accountId = coaId;
						}
						
						
						BigDecimal dramount = (BigDecimal) l.get(13);
						BigDecimal cramount = (BigDecimal) l.get(14);
						
						String description = (String) l.get(15);
						if(description == null || description.isEmpty()) {
							description = descriptionField.getValue();
						}
						description = description + " - Automatic Budget";												
																							
						mJournalLine = new MJournalLine(mJournal);
						
						mJournalLine.setGL_Journal_ID(mJournal.get_ID());
						mJournalLine.setC_Currency_ID(setC_Currency_ID);
						mJournalLine.setC_ConversionType_ID(setC_ConversionType_ID);
						mJournalLine.setLine(line++);
						
						mJournalLine.setAD_Org_ID(costCenterId);
						//mJournalLine.setHR_Employee_Function_ID(functionId);
						mJournalLine.set_ValueOfColumn("HR_Employee_Function_ID", functionId);
						mJournalLine.setUser1_ID(departmentId);
						mJournalLine.setAccount_ID(accountId);

						mJournalLine.setDescription(description);
//						mJournalLine.setDescription("Expense Budget Line -- C_Period_ID: " + C_Period_ID + " Cost Center Name: " + costCenterName);
						mJournalLine.setAmtSourceDr(dramount);
						mJournalLine.setAmtAcctDr(dramount);
						mJournalLine.setAmtAcctCr(cramount);
						mJournalLine.setAmtSourceCr(cramount);
						
						boolean isSavemJournalline = mJournalLine.save();
						
						if(!isSavemJournalline)
						{
							IsCommit = false;
				      		info = info + "\n<font color=red size=3>Error : mJournalLine Not Save.";
						}
						
						line = line + 10;																			
					}
				}	
				
				if(IsCommit) {
					for(int i = 0; i < old_expense_data_id.size() && IsCommit; i++) {
					    int tBudgetId = (int) old_expense_data_id.get(i);
					    
					    IsCommit = updateBudgetStatusToCO(tBudgetId);
					    
					    if (!IsCommit) {
					        info = info + "<font color=red>Failed to update status for Budget ID: " + tBudgetId + "</font>";					        
					    }
					}
				}
				
				if(IsCommit){
					mJournal.setDocStatus(mJournal.DOCSTATUS_Completed);
					mJournal.setDocAction(mJournal.DOCACTION_Close);
					mJournal.setProcessed(true);
					if(!mJournal.save())
					{
						IsCommit = false;
			      		info = info + "\n<font color=red size=3>Error : mJournal Not Completed.\n" + "" +
								"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
					}
				}				
	    		
	    		if (IsCommit == true) {
					trx.commit();
					 info = "Save Successfully. \n Document No: " + mJournal.getDocumentNo();
					FDialog.info(m_WindowNo, form, "Message", info);
					clearExpenseFieldandVariableData();
					expense_line_value.clear();
					expense_line_value_db.clear();
					old_expense_data_id.clear();
					LineRows.getChildren().clear();

				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}	    			    		
	    		
			}
	    	else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				//isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}
	    	
			
		}
		catch (Exception e) 
		{

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}

			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" +  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null){
				trx.close();
				set_TrxName(null);
			}				
		}
	}//expense_line_save
	
	private void purchase_line_save() throws Exception 
	{
		BigDecimal totalDrAmt = Env.ZERO;
		BigDecimal totalCrAmt = Env.ZERO;
		
		for(int i = 0; i < purchase_line_value.size(); i++) {
			Vector l = (Vector) purchase_line_value.get(i);
			
			int costCenterId = (int) l.get(2); // AD_Org_ID
			String costCenterName = (String) l.get(3);
			
			int functionId = (int) l.get(4);
			int departmentId = (int) l.get(6);
			int coaId = (int) l.get(8);
			
			int chargeId = (int) l.get(10);	
			int accountId = 0;
			if(chargeId > 0) {
				Object[] accountObj = getAccountNameByChargeID(chargeId);
				accountId = (int) accountObj[0];
			}else {
				accountId = coaId;
			}
			
			int prodId = (int) l.get(13);
			Object[] uomObj = getUOMNameByProductID(prodId);
			int uomId = (int) uomObj[0];
			String productName = (String) l.get(14);
			
			BigDecimal qty = (BigDecimal) l.get(16);
			
			BigDecimal dramt = (BigDecimal) l.get(17);
			if(dramt == null) dramt = Env.ZERO;
			totalDrAmt = totalDrAmt.add(dramt);
			
			BigDecimal cramt = (BigDecimal) l.get(18);
			if(cramt == null) cramt = Env.ZERO;
			totalCrAmt = totalCrAmt.add(cramt);
			
			String description = (String) l.get(19);
			if(description == null || description.isEmpty()) {
				description = descriptionField.getValue();
			}
			description = description + " - Automatic Budget";
			
			if(costCenterId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			
			if(functionId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Function ID is not found.");
				return;
			}
			
			if(departmentId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Department ID is not found.");
				return;
			}												
			
			if(accountId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Account Id is not found.");
				return;
			}
			
			if(prodId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product Id is not found.");
				return;
			}
			
			if(uomId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product Id is not found.");
				return;
			}
			
			if(!productName.equals("Retained Earning") && qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Amount is not found.");
				return;
			}
			
			if(!productName.equals("Retained Earning") && dramt.compareTo(BigDecimal.ZERO) < 0 && cramt.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Amount is not found.");
				return;
			}
		}
		
		if(totalDrAmt.compareTo(totalCrAmt) != 0) {
			FDialog.error(m_WindowNo, form, "Error","DR Amount and CR Amount are not the same.");
			return;
		}
		
		Boolean IsCommit = true;
		info = "";		
		
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBudgetApprovalPurchase"), true);	      	
	      	trx.start();
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());
			}
	      	else 
	      	{ // Transaction is not active
	      		info = info + "<font color=red>Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}				
				FDialog.info(m_WindowNo, form, info + "<br>" + "Budget Not Save");
			}
	    	if (trx.isActive()) 
			{	    		
	    		
	    		MJournal mJournal = null;
				MJournalLine mJournalLine = null;
				
				int setC_Currency_ID = 322;
				int setC_AcctSchema_ID = 1000000;
				int setC_ConversionType_ID = 114;
				int setC_DocType_ID = 1000111;  //ad_client_id = 1000000 and name = 'Budget'
				int setGL_Category_ID = 1000027; //ad_client_id = 1000000 and name = 'Budget'
				
				Vector lp = (Vector) purchase_line_value.get(0);
				int C_Period_ID = (int) lp.get(0);
				String periodName = (String) lp.get(1);
				int ccId = (int) lp.get(2);//ad_org_id
				
				String sql = "SELECT StartDate FROM C_Period WHERE C_Period_ID=?";
				Timestamp DateTrx = DB.getSQLValueTS(get_TrxName(), sql, C_Period_ID);
				//Timestamp DateTrx = Env.getContextAsDate(Env.getCtx(), "#Date");
				
				mJournal = new MJournal(Env.getCtx(), 0, get_TrxName());
				
		      	mJournal.setPostingType("B");
		      	mJournal.setAD_Org_ID(ccId);
		      	mJournal.setGL_Category_ID(setGL_Category_ID);//Standard
				mJournal.setDateAcct(DateTrx);
				mJournal.setDateDoc(DateTrx);
				mJournal.setC_DocType_ID(setC_DocType_ID);//GL Journal
				mJournal.setC_Period_ID(C_Period_ID);
				mJournal.setC_Currency_ID(setC_Currency_ID);//322-BDT/
				
				mJournal.setC_AcctSchema_ID(setC_AcctSchema_ID);//KaziFarmsGroup UN/34 Taka
				mJournal.setC_ConversionType_ID(setC_ConversionType_ID);
				mJournal.setDescription("Purchase Budget -- C_Period_ID: " + C_Period_ID + " And Period Name: " + periodName);
		      	
				boolean isSavemJournal = mJournal.save();
		      	
				if(!isSavemJournal)
				{
					IsCommit=false;
		      		info = info + "\n<font color=red size=3>Error : mJournal Not Save.\n" + "" +
							"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
				}
				
				if(IsCommit) {
					
					int line = 10;
					
					for(int i = 0; i < purchase_line_value.size(); i++) {
						
						Vector l = (Vector) purchase_line_value.get(i);
						
						int costCenterId = (int) l.get(2); // AD_Org_ID
						String costCenterName = (String) l.get(3);
						
						int functionId = (int) l.get(4);
						int departmentId = (int) l.get(6);
						int coaId = (int) l.get(8);
						
						int chargeId = (int) l.get(10);	
						int accountId = 0;
						if(chargeId > 0) {
							Object[] accountObj = getAccountNameByChargeID(chargeId);
							accountId = (int) accountObj[0];
						}else {
							accountId = coaId;
						}
						
						int prodId = (int) l.get(13);
						Object[] uomObj = getUOMNameByProductID(prodId);
						int uomId = (int) uomObj[0];
						
						BigDecimal qty = (BigDecimal) l.get(16);
						BigDecimal dramt = (BigDecimal) l.get(17);
						BigDecimal cramt = (BigDecimal) l.get(18);
						
						String description = (String) l.get(19);
						if(description == null || description.isEmpty()) {
							description = descriptionField.getValue();
						}
						description = description + " - Automatic Budget";
																		
																																			
						mJournalLine = new MJournalLine(mJournal);
						
						mJournalLine.setGL_Journal_ID(mJournal.get_ID());
						mJournalLine.setC_Currency_ID(setC_Currency_ID);
						mJournalLine.setC_ConversionType_ID(setC_ConversionType_ID);
						mJournalLine.setLine(line);
						
						mJournalLine.setAD_Org_ID(costCenterId);
						//mJournalLine.setHR_Employee_Function_ID(functionId);
						mJournalLine.set_ValueOfColumn("HR_Employee_Function_ID", functionId);
						mJournalLine.setUser1_ID(departmentId);
						mJournalLine.setAccount_ID(accountId);
						mJournalLine.setM_Product_ID(prodId);
						mJournalLine.setC_UOM_ID(uomId);
						mJournalLine.setQty(qty);	
						mJournalLine.setAmtSourceDr(dramt);
						mJournalLine.setAmtAcctDr(dramt);
						mJournalLine.setAmtAcctCr(cramt);
						mJournalLine.setAmtSourceCr(cramt);

						mJournalLine.setDescription(description);
//						mJournalLine.setDescription("Purchase Budget Line -- C_Period_ID: " + C_Period_ID + " Cost Center Name: " + costCenterName);
						
						boolean isSavemJournalline = mJournalLine.save();
						
						if(!isSavemJournalline)
						{
							IsCommit = false;
				      		info = info + "\n<font color=red size=3>Error : mJournalLine Not Save.";
						}
						
						line = line + 10;																		
					}
				}
								
				if(IsCommit) {
					for(int i = 0; i < old_purchase_data_id.size() && IsCommit; i++) {
					    int tBudgetId = (int) old_purchase_data_id.get(i);
					    
					    IsCommit = updateBudgetStatusToCO(tBudgetId);
					    
					    if (!IsCommit) {
					        info = info + "<font color=red>Failed to update status for Budget ID: " + tBudgetId + "</font>";					        
					    }
					}
				}
				
				if(IsCommit){
					mJournal.setDocStatus(mJournal.DOCSTATUS_Completed);
					mJournal.setDocAction(mJournal.DOCACTION_Close);
					mJournal.setProcessed(true);
					if(!mJournal.save())
					{
						IsCommit = false;
			      		info = info + "\n<font color=red size=3>Error : mJournal Not Completed.\n" + "" +
								"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
					}
				}
				
	    		
	    		if (IsCommit == true) {
					trx.commit();					 
					 info = "Save Successfully. \n Document No: " + mJournal.getDocumentNo();
					FDialog.info(m_WindowNo, form, "Message", info);
					clearPurchaseFieldandVariableData();
					purchase_line_value.clear();
					purchase_line_value_db.clear();
					old_purchase_data_id.clear();
					LineRows.getChildren().clear();

				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}	    			    			    		
			}
	    	else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				//isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}
	    	
			
		}
		catch (Exception e) 
		{

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}

			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null){
				trx.close();
				set_TrxName(null);
			}					
		}
	}//purchase_line_save	
	
	private void production_line_save() throws Exception 
	{
		for(int i = 0; i < mainProduct_List.size(); i++) {

			Vector mLine = (Vector) mainProduct_List.get(i);
			
			int prod_periodId = (int) mLine.get(0);
			int prod_ccId = (int) mLine.get(1);
			int prod_functionId = (int) mLine.get(2);
			int prod_departmentId = (int) mLine.get(3);	
			int prod_pId = (int) mLine.get(4);
			BigDecimal totalDrAmt = (BigDecimal) mLine.get(5);
			BigDecimal totalQty = (BigDecimal) mLine.get(6);
			int bomSize = (int) mLine.get(7);
			
			if(prod_periodId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Period ID is not found.");
				return;
			}
			if(prod_pId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product ID is not found.");
				return;
			}

			if(prod_ccId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			
			if(totalQty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Qty is not found.");
				return;
			}				
	    	
			
			if(bom_map.containsKey(prod_pId)) {
				
				ArrayList list1 = (ArrayList) bom_map.get(prod_pId);
				for(int a = 0; a < list1.size(); a++) {
					
					
					Vector l = (Vector) list1.get(0);
					
					int pp_bom_id = (int) l.get(0);
					String value = (String) l.get(1);
					String name = (String) l.get(2);
					String componentType = (String) l.get(3);
					BigDecimal qty = (BigDecimal)l.get(4);
					BigDecimal dramount = (BigDecimal)l.get(5);
					BigDecimal cramount = (BigDecimal)l.get(6);
							    					
					
					if(pp_bom_id <= 0) {
						FDialog.error(m_WindowNo, form, "Error","BOM Product ID is not found.");
						return;
					}
					
					Object[] obj = getAccountNameByProductID(pp_bom_id);
					int accountId = (int) obj[0];
					if(accountId <= 0) {
						FDialog.error(m_WindowNo, form, "Error","Account ID is not found.");
						return;
					}

					if(qty.compareTo(BigDecimal.ZERO) < 0) {
						FDialog.error(m_WindowNo, form, "Error","Qty is not found.");
						return;
					}
							    							    							    					
					if(dramount.compareTo(BigDecimal.ZERO) < 0 && cramount.compareTo(BigDecimal.ZERO) < 0) {
						FDialog.error(m_WindowNo, form, "Error","Amount is not found.");
						return;
					}    					   																	    					
				}    				 
			}   		   		
		}
		
		Boolean IsCommit = true;
		info = "";
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBudgetApprovalProduction"), true);	      	
	      	trx.start();
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());
	      		
			}
	      	else 
	      	{ // Transaction is not active
	      		info = info + "<font color=red>Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Budget Not Save");
			}
	    	if (trx.isActive()) 
			{
																					
				MJournal mJournal = null;
				MJournalLine mJournalLine = null;
				MJournalLine mJournalLine1 = null;
				
				int setC_Currency_ID = 322;
				int setC_AcctSchema_ID = 1000000;
				int setC_ConversionType_ID = 114;
				int setC_DocType_ID = 1000111;  //ad_client_id = 1000000 and name = 'Budget'
				int setGL_Category_ID = 1000027; //ad_client_id = 1000000 and name = 'Budget'

				Timestamp DateTrx = Env.getContextAsDate(Env.getCtx(), "#Date");
				
				Vector ad_mLine = (Vector) mainProduct_List.get(0); 
				int period_id = (int) ad_mLine.get(0);
    			int ad_org_id = (int) ad_mLine.get(1);    			
    			
				mJournal = new MJournal(Env.getCtx(), 0, get_TrxName());
				
		      	mJournal.setPostingType("B");
		      	mJournal.setC_Period_ID(period_id);
		      	mJournal.setAD_Org_ID(ad_org_id);
		      	mJournal.setGL_Category_ID(setGL_Category_ID);//Standard
				mJournal.setDateAcct(DateTrx);
				mJournal.setDateDoc(DateTrx);
				mJournal.setC_DocType_ID(setC_DocType_ID);//GL Journal
				mJournal.setC_Currency_ID(setC_Currency_ID);//322-BDT/				
				mJournal.setC_AcctSchema_ID(setC_AcctSchema_ID);//KaziFarmsGroup UN/34 Taka
				mJournal.setC_ConversionType_ID(setC_ConversionType_ID);
				
				mJournal.setTotalDr(prod_totalDRAmount);
				mJournal.setDescription("Production Budget");
		      	
				boolean isSavemJournal = mJournal.save();
		      	
				if(!isSavemJournal)
				{
					IsCommit=false;
		      		info=info+"\n<font color=red size=3>Error : mJournal Not Save.\n"+"" +
							"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());

				}							
	    			    		
	    		if(IsCommit) {
						    			
	    			int line = 10;
	    			//int m = 0;
		    		for(int i = 0; i < mainProduct_List.size(); i++) {

		    			Vector mLine = (Vector) mainProduct_List.get(i);
		    			
		    			int prod_periodId = (int) mLine.get(0);
		    			int prod_ccId = (int) mLine.get(1);
		    			int prod_functionId = (int) mLine.get(2);
		    			int prod_departmentId = (int) mLine.get(3);	
		    			int prod_pId = (int) mLine.get(4);
		    			BigDecimal totalDrAmt = (BigDecimal) mLine.get(5);
		    			BigDecimal totalQty = (BigDecimal) mLine.get(6);
		    			int bomSize = (int) mLine.get(7);
		    					    					    			
		    			
		    			Object[] obj = getAccountNameByProductID(prod_pId);
						int accountId = (int) obj[0];								    			
						
						mJournalLine = new MJournalLine(mJournal);
						
						mJournalLine.setGL_Journal_ID(mJournal.get_ID());
						mJournalLine.setC_Currency_ID(setC_Currency_ID);
						mJournalLine.setC_ConversionType_ID(setC_ConversionType_ID);
						mJournalLine.setLine(line);
						
						mJournalLine.setAD_Org_ID(prod_ccId);
						//mJournalLine.setHR_Employee_Function_ID(prod_functionId);
						mJournalLine.set_ValueOfColumn("HR_Employee_Function_ID", prod_functionId);
						mJournalLine.setUser1_ID(prod_departmentId);
						mJournalLine.setAccount_ID(accountId);
						mJournalLine.setM_Product_ID(prod_pId);
						mJournalLine.setQty(totalQty);					
						mJournalLine.setAmtSourceDr(totalDrAmt);
						mJournalLine.setAmtAcctDr(totalDrAmt);

						mJournalLine.setDescription("Budget Production -- M_Product_ID: " + prod_pId);
						
						boolean isSavemJournalline = mJournalLine.save();
			    		
			    		if(!isSavemJournalline) {
			    			IsCommit = false;
			    			info=info+"\n<font color=red size=3>Error : mJournalLine Not Save.";
			    		}else {
			    			line = line + 10;

			    			ArrayList bom_line = (ArrayList) bom_map.get(prod_pId);
			    			for(int m = 0; m < bom_line.size(); m++) {			    										
								
								Vector l = (Vector) bom_line.get(m);
								int p_id = (int)l.get(0);
								BigDecimal dramount = (BigDecimal)l.get(5);
								BigDecimal cramount = (BigDecimal)l.get(6);
																
								Object[] acobj = getAccountNameByProductID(p_id);
								int accId = (int) acobj[0];				    			
								
								BigDecimal qty = (BigDecimal) l.get(4);		
																																																																									
								
								mJournalLine1 = new MJournalLine(mJournal);
								
								mJournalLine1.setGL_Journal_ID(mJournal.get_ID());
								mJournalLine1.setC_Currency_ID(setC_Currency_ID);
								mJournalLine1.setC_ConversionType_ID(setC_ConversionType_ID);
								mJournalLine1.setLine(line);
								
								mJournalLine1.setAccount_ID(accId);
								mJournalLine1.setM_Product_ID(p_id);
								mJournalLine1.setQty(qty);					
								mJournalLine1.setAmtSourceDr(dramount);
								mJournalLine1.setAmtAcctDr(dramount);
								mJournalLine1.setAmtAcctCr(cramount);
								mJournalLine1.setAmtSourceCr(cramount);

								mJournalLine1.setDescription("Budget Production Line(BOM) -- M_Product_ID: " + p_id);
								
								boolean isSavemJournallineBOM1 = mJournalLine1.save();
								
								if(!isSavemJournallineBOM1) {
									IsCommit = false;
						      		info = info + "\n<font color=red size=3>Error : mJournalLine Not Save.";									
								}
								line = line + 10;
							}			    			
			    		}
		    		}// mainProduct_List loop	    				    				    			
				}
	    		
	    		if(IsCommit){
					mJournal.setDocStatus(mJournal.DOCSTATUS_Completed);
					mJournal.setDocAction(mJournal.DOCACTION_Close);
					mJournal.setProcessed(true);
					if(!mJournal.save())
					{
						IsCommit = false;
			      		info = info + "\n<font color=red size=3>Error : mJournal Not Completed.\n" + "" +
								"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
					}
				}
	    			    			    		
	    		if (IsCommit == true) {
					trx.commit();
					 info = "Save Successfully.";
					FDialog.info(m_WindowNo, form, "Message", info);
					// SessionManager.getAppDesktop().closeActiveWindow();
					clearProductionFieldandVariableData();
					mainProduct_List.clear();
					bom_List.clear();
					old_production_head_id.clear();
					old_production_line_id.clear();
					LineRows.getChildren().clear();

				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}	    			    			    		
			}
	    	else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				//isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}	    				
		}
		catch (Exception e) 
		{

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" +  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null){
				trx.close();
				set_TrxName(null);
			}					
		}
	}//production_line_save
	
	private void move_line_save() throws Exception 
	{
		for(int i = 0; i < move_List.size(); i++) {
			Vector line = (Vector) move_List.get(i);
			
			int periodId = (int) line.get(0);
			int orgId = (int) line.get(1);//cost center id
			int functionId = (int) line.get(2);
			int departmentId = (int) line.get(3);
			int prodId = (int) line.get(4);									
			
			BigDecimal qty = (BigDecimal) line.get(5);	
			
			int toccId = (int) line.get(7);//cost center id
			
			String description = (String) line.get(8);					
				
			if(periodId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Period ID is not found.");
				return;
			}
			
			if(orgId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			
			if(functionId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Function ID is not found.");
				return;
			}
			
			if(departmentId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Department ID is not found.");
				return;
			}
								
			
			if(prodId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product ID is not found.");
				return;
			}
			
			Object[] obj = getAccountNameByProductID(prodId);
			int accountId = (int) obj[0];
			if(accountId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Account ID is not found.");
				return;
			}
			
			if(qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Qty is not found.");
				return;
			}
		}
		
		Boolean IsCommit = true;
		info = "";		
		
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBudgetApprovalMove"), true);	      	
	      	trx.start();
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());
			}
	      	else 
	      	{ // Transaction is not active
	      		info = info + "<font color=red>Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}				
				FDialog.info(m_WindowNo, form, info + "<br>" + "Budget Not Save");	
			}
	    	if (trx.isActive()) 
			{	    		
	    		
	    		MJournal mJournal = null;
				MJournalLine mJournalLine = null;
				MJournalLine mJournalLine1 = null;
				
				int setC_Currency_ID = 322;
				int setC_AcctSchema_ID = 1000000;
				int setC_ConversionType_ID = 114;
				int setC_DocType_ID = 1000111;  //ad_client_id = 1000000 and name = 'Budget'
				int setGL_Category_ID = 1000027; //ad_client_id = 1000000 and name = 'Budget'
				
				Vector lp = (Vector) move_List.get(0);

				int periodId = (int) lp.get(0);
				int ccId = (int) lp.get(1);//ad_org_id								
				
				Timestamp DateTrx = Env.getContextAsDate(Env.getCtx(), "#Date");
				
				mJournal = new MJournal(Env.getCtx(), 0, get_TrxName());
				
				mJournal.setPostingType("B");
				mJournal.setC_Period_ID(periodId);
		      	mJournal.setAD_Org_ID(ccId);
		      	mJournal.setGL_Category_ID(setGL_Category_ID);//Standard
				mJournal.setDateAcct(DateTrx);
				mJournal.setDateDoc(DateTrx);
				mJournal.setC_DocType_ID(setC_DocType_ID);//GL Journal
				mJournal.setC_Currency_ID(setC_Currency_ID);//322-BDT/				
				mJournal.setC_AcctSchema_ID(setC_AcctSchema_ID);//KaziFarmsGroup UN/34 Taka
				mJournal.setC_ConversionType_ID(setC_ConversionType_ID);
				
				mJournal.setDescription("Move");
		      	
				boolean isSavemJournal = mJournal.save();
		      	
				if(!isSavemJournal)
				{
					IsCommit = false;
		      		info = info + "\n<font color=red size=3>Error : mJournal Not Save.\n" + "" +
							"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
				}
				
				if(IsCommit) {
					
					int line = 10;
					
					for(int i = 0; i < move_List.size(); i++) {
						
						
						Vector l = (Vector) move_List.get(i);				
						int orgId = (int) l.get(1);//cost center id
						int functionId = (int) l.get(2);
						int departmentId = (int) l.get(3);
						int prodId = (int) l.get(4);									
						
						BigDecimal qty = (BigDecimal) l.get(5);	
						
						int toccId = (int) l.get(7);//cost center id
						
						String description = (String) l.get(8);
						description = description + " - Move";
																																	
						Object[] obj = getAccountNameByProductID(prodId);
						int accountId = (int) obj[0];																								
																																			
						mJournalLine = new MJournalLine(mJournal);
						
						mJournalLine.setGL_Journal_ID(mJournal.get_ID());
						mJournalLine.setC_Currency_ID(setC_Currency_ID);
						mJournalLine.setC_ConversionType_ID(setC_ConversionType_ID);
						mJournalLine.setLine(line);
						
						mJournalLine.setAD_Org_ID(orgId);
						//mJournalLine.setHR_Employee_Function_ID(functionId);
						mJournalLine.set_ValueOfColumn("HR_Employee_Function_ID", functionId);
						mJournalLine.setUser1_ID(departmentId);
						mJournalLine.setAccount_ID(accountId);
						mJournalLine.setM_Product_ID(prodId);
						mJournalLine.setQty(qty);
						mJournalLine.setDescription(description);
						
						boolean isSavemJournalline = mJournalLine.save();
						
						if(!isSavemJournalline)
						{
							IsCommit = false;
				      		info = info+"\n<font color=red size=3>Error : mJournalLine Not Save.";
						}
						
						line = line + 10;	
						
						if(IsCommit == true){
							mJournalLine1 = new MJournalLine(mJournal);
							
							mJournalLine1.setGL_Journal_ID(mJournal.get_ID());
							mJournalLine1.setC_Currency_ID(setC_Currency_ID);
							mJournalLine1.setC_ConversionType_ID(setC_ConversionType_ID);
							mJournalLine1.setLine(line);
							
							mJournalLine1.setAD_Org_ID(toccId);
							//mJournalLine1.setHR_Employee_Function_ID(functionId);
							mJournalLine1.set_ValueOfColumn("HR_Employee_Function_ID", functionId);
							mJournalLine1.setUser1_ID(departmentId);
							mJournalLine1.setAccount_ID(accountId);
							mJournalLine1.setM_Product_ID(prodId);
							mJournalLine1.setQty(qty);
							mJournalLine1.setDescription(description);
							
							boolean isSavemJournalline1 = mJournalLine1.save();
							
							if(!isSavemJournalline1)
							{
								IsCommit = false;
					      		info = info+"\n<font color=red size=3>Error : mJournalLine Not Save.";
							}
							
							line = line + 10;
						}																	
					}
				}
				
				if(IsCommit){
					mJournal.setDocStatus(mJournal.DOCSTATUS_Completed);
					mJournal.setDocAction(mJournal.DOCACTION_Close);
					mJournal.setProcessed(true);
					if(!mJournal.save())
					{
						IsCommit = false;
			      		info = info + "\n<font color=red size=3>Error : mJournal Not Completed.\n" + "" +
								"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
					}
				}
				
	    		
	    		if (IsCommit == true) {
					trx.commit();					 
					 info = "Save Successfully. \n Document No: " + mJournal.getDocumentNo();
					FDialog.info(m_WindowNo, form, "Message", info);
					clearMoveFieldandVariableData();
					move_List.clear();
					old_move_data_id.clear();
					LineRows.getChildren().clear();

				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}	    			    			    		
			}
	    	else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				//isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}
	    	
			
		}
		catch (Exception e) 
		{

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}

			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" +  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null){
				trx.close();
				set_TrxName(null);
			}		
			
		}
	}//move_line_save
	
	private void sales_line_save() throws Exception 
	{
		for(int i = 0; i < sales_List.size(); i++) {
			Vector line = (Vector) sales_List.get(i);
			
			int periodId = (int) line.get(0);
			int orgId = (int) line.get(1);//cost center id
			int functionId = (int) line.get(2);
			int departmentId = (int) line.get(3);
			int prodId = (int) line.get(4);									
			
			BigDecimal qty = (BigDecimal) line.get(5);	
			BigDecimal COGSRate = (BigDecimal) line.get(6);					
			int bpId = (int) line.get(7);
			BigDecimal dramount = (BigDecimal) line.get(8);	
			BigDecimal cramount = (BigDecimal) line.get(9);
			
			String description = (String) line.get(11);					
			
			if(periodId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Period ID is not found.");
				return;
			}
			
			if(orgId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Cost Center ID is not found.");
				return;
			}
			
			if(functionId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Function ID is not found.");
				return;
			}
			
			if(departmentId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Department ID is not found.");
				return;
			}
								
			
			if(prodId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","Product ID is not found.");
				return;
			}
			
			if(bpId <= 0) {
				FDialog.error(m_WindowNo, form, "Error","BPartner ID is not found.");
				return;
			}
			
			int accountIdRevenue = getRevenueId(prodId);		
			if(accountIdRevenue <= 0) {
				FDialog.error(m_WindowNo, form, "Error","P_Revenue_Acct ID is not found.");
				return;
			}
			
			if(qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Qty is not found.");
				return;
			}
			if(cramount.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error","Amount is not found.");
				return;
			}
		}
		
		Boolean IsCommit = true;
		info = "";		
		
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBudgetApprovalSales"), true);	      	
	      	trx.start();
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());
			}
	      	else 
	      	{ // Transaction is not active
	      		info = info + "<font color=red>Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}				
				FDialog.info(m_WindowNo, form, info + "<br>" + "Budget Not Save");
			}
	    	if (trx.isActive()) 
			{	    		
	    		
	    		MJournal mJournal = null;
				MJournalLine mJournalLine1 = null;
				MJournalLine mJournalLine2 = null;
				MJournalLine mJournalLine3 = null;
				MJournalLine mJournalLine4 = null;
				
				int setC_Currency_ID = 322;
				int setC_AcctSchema_ID = 1000000;
				int setC_ConversionType_ID = 114;
				int setC_DocType_ID = 1000111;  //ad_client_id = 1000000 and name = 'Budget'
				int setGL_Category_ID = 1000027; //ad_client_id = 1000000 and name = 'Budget'
				
				Vector lp = (Vector) sales_List.get(0);

				int periodId = (int) lp.get(0);
				int costCenterId = (int) lp.get(1);//ad_org_id		
				
				String sql = "SELECT StartDate FROM C_Period WHERE C_Period_ID=?";
				Timestamp DateTrx = DB.getSQLValueTS(get_TrxName(), sql, periodId);																
				//Timestamp DateTrx = Env.getContextAsDate(Env.getCtx(), "#Date");

				mJournal = new MJournal(Env.getCtx(), 0, get_TrxName());
				
				mJournal.setPostingType("B");
				mJournal.setC_Period_ID(periodId);
		      	mJournal.setAD_Org_ID(costCenterId);
		      	mJournal.setGL_Category_ID(setGL_Category_ID);//Standard
				mJournal.setDateAcct(DateTrx);
				mJournal.setDateDoc(DateTrx);
				mJournal.setC_DocType_ID(setC_DocType_ID);//GL Journal
				mJournal.setC_Currency_ID(setC_Currency_ID);//322-BDT/				
				mJournal.setC_AcctSchema_ID(setC_AcctSchema_ID);//KaziFarmsGroup UN/34 Taka
				mJournal.setC_ConversionType_ID(setC_ConversionType_ID);
				
				mJournal.setDescription("Sales");
		      	
				boolean isSavemJournal = mJournal.save();
		      	
				if(!isSavemJournal)
				{
					IsCommit = false;
		      		info = info+"\n<font color=red size=3>Error : mJournal Not Save.\n"+"" +
							"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
				}
				
				if(IsCommit) {
					
					int line = 10;
					
					for(int i = 0; i < sales_List.size(); i++) {
												
						Vector l = (Vector) sales_List.get(i);	
						
						int linePeriodId = (int) l.get(0);
						int orgId = (int) l.get(1);//cost center id
						int functionId = (int) l.get(2);
						int departmentId = (int) l.get(3);
						int prodId = (int) l.get(4);									
						
						BigDecimal qty = (BigDecimal) l.get(5);	
						BigDecimal COGSRate = (BigDecimal) l.get(6);
						
						int bpartnerId = (int) l.get(7);
						
						//BigDecimal dramount = (BigDecimal) l.get(8);	
						BigDecimal RevenueCr = (BigDecimal) l.get(9);
						
						BigDecimal revenueRate = (BigDecimal) l.get(10);	
						
						String description = (String) l.get(11);

						
						int accountIdCOGS = getCOGSId(prodId);						
						
						int accountIdRevenue = getRevenueId(prodId);			
												
						int accountRE = getREId(Retained_Earning_code);											
						
						BigDecimal COGSDr = qty.multiply(COGSRate);									       
				      
				        BigDecimal dramount = RevenueCr.subtract(COGSDr);// For R.E.


						mJournalLine1 = new MJournalLine(mJournal);
						
						mJournalLine1.setGL_Journal_ID(mJournal.get_ID());
						mJournalLine1.setC_Currency_ID(setC_Currency_ID);
						mJournalLine1.setC_ConversionType_ID(setC_ConversionType_ID);
						mJournalLine1.setLine(line++);
											
						mJournalLine1.setAD_Org_ID(orgId);
						mJournalLine1.setC_BPartner_ID(bpartnerId);
						//mJournalLine1.setHR_Employee_Function_ID(functionId);
						mJournalLine1.set_ValueOfColumn("HR_Employee_Function_ID", functionId);
						mJournalLine1.setUser1_ID(departmentId);
						mJournalLine1.setAccount_ID(accountIdCOGS);
						mJournalLine1.setAmtSourceDr(COGSDr);
						mJournalLine1.setM_Product_ID(prodId);
						mJournalLine1.setQty(qty);
						mJournalLine1.setDescription(description);
						
						boolean isSavemJournalline1 = mJournalLine1.save();
						
						if(!isSavemJournalline1)
						{
							IsCommit = false;
				      		info = info + "\n<font color=red size=3>Error : mJournalLine Not Save.";
						}
						
//						line = line + 10;	
						
						if(IsCommit == true){
							
							mJournalLine2 = new MJournalLine(mJournal);
							
							mJournalLine2.setGL_Journal_ID(mJournal.get_ID());
							mJournalLine2.setC_Currency_ID(setC_Currency_ID);
							mJournalLine2.setC_ConversionType_ID(setC_ConversionType_ID);
							mJournalLine2.setLine(line++);
							
							mJournalLine2.setAD_Org_ID(orgId);
							mJournalLine2.setC_BPartner_ID(bpartnerId);
							//mJournalLine2.setHR_Employee_Function_ID(functionId);
							mJournalLine2.set_ValueOfColumn("HR_Employee_Function_ID", functionId);
							mJournalLine2.setUser1_ID(departmentId);
							mJournalLine2.setAccount_ID(accountIdRevenue);
							mJournalLine2.setAmtSourceCr(RevenueCr);
							mJournalLine2.setM_Product_ID(prodId);
							mJournalLine2.setQty(qty);
							mJournalLine2.setDescription(description);
//							mJournalLine.setDescription("Purchase Budget Line -- C_Period_ID: " + C_Period_ID + " Cost Center Name: " + costCenterName);
							
							boolean isSavemJournalline2 = mJournalLine2.save();
							
							if(!isSavemJournalline2)
							{
								IsCommit=false;
					      		info=info+"\n<font color=red size=3>Error : mJournalLine Not Save.";
							}
							
//							line = line + 10;
						}
						
						if(IsCommit == true){
							
							mJournalLine3 = new MJournalLine(mJournal);
							
							mJournalLine3.setGL_Journal_ID(mJournal.get_ID());
							mJournalLine3.setC_Currency_ID(setC_Currency_ID);
							mJournalLine3.setC_ConversionType_ID(setC_ConversionType_ID);
							mJournalLine3.setLine(line++);
						
							mJournalLine3.setAD_Org_ID(orgId);
							mJournalLine3.setC_BPartner_ID(bpartnerId);
							//mJournalLine3.setHR_Employee_Function_ID(functionId);
							mJournalLine3.set_ValueOfColumn("HR_Employee_Function_ID", functionId);
							mJournalLine3.setUser1_ID(departmentId);
							mJournalLine3.setAccount_ID(accountRE);
							mJournalLine3.setAmtSourceDr(dramount);
							
//							if(dramount.compareTo(cramount) < 0) {
//								mJournalLine3.setAmtSourceCr(cramount);
//							}else {
//								mJournalLine3.setAmtSourceCr(dramount);
//							}
//							
//							mJournalLine3.setAmtSourceCr(RevenueCr);
							mJournalLine3.setM_Product_ID(prodId);
							mJournalLine3.setQty(qty);
							mJournalLine3.setDescription(description);
							
							boolean isSavemJournalline3 = mJournalLine3.save();
							
							if(!isSavemJournalline3)
							{
								IsCommit = false;
					      		info = info+"\n<font color=red size=3>Error : mJournalLine Not Save.";	
							}
							
							line = line + 10;
						}																	
					}
				}
				
				if(IsCommit) {
					for(int i = 0; i < old_sales_data_id.size() && IsCommit; i++) {
					    int tBudgetId = (int) old_sales_data_id.get(i);
					    
					    IsCommit = updateBudgetStatusToCO(tBudgetId);
					    
					    if (!IsCommit) {
					        info = info + "<font color=red>Failed to update status for Budget ID: " + tBudgetId + "</font>";					        
					    }
					}
				}
				
				if(IsCommit){
					mJournal.setDocStatus(mJournal.DOCSTATUS_Completed);
					mJournal.setDocAction(mJournal.DOCACTION_Close);
					mJournal.setProcessed(true);
					if(!mJournal.save())
					{
						IsCommit = false;
			      		info = info + "\n<font color=red size=3>Error : mJournal Not Completed.\n" + "" +
								"The reason May be:" + Msg.translate(Env.getCtx(), mJournal.getProcessMsg());
					}
				}				
	    		
	    		if (IsCommit == true) {
					trx.commit();					 
					 info = "Save Successfully. \n Document No: " + mJournal.getDocumentNo();
					FDialog.info(m_WindowNo, form, "Message", info);
					clearSalesFieldandVariableData();
					sales_List.clear();
					old_sales_data_id.clear();
					LineRows.getChildren().clear();

				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}	    			    			    		
			}
	    	else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				//isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}	    				
		}
		catch (Exception e) 
		{

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}

			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null){
				trx.close();
				set_TrxName(null);
			}					
		}
	}//sales_line_save
		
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
						
	private KeyNamePair[] getPeriod() {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "SELECT C_Period_ID, Name " +
	             "FROM C_Period " +
	             "WHERE ad_client_id = " + AD_Client_ID + " " +
	             "AND isActive = 'Y' " +
	             "AND TO_DATE(Name, 'Mon-YY') >= TO_DATE('Jan-25', 'Mon-YY') " +
	             "ORDER BY TO_DATE(Name, 'Mon-YY')";				

		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getCostCenter() {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select AD_Org_ID,Name from AD_Org " + " WHERE AD_Client_ID =" + AD_Client_ID
				+ " AND isActive='Y' ORDER BY Name ";
		
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "AD_Org", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}
	
	private KeyNamePair[] getFunction() {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select hr_employee_function_id, function from HR_Employee_Function " + " where ad_client_id=" + AD_Client_ID
				+ " and isActive='Y' ";

		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getDepartment(int fId) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select hr_employee_functionline_id, department from HR_Employee_FunctionLine " + " where ad_client_id=" + AD_Client_ID
				+ " and isActive='Y' AND HR_Employee_Function_ID = ? ";

		return DB.getKeyNamePairs(sql, true, fId);
	}
	
	private KeyNamePair[] getBPartner() {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select c_bpartner_id, Name from c_bpartner " + " where name like '%SundrySales%' and ad_client_id=" + AD_Client_ID
				+ " and isActive='Y' ";

		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getCharge() {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
//		System.out.println("ad_client_id:" + AD_Client_ID);
		String sql = " select c_charge_id, name from c_charge " + " where ad_client_id = " + AD_Client_ID
				+ " and isActive='Y' order by name ";

		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getCOA() {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
//		System.out.println("ad_client_id:" + AD_Client_ID);
		String sql = " select c_elementvalue_id, value ||'-'|| name from c_elementvalue " + " where issummary='N' and ad_client_id = " + AD_Client_ID
				+ " and isActive='Y' order by value ";

		return DB.getKeyNamePairs(sql, true);
	}
	
	private Object[] getAccountNameByChargeID(int chargeId) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
    	String name = "";
    	int id = 0;
    	String sql =
    		    "SELECT ev.name, vc.account_id " +
    		    "FROM c_charge_acct ca " +
    		    "JOIN C_ValidCombination vc ON vc.C_ValidCombination_ID = ca.ch_expense_acct " +
    		    "JOIN c_elementvalue ev ON ev.c_elementvalue_id = vc.account_id " +
    		    "WHERE ev.issummary='N' and ca.c_charge_id = ?";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, chargeId);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				name = rs.getString(1);
				id = rs.getInt(2);
			}
		}catch(Exception e1) {
			log.log(Level.SEVERE, sql, e1);
			
		}finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return new Object[] {id, name};
    }//getAccountNameByChargeID
	
	private Object[] getAccountNameByProductID(int productId) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
    	String name = "";
    	int id = 0;
    	String sql = 
    		    "SELECT ev.name, vc.account_id " +
    		    "FROM m_product_acct pa " +
    		    "JOIN C_ValidCombination vc ON vc.C_ValidCombination_ID = pa.p_asset_acct " +
    		    "JOIN c_elementvalue ev ON ev.c_elementvalue_id = vc.account_id " +
    		    "WHERE ev.issummary='N' and pa.m_product_id = ?";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, productId);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				name = rs.getString(1);
				id = rs.getInt(2);
			}
		}catch(Exception e1) {
			log.log(Level.SEVERE, sql, e1);
			
		}finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return new Object[] {id, name};
    }//getAccountNameByProductID
	
	private Object[] getUOMNameByProductID(int prodId) {
		String sql = " select c_uom_id, name from c_uom where c_uom_id = ( "
				+ " select c_uom_id from m_product where m_product_id = ? )";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String uomname = "";
		int uomId = 0;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, prodId);
			rs = pstmt.executeQuery();
			
			if (rs.next()) {
				uomId = rs.getInt(1);
				uomname = rs.getString(2);
			}

		}catch(SQLException e1) {
			log.log(Level.SEVERE, sql, e1);			
		}finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return new Object[] {uomId, uomname};
	}//getUOMNameByProductID
	
	private ArrayList<Vector> getExpenseLineData(int periodId, int costCenterId) {//get all necessary id and amount

		old_expense_data_id.clear();
		ArrayList expenseData = new ArrayList();
		String sql = " SELECT AD_Org_ID, HR_Employee_Function_ID, User1_ID, C_ElementValue_ID, "
				+ " C_Charge_ID, AmountDr, AmountCr, C_Period_ID, Description, Status, T_Budget_ID "
				+ " FROM T_Budget where status IN ('IP') and M_Product_ID IS NULL"
				+ " AND C_Period_ID = ? AND AD_Org_ID = ? ;";  // amountdr
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, periodId);
			pstmt.setInt(2, costCenterId);
			rs = pstmt.executeQuery();
			while (rs.next()) {
	            Vector line = new Vector();

	            line.add(rs.getInt("AD_Org_ID"));
	            line.add(rs.getInt("HR_Employee_Function_ID"));
	            line.add(rs.getInt(3));
	            line.add(rs.getInt(4));
	            line.add(rs.getInt("C_Charge_ID"));
	            line.add(rs.getBigDecimal("AmountDr"));
	            line.add(rs.getBigDecimal("AmountCr"));
	            line.add(rs.getInt("C_Period_ID"));	
	            line.add(rs.getString("Description"));
	            line.add(rs.getString("Status"));
	            old_expense_data_id.add(rs.getInt("T_Budget_ID"));
	            
	            expenseData.add(line);
	        }

		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return expenseData;
		
	}//getExpenseLineData
	
	private ArrayList<Vector> getPurchaseLineData(int periodId, int costCenterId) {//get all necessary id and qty and rate
		
		old_purchase_data_id.clear();
		ArrayList purchaseData = new ArrayList();
		String sql = " SELECT AD_Org_ID, HR_Employee_Function_ID, User1_ID, C_ElementValue_ID, C_Charge_ID,"
				+ " M_Product_ID, Qty, AmountDr, AmountCr, C_Period_ID, Description, Status, T_Budget_ID "
				+ " FROM T_Budget where status IN ('IP') and M_Product_ID IS NOT NULL and c_bpartner_id IS NULL"
				+ " and tocostcenter_id IS NULL AND C_Period_ID = ? AND AD_Org_ID = ? ;";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, periodId);
			pstmt.setInt(2, costCenterId);
			rs = pstmt.executeQuery();
			while (rs.next()) {
	            Vector line = new Vector();

	            line.add(rs.getInt("AD_Org_ID"));              //0
	            line.add(rs.getInt("HR_Employee_Function_ID"));//1
	            line.add(rs.getInt(3));                        //2
	            line.add(rs.getInt(4));                        //3
	            line.add(rs.getInt("C_Charge_ID"));            //4
	            line.add(rs.getInt("M_Product_ID"));           //5
	            line.add(rs.getBigDecimal("Qty"));             //6
	            line.add(rs.getBigDecimal("AmountDr"));        //7
	            line.add(rs.getBigDecimal("AmountCr"));        //8
	            line.add(rs.getInt("C_Period_ID"));	           //9
	            line.add(rs.getString("Description"));         //10
	            line.add(rs.getString("Status"));              //11
	            old_purchase_data_id.add(rs.getInt("T_Budget_ID"));//12
	            
	            purchaseData.add(line);
	        }
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return purchaseData;
		
	}//getPurchaseLineData	
	
	private void getProductionHeadData(int costCenterId, int productId) {//get all necessary id and qty and rate
		
		old_production_head_id.clear();
		ArrayList productionHeadData = new ArrayList();
		String sql = " SELECT AD_Org_ID, HR_Employee_Function_ID, User1_ID, M_Product_ID, AmountDr, Qty, C_Period_ID, T_BudgetProduction_ID "
				+ " FROM T_BudgetProduction where AD_Org_ID = ? AND M_Product_ID = ? ;";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, costCenterId);
			pstmt.setInt(2, productId);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector mainProductLine = new Vector();

				mainProductLine.add(rs.getInt("C_Period_ID"));    //0
				mainProductLine.add(rs.getInt("AD_Org_ID"));      //1
				mainProductLine.add(rs.getInt("HR_Employee_Function_ID"));//2
				mainProductLine.add(rs.getInt(3));                //3  department
				mainProductLine.add(rs.getInt("M_Product_ID"));   //4
	            mainProductLine.add(rs.getBigDecimal("AmountDr"));//5
	            mainProductLine.add(rs.getBigDecimal("Qty"));     //6
	            mainProductLine.add(0);	                          //7
	            
	            old_production_head_id.add(rs.getInt("T_BudgetProduction_ID"));//8
	            productionHeadData.add(mainProductLine);	            	         
	        }
//			if (productionHeadData == null || productionHeadData.isEmpty()) {
//			    return;
//			}
			mainProduct_List.addAll(productionHeadData);
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
	}//getProductionHeadData
	
	private ArrayList getProductionLineData(int t_budgetproduction_id) {
		

		ArrayList productionLineData = new ArrayList();
		String sql = " SELECT M_Product_ID, Qty, AmountDr, AmountCr, T_BudgetProductionLine_ID "
				+ " FROM T_BudgetProductionLine where T_BudgetProduction_ID = ? ;";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, t_budgetproduction_id);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector productionLine = new Vector();

				productionLine.add(rs.getInt("M_Product_ID"));   //0				
				productionLine.add(rs.getBigDecimal("Qty"));     //1
				productionLine.add(rs.getBigDecimal("AmountDr"));//2
				productionLine.add(rs.getBigDecimal("AmountCr"));//3
				productionLine.add(rs.getInt("T_BudgetProductionLine_ID"));//4
				
	            productionLineData.add(productionLine);	            	         
	        }
					
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return productionLineData;
	}//getProductionLineData
	
	private boolean isBOM(int prodId) {
	    String sql = "SELECT COUNT(*) FROM M_Product WHERE IsBOM = 'Y' AND M_Product_ID = ?";
	    // returns -1 if error, 0 if not found, 1 if found
	    return DB.getSQLValue(null, sql, prodId) > 0;
	}
	
//	private boolean isBOM(int prodId) {
//	    String sql = "SELECT 1 FROM M_Product WHERE IsBOM = 'Y' AND M_Product_ID = ?";
//
//	    PreparedStatement pstmt = null;
//	    ResultSet rs = null;
//	    try (pstmt = DB.prepareStatement(sql, null)) {
//	        pstmt.setInt(1, prodId);
//
//	        try (rs = pstmt.executeQuery()) {
//	            return rs.next(); // true if row exists
//	        }
//
//	    } catch (SQLException e) {
//	        log.log(Level.SEVERE, sql, e);
//	    }finally {
//			DB.close(rs, pstmt);
//			rs = null;
//			pstmt = null;
//		}
//
//	    return false;
//	}//isBOM
	
	private int getAccountIdByProductID(int prodId) {
	    String sql = "SELECT P_Asset_Acct FROM M_Product_Acct WHERE M_Product_ID = ?";
	  
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    int accountId = 0;
	    try {
	    	
	    	pstmt = DB.prepareStatement(sql.toString(), null);						
	        pstmt.setInt(1, prodId);
	        rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	           accountId = rs.getInt(1);	          
	        }	        

	    } catch (SQLException e) {
	        log.log(Level.SEVERE, sql, e);
	    }finally {
	        DB.close(rs, pstmt);
	        pstmt = null;
	        rs = null;
	    }
	    
	    return accountId;
	}//getAccountIdByProductID
	
	private int getCOGSId(int id) {
//		String sql = "select value,* from c_elementvalue where isActive = 'Y' and c_elementvalue_id = 
//	     (select account_id from c_validcombination where isActive = 'Y' and c_validcombination_id=
//                 (SELECT p_COGS_acct FROM m_product_acct WHERE M_Product_ID = ? and isactive = 'Y'))";
		String sql = " SELECT ev.c_elementvalue_ID\n"
				+ " FROM c_elementvalue ev\n"
				+ " JOIN c_validcombination vc \n"
				+ "    ON vc.account_id = ev.c_elementvalue_id\n"
				+ " JOIN m_product_acct pa \n"
				+ "    ON pa.p_cogs_acct = vc.c_validcombination_id\n"
				+ " WHERE ev.issummary='N' and ev.isactive = 'Y'\n"
				+ " AND vc.isactive = 'Y'\n"
				+ " AND pa.isactive = 'Y'\n"
				+ " AND pa.m_product_id = ?;";
		
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    int accountId = 0;
	    try {
	    	
	    	pstmt = DB.prepareStatement(sql.toString(), null);						
	        pstmt.setInt(1, id);
	        rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            accountId = rs.getInt(1);	            
	        }	        

	    } catch (SQLException e) {
	        log.log(Level.SEVERE, sql, e);
	    }finally {
	        DB.close(rs, pstmt);
	        pstmt = null;
	        rs = null;
	    }
		return accountId;
	}//getCOGSId
	
	private int getRevenueId(int id) {
//		String sql = "select value,* from c_elementvalue where isActive = 'Y' and c_elementvalue_id = \n"
//				+ "     (select account_id from c_validcombination where isActive = 'Y' and c_validcombination_id=\n"
//				+ "                  (SELECT p_revenue_acct FROM m_product_acct WHERE M_Product_ID = ? and isactive = 'Y'))";
		
		String sql = " SELECT ev.c_elementvalue_ID\n"
				+ " FROM c_elementvalue ev\n"
				+ " JOIN c_validcombination vc \n"
				+ "    ON vc.account_id = ev.c_elementvalue_id\n"
				+ " JOIN m_product_acct pa \n"
				+ "    ON pa.p_revenue_acct = vc.c_validcombination_id\n"
				+ " WHERE ev.issummary='N' and ev.isactive = 'Y'\n"
				+ " AND vc.isactive = 'Y'\n"
				+ " AND pa.isactive = 'Y'\n"
				+ " AND pa.m_product_id = ?;";
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    int accountId =0;
	    try {
	    	
	    	pstmt = DB.prepareStatement(sql.toString(), null);						
	        pstmt.setInt(1, id);
	        rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            accountId = rs.getInt(1);	            
	        }	        

	    } catch (SQLException e) {
	        log.log(Level.SEVERE, sql, e);
	    }finally {
	        DB.close(rs, pstmt);
	        pstmt = null;
	        rs = null;
	    }
	    return accountId;
	}//getRevenueId
	
	private int getREId(String RE) {
		String sql = "SELECT c_elementvalue_id FROM c_elementValue WHERE issummary='N' and value =?";
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    int accountId =0;
	    try {
	    	
	    	pstmt = DB.prepareStatement(sql.toString(), null);						
	        pstmt.setString(1, RE);
	        rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            accountId = rs.getInt(1);	            
	        }	        

	    } catch (SQLException e) {
	        log.log(Level.SEVERE, sql, e);
	    }finally {
	        DB.close(rs, pstmt);
	        pstmt = null;
	        rs = null;
	    }
	    return accountId;
	}//getREId
	
	private void deleteAllExpenseData() {
		
		boolean deleteAll = true;
		for(int i = 0; i < old_expense_data_id.size() && deleteAll; i++) {
			int id = (int) old_expense_data_id.get(i);
    		if(!deleteRowFromDB(id)) {
    			deleteAll = false;
    		}
		}
		if(deleteAll) {
			totalDrAmountField.setValue(null);
			totalCrAmountField.setValue(null);
			differenceAmountField.setValue(null);
	    	
			LineRows.getChildren().clear();

			expense_line_value.clear();
			old_expense_data_id.clear();			
										    	
			clearExpenseFieldandVariableData();
			
			FDialog.info(m_WindowNo, null, "Done", "All expense data has been deleted successfully.");
		}else {
			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete All Expense Data!");
		}
	}//deleteAllExpenseData
	
	private void deleteAllPurchaseData() {
		
		boolean deleteAll = true;
		for(int i = 0; i < old_purchase_data_id.size() && deleteAll; i++) {
			int id = (int) old_purchase_data_id.get(i);
    		if(!deleteRowFromDB(id)) {
    			deleteAll = false;
    		}
		}
		if(deleteAll) {
			totalDrAmountField.setValue(null);
			totalCrAmountField.setValue(null);
			differenceAmountField.setValue(null);
	    	
			LineRows.getChildren().clear();

			purchase_line_value.clear();
			old_purchase_data_id.clear();						
	    	
			clearProductionFieldandVariableData();
			FDialog.info(m_WindowNo, null, "Done", "All purchase data has been deleted successfully.");
		}else {
			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete All purchase Data!");
		}
	}//deleteAllPurchaseData

	private void deleteAllSalesData() {
	
		boolean deleteAll = true;
		for(int i = 0; i < old_sales_data_id.size() && deleteAll; i++) {
			int id = (int) old_sales_data_id.get(i);
			if(!deleteRowFromDB(id)) {
				deleteAll = false;
			}
		}
		if(deleteAll) {
			totalDrAmountField.setValue(null);
			totalCrAmountField.setValue(null);
			differenceAmountField.setValue(null);
	    	
			LineRows.getChildren().clear();
			
			sales_List.clear();
			old_sales_data_id.clear();						
	    	
			clearSalesFieldandVariableData();
			FDialog.info(m_WindowNo, null, "Done", "All sales data has been deleted successfully.");
		}else {
			FDialog.error(m_WindowNo, null, "Error", "Failed to Delete All Sales Data!");
		}
	}//deleteAllSalesData
	
	private boolean isDeleting = false; 
	private boolean deleteRowFromDB(int tBudgetId) {
		boolean isDone = true;
	    if (isDeleting) {
	        System.out.println("Delete already in progress, skipping...");
	        isDone = false;
	    }
	    isDeleting = true;
	    
	    System.out.println("deleteRowFromDB called with id: " + tBudgetId);
	    
	    String trxName = Trx.createTrxName("DEL_BUDGET");
	    Trx trx = null;
	    
	    try {
	        trx = Trx.get(trxName, true);
	        trx.start();
	        
	        if (!trx.isActive()) {
	            System.out.println("Transaction could not be started.");
	            if (trx != null){
					trx.close();
					set_TrxName(null);
				}
	            return false;
	        }
	        
	        int rows = DB.executeUpdate(
	            "DELETE FROM T_Budget WHERE T_Budget_ID = " + tBudgetId,
	            trxName
	        );
	        System.out.println("rows deleted: " + rows);
	        
	        if (rows > 0) {
	            trx.commit(); 	                 
	            System.out.println("Delete committed successfully");
	            isDone = true;
	        } else {
	            System.out.println("No rows deleted - ID not found: " + tBudgetId);
	            isDone = false;
	        }
	        
	    } catch (Exception e) {
	        System.out.println("delete exception: " + e.getMessage());
	        e.printStackTrace();
	        if (trx != null) {
	            try { 
	            	trx.rollback();
	            } catch (Exception ex) { ex.printStackTrace(); }
	        }
	        isDone = false;
	    } finally {
	        if (trx != null) {
	            try { 
	            	trx.close();
	            	trx = null;
	            } catch (Exception ex) { ex.printStackTrace(); }
	        }
	        isDeleting = false;
	    }
	    return isDone;
	}//deleteRowFromDB
	
	private boolean isDeleteingProduction = false;
	private boolean deleteProductHeadFromDB(int tBudgetProductionId) {
	    if (isDeleteingProduction) {
	        System.out.println("Delete already in progress, skipping...");
	        return false;
	    }
	    isDeleteingProduction = true;
	    boolean deleteDone = true;
	    System.out.println("deleteProductHeadFromDB called with id: " + tBudgetProductionId);

	    String trxName = Trx.createTrxName("DEL_BUDGET_PROD");
	    Trx trx = null;

	    try {
	        trx = Trx.get(trxName, true);
	        trx.start();

	        if (!trx.isActive()) {
	            System.out.println("Transaction could not be started.");
	            if (trx != null){
					trx.close();
					set_TrxName(null);
				}
	            return false;
	        }

	        int rows = DB.executeUpdate(
	            "DELETE FROM T_BudgetProduction WHERE T_BudgetProduction_ID = " + tBudgetProductionId,
	            trxName
	        );
	        System.out.println("rows deleted: " + rows);

	        if (rows > 0) {
	            trx.commit();	              
	            System.out.println("Delete committed successfully");
	            deleteDone = true;
	        } else {
	            System.out.println("No rows found for id: " + tBudgetProductionId);
	            deleteDone = false;
	        }
	    } catch (Exception e) {
	        System.out.println("delete exception: " + e.getMessage());
	        e.printStackTrace();
	        if (trx != null) {
	            try { trx.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
	        }
	        deleteDone = false;
	    } finally {
	        if (trx != null) {
	            try { trx.close(); trx = null;} catch (Exception ex) { ex.printStackTrace(); }
	        }
	        isDeleteingProduction = false;
	    }
	    return deleteDone;
	}//deleteProductHeadFromDB
	
	private boolean isDeletingProductionLine = false;
	private boolean deleteProductLineFromDB(int tBudgetProductionId) {
	    if (isDeletingProductionLine) {
	        System.out.println("Delete already in progress, skipping...");
	        return false;
	    }
	    isDeletingProductionLine = true;
	    boolean deleteDone = true;
	    System.out.println("deleteProductLineFromDB called with id: " + tBudgetProductionId);

	    String trxName = Trx.createTrxName("DEL_BUDGET_PROD_LINE");
	    Trx trx = null;

	    try {
	        trx = Trx.get(trxName, true);
	        trx.start();

	        if (!trx.isActive()) {
	            System.out.println("Transaction could not be started.");
	            if (trx != null){
					trx.close();
					set_TrxName(null);
				}
	            return false;
	        }

	        int rows = DB.executeUpdate(
	            "DELETE FROM T_BudgetProductionLine WHERE T_BudgetProduction_ID = " + tBudgetProductionId,
	            trxName
	        );
	        System.out.println("rows deleted: " + rows);

	        if (rows > 0) {
	            trx.commit(); 	             
	            System.out.println("Delete committed successfully");
	            deleteDone = true;
	        } else {
	            System.out.println("No rows found for T_BudgetProduction_ID: " + tBudgetProductionId);
	            deleteDone = false;
	        }

	    } catch (Exception e) {
	        System.out.println("delete exception: " + e.getMessage());
	        e.printStackTrace();
	        if (trx != null) {
	            try { trx.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
	        }
	        deleteDone = false;
	    } finally {
	        if (trx != null) {
	            try { trx.close(); trx = null;} catch (Exception ex) { ex.printStackTrace(); }
	        }
	        isDeletingProductionLine = false;
	    }
	    return deleteDone;
	}//deleteProductLineFromDB
	
	private BigDecimal getRateByProductID(int prod_id, int costCenterId) {

//	    String sql = "SELECT costingmethod FROM M_Product_Acct WHERE isActive = 'Y' AND M_Product_ID = ?";
//	    String costingmethod = "";
//	    PreparedStatement pstmt = null;
//	    ResultSet rs = null;
//
//	    try {
//	        pstmt = DB.prepareStatement(sql, null);
//	        pstmt.setInt(1, prod_id);
//	        rs = pstmt.executeQuery();
//	        if (rs.next()) {
//	            costingmethod = rs.getString(1);
//	        }
//	    } catch (SQLException e) {
//	        log.log(Level.SEVERE, sql, e);
//	        return null;
//	    } finally {
//	        DB.close(rs, pstmt);
//	        rs = null; pstmt = null;
//	    }
//
//	    PreparedStatement ps = null;
//	    ResultSet rs2 = null;
//
//	    if (costingmethod != null && costingmethod.equals("I")) {
//	        String sql2 = "SELECT SUM(c.CurrentCostPrice), SUM(c.CurrentCostPriceLL) " +
//	                      "FROM M_Cost c " +
//	                      "LEFT JOIN M_CostElement ce ON (c.M_CostElement_ID = ce.M_CostElement_ID) " +
//	                      "WHERE ce.CostingMethod = ? AND c.m_product_id = ? AND c.ad_org_id = ?";
//	        try {
//	            ps = DB.prepareStatement(sql2, null);
//	            ps.setString(1, costingmethod);
//	            ps.setInt(2, prod_id);
//	            ps.setInt(3, costCenterId);
//	            rs2 = ps.executeQuery();
//	            if (rs2.next()) {
//	                BigDecimal rate = rs2.getBigDecimal(1);
//	                return rate != null ? rate : BigDecimal.ZERO;
//	            }
//	        } catch (SQLException e) {
//	            log.log(Level.SEVERE, sql2, e);
//	            return null;
//	        } finally {
//	            DB.close(rs2, ps);
//	            rs2 = null; ps = null;
//	        }
//
//	    } else {
//	        String sql3 = "SELECT SUM(c.CurrentCostPrice), SUM(c.CurrentCostPriceLL) " +
//	                      "FROM M_Cost c " +
//	                      "LEFT JOIN M_CostElement ce ON (c.M_CostElement_ID = ce.M_CostElement_ID) " +
//	                      "WHERE ce.CostingMethod <> 'I' AND c.m_product_id = ? AND c.ad_org_id = ?";
//	        try {
//	            ps = DB.prepareStatement(sql3, null);
//	            ps.setInt(1, prod_id);
//	            ps.setInt(2, costCenterId);
//	            rs2 = ps.executeQuery();
//	            if (rs2.next()) {
//	                BigDecimal totalCost   = rs2.getBigDecimal(1);
//	                BigDecimal totalCostLL = rs2.getBigDecimal(2);
//	                if (totalCost == null)   totalCost   = BigDecimal.ZERO;
//	                if (totalCostLL == null) totalCostLL = BigDecimal.ZERO;
//	                return totalCost.add(totalCostLL);
//	            }
//	        } catch (SQLException e) {
//	            log.log(Level.SEVERE, sql3, e);
//	            return null;
//	        } finally {
//	            DB.close(rs2, ps);
//	            rs2 = null; ps = null;
//	        }
//	    }
		
		String sql = "SELECT StdRate \n"
				+ "				FROM T_ProductBudgetRate \n"
				+ "				WHERE isActive = 'Y'\n"
				+ "				AND M_Product_ID = ?\n"
				+ "				AND (AD_Org_ID = ? OR AD_Org_ID = 0)\n"
				+ "				ORDER BY AD_Org_ID DESC\n"
				+ "				FETCH FIRST 1 ROW ONLY";
	    BigDecimal stdRate = Env.ZERO;
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;

	    try {
	        pstmt = DB.prepareStatement(sql, null);
	        pstmt.setInt(1, prod_id);
	        pstmt.setInt(2, costCenterId);
	        rs = pstmt.executeQuery();
	        if (rs.next()) {
	        	stdRate = rs.getBigDecimal(1);
	        }
	    } catch (SQLException e) {
	        log.log(Level.SEVERE, sql, e);	        
	    } finally {
	        DB.close(rs, pstmt);
	        rs = null; pstmt = null;
	    }

	    return stdRate;
	}//getRateByProductID
	
	
	private boolean updateBudgetStatusToCO(int tBudgetId) {
	    System.out.println("updateBudgetStatusToCO called with id: " + tBudgetId);

	    String trxName = Trx.createTrxName("UPD_BUDGET_CO");
	    Trx trx = null;
	    boolean isUpdate = false;
	    try {
	        trx = Trx.get(trxName, true);
	        trx.start();

	        if (!trx.isActive()) {
	            System.out.println("Transaction could not be started.");
	            return false;
	        }

	        int rows = DB.executeUpdate(
	        	    "UPDATE T_Budget SET Status = 'CO'" +
	        	    " WHERE T_Budget_ID = " + tBudgetId,
	        	    trxName
	        	);

	        System.out.println("Updated T_Budget ID: " + tBudgetId + " rows affected: " + rows);

	        if (rows > 0) {
	            trx.commit();      
	            System.out.println("Update committed successfully");
	            isUpdate = true;
	        } else {
	            System.out.println("No rows found for id: " + tBudgetId);
	            isUpdate = false;
	        }

	    } catch (Exception e) {
	        System.out.println("update exception: " + e.getMessage());
	        e.printStackTrace();
	        if (trx != null) {
	            try { trx.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
	        }
	        isUpdate = false;
	    } finally {
	        if (trx != null) {
	            try { trx.close(); } catch (Exception ex) { ex.printStackTrace(); }
	        }
	    }
	    return isUpdate;
	}
	
	private String getProdCode(int productId) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
    	String code = "";
    	String sql = " Select value from m_product where AD_Client_ID = ? and M_Product_ID = ? ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, AD_Client_ID);
			pstmt.setInt(2, productId);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				code = rs.getString(1);
			}
		}catch(Exception e1) {
			log.log(Level.SEVERE, sql, e1);
			
		}finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return code;
    }//getProdCode
	
	private String getCOAName(int c_elementvalue_id) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
    	String codeName = "";
    	String sql = " Select value ||'-'|| name from c_elementvalue where AD_Client_ID = ? and c_elementvalue_id = ? ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, AD_Client_ID);
			pstmt.setInt(2, c_elementvalue_id);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				codeName = rs.getString(1);
			}
		}catch(Exception e1) {
			log.log(Level.SEVERE, sql, e1);
			
		}finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return codeName;
    }//getCOAName

}

