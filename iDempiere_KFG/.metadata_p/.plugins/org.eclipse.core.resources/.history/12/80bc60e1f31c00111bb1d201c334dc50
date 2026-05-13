package org.sysnova.webui.editor;


import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Borderlayout;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.session.SessionManager;

import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Center;
import org.zkoss.zul.Menuitem;
import org.zkoss.zul.Menupopup;
import org.zkoss.zul.Radio;
import org.zkoss.zul.impl.InputElement;

	
public class WAddStatisticsEggProduction extends Window implements EventListener
{
	/**
	 * Add Statistics Dialog
	 * @param M_Product_ID
	 * @param Date
	 * @param statList
	 * @param WindowNo
	 * @param order_id
	 * @param task 
	 * @param EGG_statList 
	 * @param cb 
	 */
		/*public WAddStatistics (int M_AttributeSetInstance_ID, 
			int M_Product_ID, int C_BPartner_ID, 
			boolean productWindow, int AD_Column_ID, int WindowNo)*/
		
		public WAddStatisticsEggProduction (int WindowNo, String Key , Vector lmap)
		{
			super ();
			this.setTitle("Add Statics");
			this.setAttribute("modal", Boolean.TRUE);
			this.setBorder("normal");
			this.setWidth("350px");
			this.setHeight("350px");
			this.setSizable(true);			
			log.config("stats");
			
			m_WindowNo = WindowNo;
			
			
			m_Key=Key;
			Info=lmap;
			
			try
			{
				init();
			}
			catch(Exception ex)
			{
				log.log(Level.SEVERE, "VPAttributeDialog" + ex);
			}
			//	Dynamic Init
			if (!initAttributes())
			{
				dispose();
				return;
			}
			AEnv.showCenterScreen(this);
		}	//	VAddStatistics
	
		String m_Key="";
		Vector Info= new Vector();
		
		
		
		private int						m_WindowNo;
		private int 					m_M_Product_ID;
		private int 					m_order_id;
		private int						m_WindowNoParent;
		/**	Enter Product Attributes		*/
		private boolean					m_productWindow = false;
		/**	Change							*/
		private boolean					m_changed = false;		
		private CLogger					log = CLogger.getCLogger(getClass());
		/** Row Counter					*/
		private int						m_row = 0;
		/** List of Editors				*/
		private ArrayList<HtmlBasedComponent>		m_editors = new ArrayList<HtmlBasedComponent>();
		/** Length of Instance value (40)	*/
		private static final int		INSTANCE_VALUE_LENGTH = 40;
		
		private HashMap<Checkbox, Vector> stattisticList=new HashMap<Checkbox,Vector>();	
		private HashMap<Vector,Vector> EGG_statList_h=new HashMap<Vector,Vector>();	
		private ArrayList  lighthrsList= new ArrayList();	/**	List of all light hours	*/
		private ArrayList WtrCnsmpList= new ArrayList();/**	List of all water consumption		*/
		private ArrayList  MaxTmpList= new ArrayList();/**	List of all Max temp.		*/
		private ArrayList MinTmpList= new ArrayList();/**	List of all Min Temp		*/
		private ArrayList  BdyWghtList= new ArrayList();/**	List of all Body Weight		*/
		private ArrayList  UniformityList= new ArrayList();/**	List of all Uniformity		*/
		private ArrayList issueprodList= new ArrayList();/**	List of all extra issue products		*/
		private ArrayList avlqtyList= new ArrayList();/**	List of all MO products quantities		*/
		private ArrayList issueqtyList= new ArrayList();	/**	List of issue products quantities		*/				
		private ArrayList mortalityList = new ArrayList();	/**	List of all quantities		*/		
		private ArrayList  eggWghtList= new ArrayList();/**	List of all Uniformity		*/
		//
		private Borderlayout mainLayout = new Borderlayout();
		private Panel centerPanel = new Panel();
		private Grid centerLayout = new Grid();
		private ConfirmPanel confirmPanel = new ConfirmPanel (true);
		Grid productLayout = new Grid();
		Rows productRows = centerLayout.newRows();	
		Row productRow=null;
		private String m_columnName = null;
		Checkbox cb_h= new Checkbox();
		private String task_egg = "";
		private String flock_h = "";

		/**
		 *	Layout
		 * 	@throws Exception
		 */
		private void init () throws Exception
		{
			mainLayout.setParent(this);
			mainLayout.setWidth("100%");
			
			Center center = new Center();
			center.setParent(mainLayout);
			center.setFlex(true);
			center.appendChild(centerPanel);
			
			centerPanel.appendChild(centerLayout);
			centerPanel.appendChild(productLayout);
			centerPanel.appendChild(confirmPanel);			
			centerLayout.setOddRowSclass("even");
			//
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}	//	init

