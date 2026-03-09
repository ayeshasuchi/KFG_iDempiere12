package org.sysnova.webui.editor;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;
import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAttribute;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MAttributeValue;
import org.compiere.model.MDocType;
import org.compiere.model.MLot;
import org.compiere.model.MLotCtl;
import org.compiere.model.MProduct;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MSerNoCtl;
import org.compiere.model.X_M_MovementLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.DisplayType;

import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;
import org.zkoss.zul.South;
import org.zkoss.zul.Menuitem;
import org.zkoss.zul.Menupopup;
import org.zkoss.zul.Radio;
import org.zkoss.zul.impl.InputElement;
import org.adempiere.webui.editor.WEditor;

public class WAddIssueProduct extends Window implements EventListener, ValueChangeListener 
{
	/**
	 *  Add IssueProduct Dialog
	 * @param M_Product_ID
	 * @param order_id
	 * @param Date
	 * @param value
	 * @param extraProductList
	 * @param WindowNo
	 * @param AD_Org_ID_h
	 * @param M_Locator_ID_h
	 * @param ad_warehouse_id_h
	 * @param day
	 * @param task (indicate which process-> data entry or approval)
	 * @param eGG_IssueData 
	 */
		/*public WAddStatistics (int M_AttributeSetInstance_ID, 
			int M_Product_ID, int C_BPartner_ID, 
			boolean productWindow, int AD_Column_ID, int WindowNo)*/
		
		public WAddIssueProduct (int M_Product_ID,int order_id, Timestamp Date,String value, ArrayList extraProductList,
				int WindowNo,int AD_Org_ID_h,int M_Locator_ID_h,int ad_warehouse_id_h, String day,String task,
				String flock, HashMap<Vector, ArrayList> EGG_IssueData, int production_id)//, HashMap<Integer, ArrayList> issueDataMap)
		{
			super ();
			
			MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
			this.setTitle("Issue Product for "+mproduct.getValue()+"_"+mproduct.getName());
			this.setAttribute("modal", Boolean.TRUE);
			this.setBorder("normal");		
			this.setWidth("250px");	
			this.setHeight("230px");
			this.setSizable(true);
			
			log.config("stats");
			m_WindowNo = SessionManager.getAppDesktop().registerWindow(this);
			m_M_Product_ID = M_Product_ID;
			m_orderId=order_id;
			m_productWindow = true;
			m_WindowNoParent = WindowNo;
			extraProductList_h=extraProductList;
			day_h=day;
			AD_Org_ID= AD_Org_ID_h;
			M_Locator_ID= M_Locator_ID_h;
			ad_warehouse_id= ad_warehouse_id_h;
			task_h=task;
			value_h=value;
			flock_h=flock;
			EGG_IssueData_h=EGG_IssueData;
			production_id_h=production_id;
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
		}	//	VAddIssueProduct

		private int	m_WindowNo;
		private int	m_orderId;
		private int m_M_Product_ID;
		private int production_id_h;
		private int	m_WindowNoParent;
		private String	day_h="";
		private String	flock_h="";		
		private int AD_Org_ID;
		private int M_Locator_ID;
		private int ad_warehouse_id;
		private ArrayList extraProductList_h=new ArrayList();
		private String task_h="";
		private int AD_Column_ID = 1402;       
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		WSearchEditor	productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		Listbox attributeField = new Listbox();
		Label avlqty =  new Label();
		Textbox issueqty =  new Textbox();	
		private int attribute_id=0;
		private ArrayList issueprodList= new ArrayList();/**	List of all extra issue products		*/
		private ArrayList avlqtyList= new ArrayList();/**	List of all MO products quantities		*/
		private ArrayList issueqtyList= new ArrayList();	/**	List of issue products quantities		*/
		private ArrayList AttributeList= new ArrayList();	/**	List of attribute 		*/
		private ArrayList AttributeValueList_h= new ArrayList();	/**	List of attribute value 		*/
		private ArrayList AttributeidList_h= new ArrayList();	/**	List of attribute id		*/
		private String  value_h="";
		private HashMap<Integer, ArrayList> issueDataMap_h=new HashMap<Integer, ArrayList>();
		private String AttributeValue ="";
		private Borderlayout mainLayout = new Borderlayout();
		private Panel centerPanel = new Panel();
		private Grid centerLayout = new Grid();
		private ConfirmPanel confirmPanel = new ConfirmPanel (true);
		private HashMap<Vector, ArrayList> EGG_IssueData_h =new HashMap<Vector, ArrayList>();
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
			
