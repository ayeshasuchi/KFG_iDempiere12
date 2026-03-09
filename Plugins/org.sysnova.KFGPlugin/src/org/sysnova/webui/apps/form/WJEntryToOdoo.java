package org.sysnova.webui.apps.form;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.sysnova.webui.factory.JEntryToOdoo;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;


public class WJEntryToOdoo extends JEntryToOdoo implements IFormController, EventListener<Event>, ValueChangeListener

{
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WJEntryToOdoo.class);
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel parameterPanel = new Panel();
	private Label orgLabel = new Label();
	private Listbox orgField = new Listbox();
	
	private Label periodLabel = new Label();
	private Label periodToLabel = new Label();
	private Listbox periodField = new Listbox();
	private Listbox periodToField = new Listbox();
	private Label yearLabel = new Label();
	private Listbox yearField = new Listbox();
	private VerticalBox selectionPanel = new VerticalBox();
	ArrayList productList =new ArrayList();
	private int AD_Org_ID=0;
	private int C_Period_ID=0;
	private int ToC_Period_ID = 0;
	private int C_Year_ID = 0;
	
	public WJEntryToOdoo() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");

			 confirmPanel = new ConfirmPanel(true);
			 try {
				dynParameter();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			//	Top Selection Panel
			 createSelectionPanel();
			//	Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
	}
	
	@Override
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::"+name);
		if (value == null)
		{
			AD_Org_ID=0;
		}
		else
		{	
			//System.out.println("valueChange::value"+value);
			if(((String)name).equals("AD_Org_ID"))
			{
				//System.out.println("valueChange===value::||"+value+"||");
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
				}
				else
				{
					AD_Org_ID=0;
				}
				//System.out.println("valueChange===AD_Org_ID::"+AD_Org_ID);
			}
			else
			{
				//System.out.println("=======else1=======");
			}
		}
		if((""+name).equals("C_Period_ID"))
		{
			C_Period_ID=Integer.parseInt((""+value));
		}
	}
	
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source == periodField)
		{
			KeyNamePair productCategoryFieldKeyNamePair = null;
			Object productCategoryFieldvalue =null;
			Object productCategoryFieldName =null;
			ListItem listitemProductCategory = periodField.getSelectedItem();
			
			if (listitemProductCategory != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
				productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
				productCategoryFieldName=productCategoryFieldKeyNamePair.getName();
				C_Period_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
				if(C_Period_ID > 0)
				{
					yearField.setDisabled(true);
				}
				else
				{
					yearField.setDisabled(false);
				}

			}
			
		}
		else if(source == periodToField)
		{

			KeyNamePair productCategoryFieldKeyNamePair = null;
			Object productCategoryFieldvalue =null;
			Object productCategoryFieldName =null;
			ListItem listitemProductCategory = periodToField.getSelectedItem();
			
			if (listitemProductCategory != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
				productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
				productCategoryFieldName=productCategoryFieldKeyNamePair.getName();
				ToC_Period_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
				if(ToC_Period_ID > 0)
				{
					yearField.setDisabled(true);
				}
				else
				{
					yearField.setDisabled(false);
				}

			}
			
		
			
		}
		else if (source == orgField)
		{
			
			KeyNamePair productCategoryFieldKeyNamePair = null;
			Object productCategoryFieldvalue =null;
			Object productCategoryFieldName =null;
			ListItem listitemProductCategory = orgField.getSelectedItem();
			
			if (listitemProductCategory != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
				productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
				productCategoryFieldName=productCategoryFieldKeyNamePair.getName();
				AD_Org_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();

			}
			
		}
		else if (source == yearField)
		{
			KeyNamePair productCategoryFieldKeyNamePair = null;
			Object productCategoryFieldvalue =null;
			Object productCategoryFieldName =null;
			ListItem listitemProductCategory = yearField.getSelectedItem();
			
			if (listitemProductCategory != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
				productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
				productCategoryFieldName=productCategoryFieldKeyNamePair.getName();
				C_Year_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
				if(C_Year_ID > 0)
				{
					periodField.setDisabled(true);
					periodToField.setDisabled(true);
				}
				else
				{
					periodField.setDisabled(false);
					periodToField.setDisabled(false);
				}

			}
			
			
		}
		
		if (source instanceof Button)
		{
			if(AD_Org_ID == 0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Please Select Organization");
				return;
			}
			if(C_Period_ID == 0 && C_Year_ID == 0)
			{
				
				FDialog.error(m_WindowNo, form, "Error", "Please Select Year or Period");
				return;
			}
			if(ToC_Period_ID == 0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Please Select Year or Period");
				return;	
			}
			if(C_Period_ID != 0 && ToC_Period_ID != 0)
			{
				MPeriod s_period = new MPeriod(Env.getCtx(), C_Period_ID,null);
				
				MPeriod e_period = new MPeriod(Env.getCtx(), ToC_Period_ID,null);
				if((e_period.getStartDate()).compareTo(s_period.getStartDate()) < 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "To Period Must Greater Than From Period");
					return;
				}
				  
			}
			
			try {
				FDialog.ask(m_WindowNo, form,"", "Do U Want To Export?", new Callback<Boolean>() {
					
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
			catch (Exception e1) {
				
			}

			/*
			boolean ask=FDialog.ask(m_WindowNo, form, "Do U Want To Export?");
			if(ask)
			{
				cmd_save();
				
			}*/
		}
	}
	/*
	@Override
	protected void initForm() 
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");

			 confirmPanel = new ConfirmPanel(true);
			 try {
				dynParameter();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			//	Top Selection Panel
			 createSelectionPanel();
			//	Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
	}*/
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Organization
		
		//MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		//orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		//orgField.addValueChangeListener(this);
	
		
		
	}
	
	
	
	private void createSelectionPanel ()
	{
		
		Caption caption = new Caption("Data Export"); //01 Aug 09

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		
		orgLabel.setValue("Organization");
		row1.appendCellChild(orgLabel.rightAlign(),1);
		KeyNamePair[] orgKeyNamePair = getOrg();
		
		orgField.setRows(1);
		orgField.setMold("select");
		for (int i = 0; i < orgKeyNamePair.length; i++)
		{
			orgField.appendItem(orgKeyNamePair[i].getName(), orgKeyNamePair[i]);
		}
		row1.appendCellChild(orgField,3);
		orgField.setWidth("200px");
		orgField.addEventListener(Events.ON_SELECT, this);
		
		
		yearLabel.setValue("Year");
		row1.appendCellChild(yearLabel.rightAlign(),1);
		KeyNamePair[] yearKeyNamePair = getYear();
		yearField.setRows(1);
		yearField.setMold("select");
		for (int i = 0; i < yearKeyNamePair.length; i++)
		{
			yearField.appendItem(yearKeyNamePair[i].getName(), yearKeyNamePair[i]);
		}
		row1.appendCellChild(yearField,2);
		yearField.addEventListener(Events.ON_SELECT, this);
		

		periodLabel.setValue("From Period");
		row1.appendCellChild(periodLabel.rightAlign(),1);
		KeyNamePair[] periodKeyNamePair = getPeriod();
		
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setName("selectionLicator");
		for (int i = 0; i < periodKeyNamePair.length; i++)
		{
			periodField.appendItem(periodKeyNamePair[i].getName(), periodKeyNamePair[i]);
		}
		row1.appendCellChild(periodField,2);
		periodField.addEventListener(Events.ON_SELECT, this);

		
		
		periodToLabel.setValue("To Period");
		row1.appendCellChild(periodToLabel.rightAlign(),1);
		KeyNamePair[] periodToKeyNamePair = getPeriod();
		
		periodToField.setRows(1);
		periodToField.setMold("select");
		periodToField.setName("selectionLicator");
		for (int i = 0; i < periodKeyNamePair.length; i++)
		{
			periodToField.appendItem(periodKeyNamePair[i].getName(), periodKeyNamePair[i]);
		}
		row1.appendCellChild(periodToField,2);
		periodToField.addEventListener(Events.ON_SELECT, this);
		
		

		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", true);
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		/*
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		*/
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		confirmPanel.setEnabled("Ok", true);
	}
	
	
	private KeyNamePair[] getPeriod()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql="";
		
		sql="";
		sql = ""+
					" SELECT " +
					" C_Period_ID,name " +
					" FROM  C_Period "+ 
					" WHERE AD_Client_ID = " +AD_Client_ID+
					" ORDER BY C_Period_ID";
			
		
		System.out.println("sql"+sql);	
					
		return DB.getKeyNamePairs(sql, true);	
	}
	
	private KeyNamePair[] getOrg()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql="";
		
		sql="";
		sql = ""+
					" SELECT " +
					" AD_Org_ID,name " +
					" FROM  AD_Org "+ 
					" WHERE AD_Client_ID = " +AD_Client_ID+
					" AND lower(name) like '%limited%' "+
					" ORDER BY name";
			
		
		System.out.println("sql"+sql);	
					
		return DB.getKeyNamePairs(sql, true);	
	}
	
	private KeyNamePair[] getYear()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql="";
		
		sql="";
		sql = ""+
					" SELECT " +
					" c_year_id,fiscalyear " +
					" FROM  c_year "+ 
					" WHERE ad_client_id = " +AD_Client_ID+
					" ORDER BY c_year_id";
			
		
		System.out.println("sql"+sql);	
					
		return DB.getKeyNamePairs(sql, true);	
	}
	
	
	
	private KeyNamePair[] getYearWisePeriod(int C_Year_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql="";
		
		sql="";
		sql = ""+
					" SELECT " +
					" C_Period_ID,name " +
					" FROM  C_Period "+ 
					" WHERE AD_Client_ID = " +AD_Client_ID+
					" AND C_Year_ID = "+C_Year_ID+
					" ORDER BY C_Period_ID";
			
		
		System.out.println("sql"+sql);	
					
		return DB.getKeyNamePairs(sql, true);	
	}
	
	
	private KeyNamePair[] getPeriodRange(int FromC_Period_ID,int ToC_Period_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql="";
		
		sql="";
		sql = ""+
					" SELECT " +
					" C_Period_ID,name " +
					" FROM  C_Period "+ 
					" WHERE AD_Client_ID = " +AD_Client_ID+
					" AND (select startdate from c_period where c_period_id = " +FromC_Period_ID+
					" ) <= startdate "+
					" AND (select enddate from c_period where c_period_id = "+ToC_Period_ID+
					" ) >= enddate "+
					" ORDER BY C_Period_ID";
			
		
		System.out.println("sql"+sql);	
					
		return DB.getKeyNamePairs(sql, true);	
	}
	
	
	
	private void cmd_save() throws Exception
	{
		String info="";
		if(AD_Org_ID > 0 && C_Period_ID > 0 && ToC_Period_ID > 0 &&  C_Year_ID == 0)
		{	
			dispose();
			KeyNamePair[] periodrangeKeyNamePair = getPeriodRange(C_Period_ID,ToC_Period_ID);
			for (int i = 0; i < periodrangeKeyNamePair.length; i++)
			{
				if( periodrangeKeyNamePair[i].getKey() > 0)
				{
					int RC_Period_ID =  periodrangeKeyNamePair[i].getKey();
					productList = getInfo(RC_Period_ID);
					if(productList !=null && productList.size()>0)
					{
						createCSVFile();
						
						if (count > 0)
							info = count + " Rows Exported";
						else
							info = "No Data Found";
						dispose();
					}
					else
						info = "No Data Found";
					
				}
				
			}
			
			dispose();
			clearAll();
			//SessionManager.getAppDesktop().closeActiveWindow();
			FDialog.info(m_WindowNo, form, info);
		}
		if(AD_Org_ID > 0 && C_Year_ID > 0 && C_Period_ID == 0 && ToC_Period_ID == 0)
		{
			dispose();
			KeyNamePair[] periodKeyNamePair = getYearWisePeriod(C_Year_ID);
			for (int i = 0; i < periodKeyNamePair.length; i++)
			{
				if( periodKeyNamePair[i].getKey() > 0)
				{
					int yc_period_id =  periodKeyNamePair[i].getKey();
					productList = getInfo(yc_period_id);
					if(productList !=null && productList.size()>0)
					{
						createCSVFile();
						if (count > 0)
							info = count + " Rows Exported";
						else
							info = "No Data Found";
						dispose();
					}
					else
						info = "No Data Found";
				}
			}
			dispose();
			clearAll();
			//SessionManager.getAppDesktop().closeActiveWindow();
			FDialog.info(m_WindowNo, form, info);
		}
			
		
	}
	
	String FileName = null;
	int count = 0;
	public ArrayList getInfo(int C_Period_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int row = 0;
		sql.append(
				" select case when row_number() over (order by dateacct) = 1 then '' || ',' || (replace(org.name, ' ', '')|| '_' || replace(period.name, '-', ''))  ||" +
				"  ','||1|| ','||company.name || ',' ||operiod.name || ',' || OdooAcct.name " +
				" || ','||1|| ','|| operiod.name || ','|| amtacctcr || ',' || amtacctdr " +
				" || ','|| orgu.name "+
				" else " +
				" ',,,,,,' ||OdooAcct.name || ',' ||1|| ','|| operiod.name || ','|| amtacctcr|| ',' || amtacctdr || ','|| " +
				" orgu.name end  as acct "+
				" ,row_number() over (order by dateacct)"+
				" ,replace(org.name, ' ', '')|| '_' || replace(period.name, '-', '') as filename,(dateacct::date)" +
				" ,OdooBP.name as bp"+
				" ,OdooPro.name as product"+
				" FROM "+ 
				" (SELECT * FROM fact_Acct fact"+ 
				" Where "+
				" (fact.ad_org_id in(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "+
				" SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = " +AD_Org_ID+
				" UNION SELECT org.ad_org_id, org.parent_org_id "+
				" FROM included_ad_orginfo orgr, ad_orginfo org "+
				" WHERE orgr.ad_org_id = org.parent_org_id) " +
				" SELECT ad_org_id FROM included_ad_orginfo))"+
				" and fact.C_Period_id = " +C_Period_ID +
				" AND fact.postingtype = 'A' " +
				" ) as fact " +
				" join c_period as period on (fact.c_period_id = period.c_period_id) " +
				" left join t_odooperiod operiod on (operiod.c_period_id = fact.c_period_id) " +
				" join ad_org org on (org.ad_org_id = " +AD_Org_ID+ ") " +
				" join ad_org orgu on (orgu.ad_org_id = fact.ad_org_id) " +
				" join T_OdooCompany company on (company.ad_org_id = " +AD_Org_ID+ ") " +
				" join T_OdooAcct OdooAcct on (OdooAcct.account_id = fact.account_id) " +
				" left join T_OdooBP OdooBP on (OdooBP.c_bpartner_id = fact.c_bpartner_id)"+
				" left join T_OdooProduct OdooPro on (OdooPro.m_product_id = fact.m_product_id)"+
				//" left join M_Product mp on (mp.M_Product_id = fact.M_product_ID)" +
				//" where fact.ad_org_id = " +AD_Org_ID+	
				" order by row_number,fact.account_id"
				);
		System.out.println("sql"+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				String Final;
				if(row==0)
				{
					Final = rs.getDate(4).toString() + ',' + rs.getString(1) + ',' + rs.getDate(4).toString()+ ',' + '0'+ ',' + '0';

				}
				else
				{
					if(rs.getString(5) != null)
						Final = rs.getString(1) + ',' + rs.getDate(4).toString()+ ',' + rs.getString(5);
					else
						Final = rs.getString(1) + ',' + rs.getDate(4).toString()+ ',' + '0';
					
					if(rs.getString(6) != null)
						Final = Final + ',' + rs.getString(6);
					else
						Final = Final + ',' + '0';


				}
				line.add(Final);
				FileName = rs.getString(3);
				System.out.println(rs.getDate(4).toString());
				System.out.println(Final);
				data.add(line);
				row++;
			}
			rs.close();
			pstmt.close();
			rs = null;
			pstmt = null;
			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	}
	
	
	private void createCSVFile()
	{
		PrintWriter pw = null;
		
		
		String postFix = null;
		if(AD_Org_ID != 0)
		{
			MOrg Org = new MOrg(Env.getCtx(), AD_Org_ID, null);
			if(Org.getAD_Client_ID() == 1000000)
				postFix = "_Kfg";
			else if(Org.getAD_Client_ID() == 1000001)
				postFix = "_Kfil";
			else if(Org.getAD_Client_ID() == 1000002)
				postFix = "_Kml";
		}
		
			
		try {
		    pw = new PrintWriter(new File("/u01/Odoo/Export/" + FileName+postFix+ ".csv"));
		} catch (FileNotFoundException e) {
		    e.printStackTrace();
		}
		StringBuilder builder = new StringBuilder();
		String ColumnNamesList = "date,id,name,journal_id/id,company_id/id,period_id/id,line_id/account_id/id,line_id/journal_id/id,line_id/period_id/id,line_id/credit,line_id/debit,line_id/name,line_id/date,line_id/partner_id/id,line_id/product_id/id";
		// No need give the headers Like: id, Name on builder.append
		builder.append(ColumnNamesList +"\n");
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			//System.out.println(productLine.get(0));
			builder.append(productLine.get(0));
			builder.append('\n');
			count++;
		}
		pw.write(builder.toString());
		pw.close();
		System.out.println("done!");
		
	}
	
	public void dispose()
	{
		if(productList.size() > 0)
			productList.clear();
	}
	
	public void clearAll()
	{
		AD_Org_ID = 0;
		C_Period_ID = 0;
		ToC_Period_ID = 0;
		C_Year_ID = 0;
		periodField.clearSelection();
		periodToField.setValue(null);
		yearField.setValue(null);
		orgField.setValue(null);
		yearField.setDisabled(false);
		periodField.setDisabled(false);
		periodToField.setDisabled(false);
	}

}