		/**
		 *	Dyanmic Init.
		 *  @return true if initialized
		 */
		private boolean initAttributes ()
		{			
			//Vector Info= (Vector) stattisticList.get(cb_h);				
			String lght= Info.get(0)+"";
			String wtr= Info.get(1)+"";
			String max= Info.get(2)+"";
			String min= Info.get(3)+"";
			String bdy= Info.get(4)+"";
			String uni= Info.get(5)+"";
			String egg= Info.get(6)+"";

			productRow=productRows.newRow();
			Label l= new Label("Light Hours:");
			l.setWidth("30px");
			productRow.appendChild(l);
			
			Textbox lighthrs =  new Textbox();
			lighthrs.setWidth("80px");
			lighthrs.setValue(lght);
			productRow.appendChild(lighthrs);
			lighthrs.setEnabled(true);
			lighthrsList.add(lighthrs);		
			
			productRow=productRows.newRow();
			Label w= new Label("Water Consumption:");
			w.setWidth("30px");
			productRow.appendChild(w);
					
			Textbox WtrCnsmp =  new Textbox();
			WtrCnsmp.setWidth("80px");
			WtrCnsmp.setValue(wtr);
			productRow.appendChild(WtrCnsmp); //WtrCnsmp
			WtrCnsmp.setEnabled(true);
			WtrCnsmpList.add(WtrCnsmp);
			
			productRow=productRows.newRow();
			Label mx= new Label("Maximum Temperature:");
			mx.setWidth("30px");
			productRow.appendChild(mx);
					
			Textbox MaxTmp =  new Textbox();
			MaxTmp.setWidth("80px");
			MaxTmp.setValue(max);
			productRow.appendChild(MaxTmp); //MaxTmp
			MaxTmp.setEnabled(true);
			MaxTmpList.add(MaxTmp);
			
			productRow=productRows.newRow();
			Label mn= new Label("Minimum Temperature:");
			mn.setWidth("30px");
			productRow.appendChild(mn);
						
			Textbox MinTmp =  new Textbox();
			MinTmp.setWidth("80px");
			MinTmp.setValue(min);
			productRow.appendChild(MinTmp); //MinTmp
			MinTmp.setEnabled(true);
			MinTmpList.add(MinTmp);
			
			productRow=productRows.newRow();
			Label bd= new Label("Body Weight (KG):");
			bd.setWidth("30px");
			productRow.appendChild(bd);
							
			Textbox BdyWght =  new Textbox();
			BdyWght.setWidth("80px");
			BdyWght.setValue(bdy);
			productRow.appendChild(BdyWght); //BdyWght
			BdyWght.setEnabled(true);
			BdyWghtList.add(BdyWght);
							
			productRow=productRows.newRow();
			Label u= new Label("Uniformity%:");
			u.setWidth("30px");
			productRow.appendChild(u);
			
			Textbox Uniformity =  new Textbox();
			Uniformity.setWidth("80px");
			Uniformity.setValue(uni);
			productRow.appendChild(Uniformity); //Uniformity
			Uniformity.setEnabled(true);
			UniformityList.add(Uniformity);
			
			productRow=productRows.newRow();
			Label u1= new Label("Egg Weight (Avg):");
			u1.setWidth("30px");
			productRow.appendChild(u1);
			
			Textbox Egg_Weight =  new Textbox();
			Egg_Weight.setWidth("80px");
			Egg_Weight.setValue(egg);
			productRow.appendChild(Egg_Weight); //Uniformity
			Egg_Weight.setEnabled(true);
			eggWghtList.add(Egg_Weight);
			
			
			return true;
		}	//	initAttribute	
		/**
		 *	dispose
		 */
		public void dispose()
		{
			Env.clearWinContext(m_WindowNo);			
			this.detach();
		}	//	dispose

		public void onEvent(Event e) throws Exception 
		{			
			log.config(e.getName());
			Object source = e.getTarget();
			
			if (confirmPanel.getButton("Ok").equals(e.getTarget()))
			{
				
				
				
				Textbox l =   (Textbox) lighthrsList.get(0);	
				Textbox w=	 (Textbox) WtrCnsmpList.get(0) ;
				Textbox mx=	  (Textbox) MaxTmpList.get(0) ;
				Textbox mn=	 (Textbox) MinTmpList.get(0) ;
				Textbox bd=  (Textbox) BdyWghtList.get(0) ;
				Textbox u=	 (Textbox)  UniformityList.get(0) ;
				Textbox egg=	 (Textbox)  eggWghtList.get(0) ;
				
				
				Vector <Object>line = new Vector<Object>();
				line.add(l.getValue());
				line.add(w.getValue());
				line.add(mx.getValue());
				line.add(mn.getValue());
				line.add(bd.getValue());
				line.add(u.getValue());
				line.add(egg.getValue());
				
				
				Info= line;
				
								
				dispose();											
			}
			else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
			{
				dispose();
			}			
		}	//	actionPerformed
		
		/**
		 * 	Value Changed
		 *	@return true if changed
		 */
		public boolean isChanged()
		{
			return m_changed;
		}	//	isChanged
		
		public Vector getList(){
			return Info; //lineMap;
		}
		
		

	} //WAddStatistics
