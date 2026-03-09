package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.KfgASOWiseBPAssign;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.X_C_BPartner;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WKfgASOWiseBPAssign extends KfgASOWiseBPAssign implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	private static CLogger log = CLogger.getCLogger(WKfgASOWiseBPAssign.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	private Label SRLabel = new Label();
	private Listbox AsmField = new Listbox();
	private Label regionLabel = new Label("Region");
	private Listbox regionField = new Listbox();
	private VerticalBox selectionPanel = new VerticalBox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectProd1 = new Groupbox();
	private Groupbox grpSelectProd2 = new Groupbox();
	int AD_User_ID = 0;
	int C_BP_Group_ID=0;
	KeyNamePair[]  BPList;
	KeyNamePair[]  ALLBPList;
	Row LeaveColRow=null;
	Panel EmpListPanel = new Panel();
	Panel ALLEmpListPanel = new Panel();
	Grid productLayout = new Grid();
	Grid ALLproductLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Rows ALLproductRows = ALLproductLayout.newRows();
	Row productRow=null;
	Row ALLproductRow=null;
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_selectionList1 = new ArrayList();
	Label BPName;
	Label ASName;
	private Button addBtn = new Button("Add");
	private Button rmvBtn = new Button("Remove");
	Panel addrmvpanel = new Panel();
	Trx trx = null;
	private String info="";
	ArrayList saveList = new ArrayList();
	
	private ArrayList BPList1 = new ArrayList();
	private ArrayList ALLBPList1 = new ArrayList();
	
	public WKfgASOWiseBPAssign()
	{
		// TODO Auto-generated method stub
				Env.setContext(Env.getCtx(), m_WindowNo, "", "");
				try
				{
					confirmPanel = new ConfirmPanel(true);
					dynParameter();
					createSelectionPanel();
					form.appendChild(grpSelectionPanel);
					createMainPanel();
					form.appendChild(confirmPanel);
					form.setBorder("normal");
				
				}
				catch(Exception e)
				{
					log.log(Level.SEVERE, "", e);
				}
	}
	
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if(source == AsmField )
		{
			ListItem listAsm = AsmField.getSelectedItem();
			Object EmpFieldvalue =null;
			KeyNamePair productCategoryFieldKeyNamePair = null;
			grpSelectProd.setVisible(false);
			grpSelectProd1.setVisible(false);
			grpSelectProd2.setVisible(false);
			
			if (listAsm != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listAsm.getValue();
				EmpFieldvalue= productCategoryFieldKeyNamePair.getKey();
				AD_User_ID=Integer.valueOf( EmpFieldvalue+"").intValue();
					if (AD_User_ID > 0)
					{						
						if(C_BP_Group_ID > 0 && AD_User_ID > 0)
						{
							addBPList(AD_User_ID);
							displaypart();
							addALLBPList(AD_User_ID,C_BP_Group_ID);
						}
					}
				}			
		}
		if(source == regionField )
		{
			ListItem listregion = regionField.getSelectedItem();
			Object regionFieldvalue =null;
			KeyNamePair regionFieldKeyNamePair = null;
			grpSelectProd.setVisible(false);
			grpSelectProd1.setVisible(false);
			grpSelectProd2.setVisible(false);
			
			if (listregion != null)
			{
				regionFieldKeyNamePair = (KeyNamePair)listregion.getValue();
				regionFieldvalue= regionFieldKeyNamePair.getKey();
				C_BP_Group_ID=Integer.valueOf( regionFieldvalue+"").intValue();
					if (C_BP_Group_ID > 0 && AD_User_ID > 0)
					{
						if(AD_User_ID > 0)
						{
							addBPList(AD_User_ID);
							displaypart();
							addALLBPList(AD_User_ID,C_BP_Group_ID);
						}
					}
				}			
		}
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//enableOK();
		}
		if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		if(source == addBtn){
			addBtnpanel();
		}
		if(source == rmvBtn){
			rmvBtnpanel();
		}
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
				isCheck();
		}
	}
	
	private void isCheck()
	{
		if(saveList.size() > 0)
		{
			try {
				FDialog.ask(m_WindowNo, form," Do you want to save ?", new Callback<Boolean>() {
					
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
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
			
			
		}
		else
		{
			FDialog.info(m_WindowNo, form, "Message","No Changes has been made");
			return;
		}
		
	}
	
	
	public void valueChange(ValueChangeEvent evt) {
		// TODO Auto-generated method stub
		
	}
	
	
	private void addBtnpanel(){
		
		addisCheck();
		ArrayList rmvlist = new ArrayList();
		
		if(rmvlist != null)
			rmvlist.clear();
		System.out.println("size" +ALLBPList1.size());
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				Vector productLine=(Vector)ALLBPList1.get(i);
				
				String BName = ((String)productLine.get(0));
				String asoName = ((String)productLine.get(1));
				String bp_ID=(String)productLine.get(2);
				addDisplay(bp_ID,BName,asoName);
				rmvlist.add(i);
				
				for(int j =0 ;j<saveList.size();j++)
				{
					Vector product=(Vector)saveList.get(j);
					
					String bp_ID1 = (String) product.get(0);
					if(bp_ID.compareTo(bp_ID1) ==0)
					{
						saveList.remove(j);
					}					
				}
				
				Vector<Object> line = new Vector<Object>();
				line.add(bp_ID);
				line.add("a");
				saveList.add(line);
			}
			
		}
		for(int j = 0; j < rmvlist.size(); j++)
		{
			 System.out.println(rmvlist.get(j));
			 int index = (Integer) rmvlist.get(j)-j;
			 ALLBPList1.remove(index);
		}
		System.out.println("size1" +ALLBPList1.size());
		addALLBPList1(0);

	}
	
	private void rmvBtnpanel(){
		
		rmvisCheck();
		ArrayList rmvlist1 = new ArrayList();
		
		if(rmvlist1 != null)
			rmvlist1.clear();
		
		for (int i = 0; i < m_selectionList1.size(); i++)
		{
			if (isSelectionSelected(m_selectionList1.get(i)))
			{
	
				Vector productLine=(Vector)BPList1.get(i);
				
				String BName = ((String)productLine.get(0));
				String bp_ID=(String)productLine.get(1);
				String asoname=(String)productLine.get(2); //added by Shusmita

				ALLaddDisplay(bp_ID,BName,asoname);
				rmvlist1.add(i);
				
				for(int j =0 ;j<saveList.size();j++)
				{
					Vector product=(Vector)saveList.get(j);
					
					String bp_ID1 = (String) product.get(0);
					if(bp_ID.compareTo(bp_ID1) ==0)
					{
						saveList.remove(j);
					}					
				}
				
				Vector<Object> line = new Vector<Object>();
				line.add(bp_ID);
				line.add("r"+asoname); //added by Shusmita
				saveList.add(line);
			}
		}
		
		for(int j = 0; j < rmvlist1.size(); j++)
		{
			 System.out.println(rmvlist1.get(j));
			 int index = (Integer) rmvlist1.get(j)-j;
			 BPList1.remove(index);
		}
		
		addBPList1(0);
	
	}
	
	
	
	private void addisCheck()
	{
		boolean isAtLeastOneSelected=false;
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				isAtLeastOneSelected=true;
			}
		}
		
		if(!isAtLeastOneSelected)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected to add.Please select the record.");
			return;
		}		
	}
	
	
	private void rmvisCheck()
	{
		boolean isAtLeastOneSelected1=false;
		
		for (int i = 0; i < m_selectionList1.size(); i++)
		{
			if (isSelectionSelected(m_selectionList1.get(i)))
			{
				isAtLeastOneSelected1=true;
			}
		}
		
		if(!isAtLeastOneSelected1)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected to remove.Please select the record.");
			//isEntered=false;// 29 July 09
			return;
		}
		
	}
	
	
	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub
		//m_selectionList.clear();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
			}
		}
		
	}
	
	
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private void createMainPanel ()
	{
		Caption caption = new Caption("All");
		grpSelectProd.setStyle("height:77%; width:44%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(false);
		
		Caption caption1 = new Caption("Assigned");
		grpSelectProd1.setStyle("height:77%;width:44%; left:56%;position:absolute; overflow:auto");
		form.appendChild(grpSelectProd1);
		grpSelectProd1.appendChild(caption1);
		grpSelectProd1.setVisible(false);
		
		Caption caption2 = new Caption("Add/Remove");
		grpSelectProd2.setStyle("height:77%;width:10%; left:45%;position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd2);
		grpSelectProd2.appendChild(caption2);
		grpSelectProd2.setVisible(false);
	}
	
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
	}
	
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("ASO");
		caption.setStyle("font-weight: bold;color:#666699");
		grpSelectionPanel.setStyle("font-weight: bold;background:#ccffff;color:#666699");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterPanel.setStyle("font-weight: bold;color:#666699");
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		SRLabel.setValue("ASO");
		SRLabel.setStyle("font-weight: bold;color:#666699");
		KeyNamePair[] AsmKeyNamePair = getAsm();
		AsmField.setRows(1);
		AsmField.setMold("select");
		
		for (int i = 0; i < AsmKeyNamePair.length; i++)
		{
			AsmField.appendItem(AsmKeyNamePair[i].getName(), AsmKeyNamePair[i]);
		}

		row1.appendCellChild(SRLabel.rightAlign(),1);
		AsmField.setEnabled(true);
		row1.appendCellChild(AsmField,2);
		AsmField.addEventListener(Events.ON_SELECT, this);
		
		regionLabel.setStyle("font-weight: bold;color:#666699");
		KeyNamePair[] regionKeyNamePair = getRegionAgentList();
		regionField.setRows(1);
		regionField.setMold("select");
		
		for (int i = 0; i < regionKeyNamePair.length; i++)
		{
			regionField.appendItem(regionKeyNamePair[i].getName(), regionKeyNamePair[i]);
		}
		row1.appendCellChild(regionLabel.rightAlign(),1);
		regionField.setEnabled(true);
		row1.appendCellChild(regionField,2);
		regionField.addEventListener(Events.ON_SELECT, this);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.setStyle("font-weight: bold; background:#ccffff; color:#666699");
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}
	
	public void  addBPList(int User_ID)
	{
		
		if(saveList.size()!=0)
		{
			saveList.clear();
		}
		
		if(BPList1.size() !=0)
		{
			BPList1.clear();
		}
		
		if(m_selectionList1.size() != 0)
		{
			m_selectionList1.clear();
		}
		
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}

		if(productRow != null)
		{
			productRow.getChildren().clear();			
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}
		
		if(User_ID > 0 )
		{
			BPList = getBPList(User_ID);
			
		}
		if(BPList.length > 0)
		{
			LeaveColRow = productRows.newRow();
			
			Label t=new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,1);
			
			t=new Label("Distributor Name ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			grpSelectProd1.setVisible(true);	
			grpSelectProd1.appendChild(EmpListPanel);
			EmpListPanel.setStyle("height:92%; width:88%; left:5%;  position:absolute; overflow:auto");
			EmpListPanel.appendChild(productLayout);
			confirmPanel.setStyle("height:20%;width:90%;position:absolute; left:0%; top:94%; overflow:auto");
			
			
			for(int i = 0;i< BPList.length;i++)
			{
				String BPname = BPList[i].getName();
				String C_BPartner_id = BPList[i].getID();
				
				if(BPname != "")
				{
					addDisplay(C_BPartner_id,BPname,"");  // "" added by Shusmita
				}
			}
		}
	}
	
	
	public void  addBPList1(int User_ID)
	{
		if(m_selectionList1.size() != 0)
		{
			m_selectionList1.clear();
		}
		
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}

		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}
		if(User_ID > 0 )
		{
			BPList = getBPList(User_ID);
		}

		LeaveColRow = productRows.newRow();
		
		Label t=new Label("Select");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Distributor Name ");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);		
		
		grpSelectProd1.setVisible(true);
		grpSelectProd1.appendChild(EmpListPanel);
		EmpListPanel.setStyle("height:92%; width:88%; left:5%;  position:absolute; overflow:auto");
		EmpListPanel.appendChild(productLayout);
		confirmPanel.setStyle("height:20%;width:90%;position:absolute; left:0%; top:88.5%; overflow:auto");
		
		
		for(int i = 0;i< BPList1.size();i++)
		{
			
			Vector productLine=(Vector)BPList1.get(i);
	
			String BPname =((String)productLine.get(0));
			String C_BPartner_id = (String)productLine.get(1);
			
			//System.out.println(BPname);
			if(BPname != "")
			{
				addDisplay1(C_BPartner_id,BPname);
			}
		}
	}

	
	private void displaypart()
	{
		String tooltiptext="Add The Business Partner .";
		addBtn.setTooltiptext(tooltiptext);
		addBtn.addEventListener(Events.ON_CLICK, this);
		addBtn.setStyle("height: 20px; width:100px; left:01px");
		addBtn.setImage(ThemeManager.getThemeResource("images/Detail16.png"));
		grpSelectProd2.setVisible(true);
		//addrmvpanel.appendChild(addBtn);
		grpSelectProd2.appendChild(addBtn);
		
		String tooltiptext1="Remove The Business Partner .";
		rmvBtn.setTooltiptext(tooltiptext1);
		rmvBtn.addEventListener(Events.ON_CLICK, this);
		rmvBtn.setStyle("height: 20px; width:100px; top:93.5%; left:01px");
		rmvBtn.setImage(ThemeManager.getThemeResource("images/Parent16.png"));
		grpSelectProd2.setVisible(true);
		//addrmvpanel.appendChild(addBtn);
		grpSelectProd2.appendChild(rmvBtn);
	
	}
	

	public void  addALLBPList(int User_ID,int bp_Group_ID)
	{
		
		if(saveList.size()!=0)
		{
			saveList.clear();
		}
		
		if(ALLBPList1.size()!=0)
		{
			ALLBPList1.clear();
		}
		
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}

		if(ALLEmpListPanel !=null)
		{
			ALLEmpListPanel.getChildren().clear();
		}

		if(ALLproductRow != null)
		{
			ALLproductRow.getChildren().clear();
		}
		
		if(ALLproductRows !=null)
		{
			ALLproductRows.getChildren().clear();
		}
		
		if(User_ID > 0 && bp_Group_ID > 0)
		{
			ALLBPList = getALLBPList(User_ID,bp_Group_ID);		
		}
		if(ALLBPList.length > 0)
		{
			LeaveColRow = ALLproductRows.newRow();
			
			Label t=new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,1);
			
			t=new Label("Distributor Name ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			t=new Label("ASO ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			grpSelectProd.setVisible(true);	
			grpSelectProd.appendChild(ALLEmpListPanel);
			ALLEmpListPanel.appendChild(ALLproductLayout);
			ALLEmpListPanel.setAlign("top:93.5%");
			ALLEmpListPanel.setStyle("height:89%;width:98%;left:0%;position:absolute;overflow:auto");
			
			for(int i = 0;i< ALLBPList.length;i++)
			{
				String BPname = ALLBPList[i].getName();
				String ASOname = null;
				StringTokenizer strt = new StringTokenizer(BPname, "%") ;
				
				if(BPname != "")
				{
					while(strt.hasMoreTokens())
					{
						BPname = strt.nextToken();
						try{
							ASOname = strt.nextToken();
						}
						catch(Exception e){
							ASOname = "";
						}
					}
				}
				
				String C_BPartner_id = ALLBPList[i].getID();
				
				if(BPname != "")
				{
					if(ASOname != "")
						ALLaddDisplay(C_BPartner_id,BPname,ASOname);
					else
						ALLaddDisplay(C_BPartner_id,BPname,"");
				}
			}
		}
	}
	
	
	
	public void  addALLBPList1(int User_ID)
	{
		
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}	
		
		if(ALLEmpListPanel !=null)
		{
			ALLEmpListPanel.getChildren().clear();
		}

		if(ALLproductRow != null)
		{
			ALLproductRow.getChildren().clear();
			
		}
		
		if(ALLproductRows !=null)
		{
			ALLproductRows.getChildren().clear();
		}
		
		
		if(User_ID > 0 )
		{
			ALLBPList = getALLBPList(User_ID,C_BP_Group_ID);
			
		}
		//if(ALLBPList1.size() > 0)
		//{
			LeaveColRow = ALLproductRows.newRow();
			
			Label t=new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,1);
			
			t=new Label("Distributor Name ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			t=new Label("ASO ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);

			grpSelectProd.setVisible(true);
			grpSelectProd.appendChild(ALLEmpListPanel);
			ALLEmpListPanel.appendChild(ALLproductLayout);
			ALLEmpListPanel.setAlign("top:93.5%");
			ALLEmpListPanel.setStyle("height:92%;width:98%;left:0%;position:absolute;overflow:auto");

			System.out.println("size2" +ALLBPList1.size());
			for(int i = 0;i< ALLBPList1.size();i++)
			{
				Vector productLine=(Vector)ALLBPList1.get(i);
				String BPname = (String) productLine.get(0);
				String ASOname = (String) productLine.get(1);
				String C_BPartner_id = (String) productLine.get(2);
				
				//System.out.println(BPname);
				if(BPname != "")
				{
					ALLaddDisplay1(C_BPartner_id,BPname,ASOname);
				}
			}
	}
	
	
	private void addDisplay(String C_BPartner_id,String name,String asoName)
	{

		productRow =productRows.newRow();
		Vector<Object> line = new Vector<Object>();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	

		m_selectionList1.add(cb);
		productRow.appendCellChild(cb,1);

		BPName = new Label(name);
		productRow.appendCellChild(BPName,1);
		line.add(name);

		line.add(C_BPartner_id);
		line.add(asoName);  //added by Shusmita

		BPList1.add(line);
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	

	}
	
	
	private void addDisplay1(String C_BPartner_id,String name)
	{
		productRow =productRows.newRow();
		Vector<Object> line = new Vector<Object>();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	

		m_selectionList1.add(cb);
		productRow.appendCellChild(cb,1);

		BPName = new Label(name);
		productRow.appendCellChild(BPName,2);
		line.add(name);

		line.add(C_BPartner_id);
		//BPList1.add(line);
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	
	}

	private void ALLaddDisplay(String C_BPartner_id,String name,String asname)
	{
		ALLproductRow =ALLproductRows.newRow();
		Vector<Object> line = new Vector<Object>();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	

		m_selectionList.add(cb);
		ALLproductRow.appendCellChild(cb,1);

		BPName = new Label(name);
		ALLproductRow.appendCellChild(BPName,2);
		line.add(name);

		ASName = new Label(asname);
		ALLproductRow.appendCellChild(ASName,2);
		line.add(asname);

		line.add(C_BPartner_id);
		ALLBPList1.add(line);
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	}
	
	private void ALLaddDisplay1(String C_BPartner_id,String name,String asname)
	{
		ALLproductRow =ALLproductRows.newRow();
		Vector<Object> line = new Vector<Object>();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		
		m_selectionList.add(cb);
		ALLproductRow.appendCellChild(cb,1);

		BPName = new Label(name);
		ALLproductRow.appendCellChild(BPName,2);
		line.add(name);

		ASName = new Label(asname);
		ALLproductRow.appendCellChild(ASName,3);
		line.add(asname);

		line.add(C_BPartner_id);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	

	}
	
	private KeyNamePair[] getBPList (int User_ID)
	{
		String sql = ""
				+" SELECT c_bpartner_id,value ||'-'||name as name "
				+" From C_BPartner"
				+" Where salesrep_id = " +User_ID
				+" and isactive = 'Y' " 
				+" order by value,name";
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getRegionAgentList ()
	{
		String sql = ""
				+" SELECT c_bp_group_id,name as name "
				+" From C_BP_Group"
				+" Where name like '%Agent' "
				+" and isactive = 'Y' " 
				+" order by value,name";
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
	}	
	
	private KeyNamePair[] getALLBPList (int User_ID,int bp_Group_ID)
	{
		String sql = ""
				+" select c_bpartner_id,name || '%' ||case when aso is not null then aso else '' end as name,cbg "
				+" from(SELECT c_bpartner_id,b.value ||'-'||b.name as name,"
				+" (select bp.name from ad_user as auser  "
				+" join hr_employee  as emp on (emp.c_bpartner_id = auser.c_bpartner_id)"
				+" left join c_bpartner as bp on (bp.c_bpartner_id = auser.c_bpartner_id)"
				+" where auser.ad_user_id = b.salesrep_id) as aso,"
				+" b.name as n1,b.value,case when cbg.name like '%Agent' then 1 else 2 end as cbg " 
				+" From C_BPartner as b  join c_bp_group as cbg on"
				+" (cbg.c_bp_group_id = b.c_bp_group_id)"
				+" Where (salesrep_id is null or salesrep_id !=  " +User_ID+" ) "
				+" and b.isactive = 'Y'  and "  
				+" ( cbg.C_BP_Group_ID="+bp_Group_ID+") order by b.value,b.salesrep_id"  //added Super shop by Shusmita on 03-11-2014
				+" )as t1 order by cbg,t1.value";
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
	}
		
	private KeyNamePair[] getAsm()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"select Distinct auser.ad_user_id,cbp.value ||'-'|| cbp.name as name,cbp.name "  //changed on 22-10-2014 by Shusmita to bring id with bpname
				+" from "
				+" ad_user as auser "
				+" join hr_employee  as emp on (emp.c_bpartner_id = auser.c_bpartner_id)"
				+" join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID)"
				+" join c_bpartner as cbp on (cbp.c_bpartner_id =auser.c_bpartner_id )"
				+" where dept.value='Sales' "  //added by Shusmita on 25-09-2014 to bring all Employee of Sales Dept
				+" and cbp.isactive = (case when (Select servicedate from HR_History hstry where HR_Employee_ID = emp.HR_Employee_ID and type='R' and hstry.status='RN' and emp.isactive !='Y') is null "
				+"	then 'Y' else (Select case when extract(year from hstry.servicedate) = extract(year from CURRENT_DATE ) then 'N' end "
				+"	from HR_History hstry where HR_Employee_ID = emp.HR_Employee_ID and type='R' and hstry.status='RN' and emp.isactive !='Y') end )"
				//+" and cbp.isactive='Y'"  //added by Shusmita on 10-11-2014
				+" and auser.ad_client_id = " +AD_Client_ID
				+" order by cbp.name" ;
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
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
	}	//	isSelected
	
	
	private void cmd_save() {
		X_C_BPartner BPartner = null;
		Boolean IsSave = false;
		Boolean IsSave1 = false;
		Boolean IsCommit = true;
		
		try
		{
			trx = Trx.get(Trx.createTrxName("ASOWiseBPAssign"), true);
			System.out.println("WASOWiseBPAssign.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
	      		int C_BPartner_ID = 0;
	      		String status = null;
	      		
	      		for(int j =0 ;j<saveList.size();j++)
				{
					Vector product=(Vector)saveList.get(j);
					
					String C_BP = (String) product.get(0);
					C_BPartner_ID = Integer.parseInt(C_BP);
					status = (String) product.get(1);
					if(status.equals("a"))
					{
						BPartner = new X_C_BPartner(Env.getCtx(),C_BPartner_ID,trx.getTrxName());
						BPartner.setSalesRep_ID(AD_User_ID); 
						IsSave = BPartner.save();
						if (IsSave == false)
	    				{
    						IsCommit=false;
	    				}
					}
					if(status.equals("r"))
					{
						BPartner = new X_C_BPartner(Env.getCtx(),C_BPartner_ID,trx.getTrxName());
						BPartner.setSalesRep_ID(0);
						IsSave = BPartner.save();
						if (IsSave == false)
	    				{
    						IsCommit=false;
	    				}						
					}
				}
			}
	      	
	      	if (IsCommit == true)
			{
				trx.commit();
				info = "Save Successfully";
				FDialog.error(m_WindowNo, form, "Message", info);
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			else
			{
				System.out.println(":========Transaction rollbacking start=============");
				trx.rollback();
			}
			
		}
		catch(Exception e)
		{
			System.out.println("Excep111" + e.getMessage());
			
		}
		finally
		{
			if(trx != null)
		     {
	        	trx.close();
	     		trx = null;
		     }			
		}
		
	}
	

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}

}