		Grid productLayout = new Grid();
		Rows productRows = centerLayout.newRows();	
		Row productRow=null;
		private String m_columnName = null;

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
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}	//	init

		/**
		 *	Dyanmic Init.
		 *  @return true if initialized
		 */
		private boolean initAttributes ()
		{			
			productRow=productRows.newRow();
			
			Label l= new Label("Issue Product:");
			l.setWidth("30px");
			productRow.appendChild(l);
							
			productSearch.addValueChangeListener(this);		
			productRow.appendChild(productSearch.getComponent());// issueProd

			productRow=productRows.newRow();
			
			Label a= new Label("Batch:");
			a.setWidth("30px");
			productRow.appendChild(a);
										
			KeyNamePair[] attributeKeyNamePair = getAttribute(0,0,0,0);
			attributeField.setRows(1);
			attributeField.setMold("select");
			
			for (int i = 0; i < attributeKeyNamePair.length; i++)
			{
				attributeField.appendItem(attributeKeyNamePair[i].getName(), attributeKeyNamePair[i]);
			}	
			attributeField.setWidth("100px");
			attributeField.setHeight("30px");
			productRow.appendChild(attributeField); //attributeField
			attributeField.setEnabled(false);
			attributeField.addEventListener(Events.ON_SELECT, this);
			
			productRow=productRows.newRow();
			
			Label av= new Label("AvailQty:");
			av.setWidth("30px");
			productRow.appendChild(av);
								
			avlqty.setWidth("60px");
			productRow.appendChild(avlqty); //avlqty
			avlqtyList.add(avlqty);
			
			productRow=productRows.newRow();
			
			Label qty= new Label("IssueQty:");
			qty.setWidth("30px");
			productRow.appendChild(qty);
								
			issueqty.setWidth("50px");
			productRow.appendChild(issueqty);
			issueqty.setEnabled(false);//issueqty
			issueqty.addEventListener(Events.ON_OK, this);
			issueqty.addEventListener(Events.ON_CHANGE, this);
			issueqtyList.add(issueqty);
			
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
		
		
		private BigDecimal getQuantity(int prod, int attribute_id , int aD_Org_ID, int m_Locator_ID)
		{
			BigDecimal quantity=Env.ZERO;
			
				String sql = " select coalesce(sum(coalesce( " 
							+" qtyonhand ,0)),0) AS avlQty "
							+" from M_StorageOnhand "
							+" where m_product_id = "+prod
							+" and m_locator_id = "+m_Locator_ID
							+" and ad_org_id =" +aD_Org_ID +"  "
							+" and qtyonhand>0  and"
							+" m_attributesetinstance_id="+attribute_id
							+" group by m_attributesetinstance_id ";					
			PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement (sql, null);
				ResultSet rs = pstmt.executeQuery ();
				if (rs.next ())
				{
					quantity = rs.getBigDecimal(1);
				}
				rs.close ();
				pstmt.close ();
				pstmt = null;
			}
			catch (Exception e)
			{
				System.out.println("sql Exception "+e.getMessage());
			}
			return quantity;
		}
		
		/**
		 * Find attribute instances
		 * @param m_product_id
		 * @param ad_org_id
		 * @param m_warehouse_id
		 * @param m_locator_id
		 * @return
		 */	
		private KeyNamePair[] getAttribute(int m_product_id, int ad_org_id, int m_warehouse_id, int m_locator_id) 
		{		
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			
			String sql = "select m.m_attributesetinstance_id, m.description "
					+" from m_attributesetinstance m "
					+ " join M_StorageOnhand s on (m.m_attributesetinstance_id = s.m_attributesetinstance_id) "
					+"  where s.m_product_id"
					+ "="+m_product_id
					+"  and s.m_locator_id="+m_locator_id
					+ " and s.ad_client_id="+AD_Client_ID
					+ " and s.ad_org_id="+ad_org_id+" and s.qtyonhand>0 order by s.qtyonhand desc";
								
			System.out.println("sql"+sql);
			boolean optional =true;
		        PreparedStatement pstmt = null;
		        ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		        if (optional)
		        {
		            list.add (new KeyNamePair(-1, ""));
		        }
		        try
		        {
		        	pstmt = DB.prepareStatement (sql, null);
					ResultSet rs = pstmt.executeQuery ();
		            while (rs.next())
		            {
		           	    list.add(new KeyNamePair(rs.getInt(1),rs.getString(2)));			    				            	
		            }
		        }
		        catch (Exception e)
		        {
		        	log.log(Level.SEVERE, sql.toString(), e);
		        }
		       
		        KeyNamePair[] retValue = new KeyNamePair[list.size()];
		        list.toArray(retValue);
		        return retValue;
		}
		

		public void onEvent(Event e) throws Exception 
		{			
			log.config(e.getName());
			Object source = e.getTarget();
			
			if (source == attributeField) 
			{
				ListItem listitemattribute = attributeField.getSelectedItem();
				KeyNamePair attributeKeyNamePair = (KeyNamePair)listitemattribute.getValue();
				Object attributeFieldvalue= attributeKeyNamePair.getName();
				AttributeValue= attributeFieldvalue.toString();
				attribute_id = Integer.valueOf(attributeKeyNamePair.getKey()).intValue();						
				String finished = productSearch.getValue()+"";
							
				BigDecimal issue_qnty = getQuantity(Integer.valueOf(finished),attribute_id,AD_Org_ID,M_Locator_ID );							
				//avlqty.setValue(issue_qnty+"");
				BigDecimal total=Env.ZERO;
				
				if(task_h.equals("Egg_entry") || task_h.equals("Egg_approval")){					
				}
				else
				{
					for (int j=0;j<extraProductList_h.size();j++)  // for same product replace the quantity to last 
					{										
			    		Vector productLine=(Vector)extraProductList_h.get(j);
						int xid = Integer.valueOf( productLine.get(1)+"").intValue();			
						String attribute =productLine.get(3)+"";
						BigDecimal qnty = (BigDecimal) productLine.get(2);
													
						Vector<Object> list1 = new Vector<Object>();						
						list1.add(xid); //issue
						list1.add(attribute); 
						
						Vector<Object> list2 = new Vector<Object>();
						list2.add(Integer.valueOf(finished)); //issue
						list2.add(AttributeValue);  
						
						if(list1.equals(list2)) //already exist
						{
							total=total.add(qnty);		//sum of  existing product qty																		
						}																														
					}
					issue_qnty=issue_qnty.subtract(total);					
				}
				avlqty.setValue(issue_qnty+"");							
											
				if (issue_qnty.compareTo(Env.ZERO)<1 || issue_qnty==null){
					issueqty.setEnabled(false);
				}
				else{
					issueqty.setEnabled(true);
				}											
			}						
			else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
			{								
				/*******************egg*************************/
				if(task_h.equals("Egg_entry"))
				{
					String issue = (productSearch.getValue()).toString(); //issueProduct
					if(issue==null || issue.isEmpty()){
						FDialog.error(m_WindowNo, this, "FillMandatory", "provide a product.");						
						return;
					}									
					BigDecimal issueAvailQty= new BigDecimal(avlqty.getValue());					
					BigDecimal issueQty= new BigDecimal(issueqty.getValue());
					
					if(issueQty.signum()==1)						
					{	
						if( issueQty.compareTo(issueAvailQty ) ==1  )
						{
							issueqty.setValue("");
							FDialog.error(m_WindowNo, this, "FillMandatory", "Input quantity should not greater than available quantity");
							return;
						}												
						int count=0,loc=0;
						BigDecimal  Samt=Env.ZERO;
						BigDecimal amt=Env.ZERO;
						
			    		Vector data=new Vector();
			    		data.add(m_M_Product_ID);
			    		data.add(flock_h);
			    		
			    		if(EGG_IssueData_h.containsKey(data))
			    		{		    			
			    			ArrayList extraProductList_h=(ArrayList) EGG_IssueData_h.get(data);
			    			
			    			for (int j=0;j<extraProductList_h.size();j++)  // for same product replace the quantity to last 
							{								
					    		Vector productLine=(Vector)extraProductList_h.get(j);
								int xid = Integer.valueOf( productLine.get(0)+"").intValue();			
								String attribute =productLine.get(2).toString();
								BigDecimal qnty = (BigDecimal) productLine.get(1);
								
								Vector<Object> line1 = new Vector<Object>();
								line1.add(xid);  //issue
								line1.add(attribute);  							
								System.out.println("for same : "+line1);
								
								Vector<Object> line2 = new Vector<Object>();
								line2.add(Integer.valueOf(issue));  //issue
								line2.add(AttributeValue); 
								System.out.println("for same : "+line2);
																							
								if(line1.equals(line2)) //already exist
								{
									amt=amt.add(qnty);																							
									count=1;
									loc=j;								
									Samt=qnty;								
								}																				
							}							
							if(count==1)
							{
								amt= (amt.subtract(Samt)).add(issueQty);
								System.out.println("for same : "+amt);
								
								if (amt.compareTo( new BigDecimal(avlqty.getValue())) == 1  )
								{
									FDialog.error(m_WindowNo, this, "Error", "Product already taken with corresponding quantity: "+amt.subtract(issueQty)+" from "+avlqty.getValue() );
									productSearch.setValue("");
									issueqty.setValue("");
									issueqty.setEnabled(false);
									avlqty.setValue("");
									attributeField.removeAllItems();
									attributeField.setEnabled(false);
									return;	
								}
								else
								{
									Vector<Object> line = new Vector<Object>();
									line.add(Integer.valueOf(issue));  //issue product
									line.add(issueQty);
									line.add(AttributeValue); 
									line.add(attribute_id);
									line.add(value_h);
									extraProductList_h.set(loc, line);	
									EGG_IssueData_h.put(data, extraProductList_h);
								}												
							}						
							else
							{
								amt =amt.add(issueQty);
								
								if (amt.compareTo( new BigDecimal(avlqty.getValue())) == 1  )
								{
									FDialog.error(m_WindowNo, this, "Error", "Product already taken with corresponding quantity: "+amt.subtract(issueQty)+" from "+avlqty.getValue() );
									productSearch.setValue("");
									issueqty.setValue("");
									issueqty.setEnabled(false);
									avlqty.setValue("");
									attributeField.removeAllItems();
									attributeField.setEnabled(false);
									return;	
								}								
								Vector<Object> line = new Vector<Object>();
								line.add(Integer.valueOf(issue));  //issue product
								line.add(issueQty);
								line.add(AttributeValue); 
								line.add(attribute_id);
								line.add(value_h);
								extraProductList_h.add(line);	
								EGG_IssueData_h.put(data, extraProductList_h);
							}			    						    			
			    		}
			    		else
			    		{
			    			ArrayList extraProductList_h=new ArrayList();
			    			Vector<Object> line = new Vector<Object>();
							line.add(Integer.valueOf(issue));  //issue product
							line.add(issueQty);
							line.add(AttributeValue); 
							line.add(attribute_id);
							line.add(value_h);
							extraProductList_h.add(line);
							EGG_IssueData_h.put(data, extraProductList_h);
			    		}											
					}								
					dispose();		
				}
				else if(task_h.equals("Egg_approval") )
				{
					String issue = (productSearch.getValue()).toString(); //issueProduct
					if(issue==null || issue.isEmpty())
					{
						FDialog.error(m_WindowNo, this, "FillMandatory", "provide a product.");						
						return;
					}									
					BigDecimal issueAvailQty= new BigDecimal(avlqty.getValue());					
					BigDecimal issueQty= new BigDecimal(issueqty.getValue());
					
					if(issueQty.signum()==1)						
					{	
						if( issueQty.compareTo(issueAvailQty ) ==1  )
						{
							issueqty.setValue("");
							FDialog.error(m_WindowNo, this, "FillMandatory", "Input quantity should not greater than available quantity");
							return;
						}												
						int count=0,loc=0;
						BigDecimal  Samt=Env.ZERO;
						BigDecimal amt=Env.ZERO;
						
			    		Vector data=new Vector();
			    		data.add(m_M_Product_ID);
			    		data.add(flock_h);
			    		
			    		if(EGG_IssueData_h.containsKey(data))
			    		{		    			
			    			ArrayList extraProductList_h=(ArrayList) EGG_IssueData_h.get(data);
			    			
			    			for (int j=0;j<extraProductList_h.size();j++)  // for same product replace the quantity to last 
							{								
					    		Vector productLine=(Vector)extraProductList_h.get(j);
								int xid = Integer.valueOf( productLine.get(0)+"").intValue();			
								String attribute =productLine.get(2).toString();
								BigDecimal qnty = (BigDecimal) productLine.get(1);
								
								Vector<Object> line1 = new Vector<Object>();
								line1.add(xid);  //issue
								line1.add(attribute);  							
								System.out.println("for same : "+line1);
								
								Vector<Object> line2 = new Vector<Object>();
								line2.add(Integer.valueOf(issue));  //issue
								line2.add(AttributeValue); 
								System.out.println("for same : "+line2);
																							
								if(line1.equals(line2)) //already exist
								{
									amt=amt.add(qnty);																							
									count=1;
									loc=j;								
									Samt=qnty;								
								}																				
							}							
							if(count==1)
							{
								amt= (amt.subtract(Samt)).add(issueQty);
								System.out.println("for same : "+amt);
								
								if (amt.compareTo( new BigDecimal(avlqty.getValue())) == 1  )
								{
									FDialog.error(m_WindowNo, this, "Error", "Product already taken with corresponding quantity: "+amt.subtract(issueQty)+" from "+avlqty.getValue() );
									productSearch.setValue("");
									issueqty.setValue("");
									issueqty.setEnabled(false);
									avlqty.setValue("");
									attributeField.removeAllItems();
									attributeField.setEnabled(false);
									return;	
								}
								else
								{
									Vector<Object> line = new Vector<Object>();
									line.add(Integer.valueOf(issue));  //issue product
									line.add(issueQty);
									line.add(AttributeValue); 
									line.add(attribute_id);
									line.add(value_h);
									extraProductList_h.set(loc, line);	
									EGG_IssueData_h.put(data, extraProductList_h);
								}												
							}						
							else
							{
								amt =amt.add(issueQty);
								
								if (amt.compareTo( new BigDecimal(avlqty.getValue())) == 1  )
								{
									FDialog.error(m_WindowNo, this, "Error", "Product already taken with corresponding quantity: "+amt.subtract(issueQty)+" from "+avlqty.getValue() );
									productSearch.setValue("");
									issueqty.setValue("");
									issueqty.setEnabled(false);
									avlqty.setValue("");
									attributeField.removeAllItems();
									attributeField.setEnabled(false);
									return;	
								}								
								Vector<Object> line = new Vector<Object>();
								line.add(Integer.valueOf(issue));  //issue product
								line.add(issueQty);
								line.add(AttributeValue); 
								line.add(attribute_id);
								line.add(value_h);
								extraProductList_h.add(line);	
								EGG_IssueData_h.put(data, extraProductList_h);
							}			    						    			
			    		}
			    		else
			    		{
			    			ArrayList extraProductList_h=new ArrayList();
			    			Vector<Object> line = new Vector<Object>();
							line.add(Integer.valueOf(issue));  //issue product
							line.add(issueQty);
							line.add(AttributeValue); 
							line.add(attribute_id);
							line.add(value_h);
							extraProductList_h.add(line);
							EGG_IssueData_h.put(data, extraProductList_h);
			    		}											
					}								
					dispose();	
				}
				else if(task_h.equals("approval")) ////for data approval form
				{
					String Mprod = productSearch.getValue()+""; //issueProduct					
																		
					if(Mprod==null)
					{
						FDialog.error(m_WindowNo, this, "FillMandatory,provide a product.");
						return;
					}					
					BigDecimal issueAvailQty= new BigDecimal(avlqty.getValue());					
					BigDecimal issueQty= new BigDecimal(issueqty.getValue());
				
					if(issueQty.signum()==1)
					{
						if(  issueQty.compareTo(issueAvailQty)  ==1  )
						{
							issueqty.setValue("");
							FDialog.error(m_WindowNo, this, "Input quantity should not greater than available quantity");
							return;
						}						
						
						int count=0,loc=0;
						BigDecimal  Samt=Env.ZERO;
						BigDecimal amt=Env.ZERO;
						
						for (int j=0;j<extraProductList_h.size();j++)  // for same product replace the quantity to last 
						{	
							
				    		Vector productLine=(Vector)extraProductList_h.get(j);
				    		int MOprod = Integer.valueOf( productLine.get(0)+"").intValue(); //header
							int xid = Integer.valueOf( productLine.get(1)+"").intValue();			
							String attribute =productLine.get(3)+"";
							BigDecimal qnty = (BigDecimal) productLine.get(2);
							BigDecimal Day1 = new BigDecimal(productLine.get(5)+"");
							int production_id = Integer.valueOf( productLine.get(8)+"").intValue();
							
							Vector<Object> line1 = new Vector<Object>();
							line1.add(MOprod);//header
							line1.add(xid);  //issue 																											
							line1.add(attribute); 
							line1.add(Day1.toString());//day								
							System.out.println("for same : "+line1);
							
							Vector<Object> line2 = new Vector<Object>();
							line2.add(m_M_Product_ID);//header
							line2.add(Integer.valueOf(Mprod));  //issue
							line2.add(AttributeValue); 
							line2.add(day_h.toString());//day							
							System.out.println("for same : "+line2);
														
							Vector<Object> list1 = new Vector<Object>();						
							list1.add(xid); //issue
							list1.add(attribute); 
							
							Vector<Object> list2 = new Vector<Object>();
							list2.add(Integer.valueOf(Mprod)); //issue
							list2.add(AttributeValue);  
							
							if(list1.equals(list2)) //already exist
							{
								amt=amt.add(qnty);		//sum of  existing product qty																		
							}
							
							if(line1.equals(line2))// && Samt==0) //&& (amt.compareTo( new BigDecimal(avlqty.getValue())) <1 )  )
							{
								count=1;
								loc=j;								
								Samt=qnty;
							}																				
						}
						
						if(count==1)
						{
							amt= (amt.subtract(Samt)).add(issueQty);
							System.out.println("for same : "+amt);
							
							if (amt.compareTo( new BigDecimal(avlqty.getValue())) == 1  )
							{
								FDialog.error(m_WindowNo, this, "Error", "Product already taken with corresponding quantity: "+amt.subtract(issueQty)+" from "+avlqty.getValue() );
								productSearch.setValue("");
								issueqty.setValue("");
								issueqty.setEnabled(false);
								avlqty.setValue("");
								attributeField.removeAllItems();
								attributeField.setEnabled(false);
								return;
	
							}
							else
							{
								Vector<Object> line = new Vector<Object>();
								line.add(m_M_Product_ID); //finished_product
								line.add(Integer.valueOf(Mprod));  //issue product
								line.add(issueQty);
								line.add(AttributeValue); 
								line.add(attribute_id);
								line.add(day_h.toString());
								line.add(m_orderId);
								line.add(value_h);
								line.add(production_id_h);
								line.add(flock_h);
								extraProductList_h.set(loc, line);	//replace qty of existing
							}																					
						}
						
						else
						{
							amt =amt.add(issueQty);
							
							if (amt.compareTo( new BigDecimal(avlqty.getValue())) == 1  )
							{
								FDialog.error(m_WindowNo, this, "Error", "Product already taken with corresponding quantity: "+amt.subtract(issueQty)+" from "+avlqty.getValue() );
								productSearch.setValue("");
								issueqty.setValue("");
								issueqty.setEnabled(false);
								avlqty.setValue("");
								attributeField.removeAllItems();
								attributeField.setEnabled(false);
								return;	
							}
							
							Vector<Object> line = new Vector<Object>();
							line.add(m_M_Product_ID); //finished product
							line.add(Integer.valueOf(Mprod));  //issue product
							line.add(issueQty);
							line.add(AttributeValue); 
							line.add(attribute_id);
							line.add(day_h.toString());
							line.add(m_orderId);
							line.add(value_h);
							line.add(production_id_h);
							line.add(flock_h);
							extraProductList_h.add(line);								
						}									
					}
				
					dispose();		
				}
				else /********* for data entry form ********************/
				{
					String issue = (productSearch.getValue()).toString(); //issueProduct
					if(issue==null || issue.isEmpty())
					{
						FDialog.error(m_WindowNo, this, "FillMandatory", "provide a product.");
						
						return;
					}
										
					BigDecimal issueAvailQty= new BigDecimal(avlqty.getValue());					
					BigDecimal issueQty= new BigDecimal(issueqty.getValue());
					
					if(issueQty.signum()==1)						
					{	
						if( issueQty.compareTo(issueAvailQty ) ==1  )
						{
							issueqty.setValue("");
							FDialog.error(m_WindowNo, this, "FillMandatory", "Input quantity should not greater than available quantity");
							return;
						}						
						
						int count=0,loc=0;
						BigDecimal  Samt=Env.ZERO;
						BigDecimal amt=Env.ZERO;
						
						for (int j=0;j<extraProductList_h.size();j++)  // for same product replace the quantity to last 
						{	
							
				    		Vector productLine=(Vector)extraProductList_h.get(j);
				    		int MOprod = Integer.valueOf( productLine.get(0)+"").intValue(); //header
							int xid = Integer.valueOf( productLine.get(1)+"").intValue();			
							String attribute =productLine.get(3).toString();
							BigDecimal qnty = (BigDecimal) productLine.get(2);
							
							Vector<Object> line1 = new Vector<Object>();
							line1.add(MOprod);//header
							line1.add(xid);  //issue
							line1.add(attribute);  							
							System.out.println("for same : "+line1);
							
							Vector<Object> line2 = new Vector<Object>();
							line2.add(m_M_Product_ID);//header
							line2.add(Integer.valueOf(issue));  //issue
							line2.add(AttributeValue); 
							System.out.println("for same : "+line2);
														
							Vector<Object> list1 = new Vector<Object>();						
							list1.add(xid); //issue
							list1.add(attribute); 
							
							Vector<Object> list2 = new Vector<Object>();
							list2.add(Integer.valueOf(issue)); //issue
							list2.add(AttributeValue);  
							
							if(list1.equals(list2)) //already exist
							{
								amt=amt.add(qnty);																							
							}
																																		
							if(line1.equals(line2))// && Samt==0) //&& (amt.compareTo( new BigDecimal(avlqty.getValue())) <1 )  )
							{
								count=1;
								loc=j;								
								Samt=qnty;								
							}																				
						}
						
						if(count==1)
						{
							amt= (amt.subtract(Samt)).add(issueQty);
							System.out.println("for same : "+amt);
							
							if (amt.compareTo( new BigDecimal(avlqty.getValue())) == 1  )
							{
								FDialog.error(m_WindowNo, this, "Error", "Product already taken with corresponding quantity: "+amt.subtract(issueQty)+" from "+avlqty.getValue() );
								productSearch.setValue("");
								issueqty.setValue("");
								issueqty.setEnabled(false);
								avlqty.setValue("");
								attributeField.removeAllItems();
								attributeField.setEnabled(false);
								return;	
							}
							else
							{
								Vector<Object> line = new Vector<Object>();
								line.add(m_M_Product_ID); //finished product
								line.add(Integer.valueOf(issue));  //issue product
								line.add(issueQty);
								line.add(AttributeValue); 
								line.add(attribute_id);
								line.add(m_orderId);
								line.add(value_h);
								line.add(flock_h);
								extraProductList_h.set(loc, line);	
							}												
						}						
						else
						{
							amt =amt.add(issueQty);
							
							if (amt.compareTo( new BigDecimal(avlqty.getValue())) == 1  )
							{
								FDialog.error(m_WindowNo, this, "Error", "Product already taken with corresponding quantity: "+amt.subtract(issueQty)+" from "+avlqty.getValue() );
								productSearch.setValue("");
								issueqty.setValue("");
								issueqty.setEnabled(false);
								avlqty.setValue("");
								attributeField.removeAllItems();
								attributeField.setEnabled(false);
								return;	
							}
							
							Vector<Object> line = new Vector<Object>();
							line.add(m_M_Product_ID); //finished product
							line.add(Integer.valueOf(issue));  //issue product
							line.add(issueQty);
							line.add(AttributeValue); 
							line.add(attribute_id);
							line.add(m_orderId);
							line.add(value_h);
							line.add(flock_h);
							extraProductList_h.add(line);								
						}					
					}								
					dispose();						
				 }
			}			
			else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
			{
				dispose();
			}		
		}	//	actionPerformed
		
		/**		find available Quantity
		 * 
		 * @param xid issue product
		 * @param attr m_attributesetinstance
		 * @param AD_Org_ID
		 * @param M_Locator_ID
		 * @param ad_warehouse_id
		 * @return
		 */
		private BigDecimal checkqnty(int xid, int attr, int  AD_Org_ID, int M_Locator_ID , int ad_warehouse_id) {
			
			BigDecimal qnty=Env.ZERO;
			
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sqlExt1="";
			ArrayList data=new ArrayList();
			data.clear();
			sql = new StringBuffer("");			
			int cnt=0;
						
			sql.append(" select sum(coalesce("
					+ " qtyonhand ,0)) AS avlQty "
					+ " from M_StorageOnhand "
					+ " where m_product_id = "+xid
					+" and m_locator_id = "+M_Locator_ID
					+ " and ad_org_id = " +AD_Org_ID 
					+" and m_attributesetinstance_id= "+attr);
			
			System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
			Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{					
					qnty= rs.getBigDecimal(1);				      
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
			
			if(qnty==null)
			{
				return Env.ZERO;	
			}
			return qnty;				
		}

		/**
		 * 	Value Changed
		 *	@return true if changed
		 */
		public boolean isChanged()
		{
			return m_changed;
		}	//	isChanged

		@Override
		public void valueChange(ValueChangeEvent e) 
		{
			String name = e.getPropertyName();
			Object value = e.getNewValue();  
			Object Source=  e.getSource();
			
			if (name.equals("M_Product_ID"))
			{				
				if(Source==productSearch)
				{
					productSearch.setValue(value);
					String productinfo=productSearch.getValue()+"";
					attributeField.removeAllItems();
					KeyNamePair[] attributeKeyNamePair = getAttribute(Integer.valueOf(productinfo),AD_Org_ID,ad_warehouse_id,M_Locator_ID);
												
					if (attributeKeyNamePair.length>1)
					{						
						attributeField.setEnabled(true);
						attributeField.setRows(1);
						attributeField.setMold("select");
							
						for (int j = 0; j < attributeKeyNamePair.length; j++)
						{
							attributeField.appendItem(attributeKeyNamePair[j].getName(), attributeKeyNamePair[j]);
						}
						return;
					}
					else						
					{
						attributeField.setEnabled(false);							
						BigDecimal qnty=checkqnty(Integer.valueOf(productinfo),0,AD_Org_ID,M_Locator_ID,ad_warehouse_id);
						
						if(qnty.compareTo(Env.ZERO)==1)
						{
							avlqty.setValue(qnty.toString());
							issueqty.setEnabled(true);
							return;
						}
						else
						{							
							issueqty.setEnabled(false); 
							value="";
							productSearch.setValue("");
							FDialog.error(m_WindowNo,  "Error", "Product not exist/ Quantity is not avaialble");
							return;
						}						
					}									
				  }							
				}				
			}
	
	} //	WAddIssueProduct