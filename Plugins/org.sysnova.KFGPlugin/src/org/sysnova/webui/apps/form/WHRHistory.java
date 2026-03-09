package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;
import org.eevolution.process.HRHistoryProcessing1;
import org.sysnova.webui.factory.HRHistory;
import org.adempiere.exceptions.AdempiereException;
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
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.eevolution.model.MHRAttendance;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_HR_History;
import org.eevolution.model.X_HR_Leave;

import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;


public class WHRHistory extends HRHistory implements IFormController, EventListener<Event> , ValueChangeListener 
{	//Trx trx = null;
	
	private String			m_trxName = null;
	Trx trx = null;
	String trxName1=Trx.createTrxName("Leave");
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}


	private static CLogger log = CLogger.getCLogger(WHRHistory.class);
	private Label orgLabel = new Label();
	private Label EmpLabel = new Label();
	private Label LeaveLabel = new Label();
	
	
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	private WDateEditor dateField = new WDateEditor();
	private WDateEditor dateField1 = new WDateEditor();

	
	private WEditor orgField;
	private WEditor ClientField;
	private Listbox EmpField = new Listbox();
	private Listbox LeaveField = new Listbox();
	private WSearchEditor bpartnerSearch = null;
	
	
	Row productColRow=null;
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	
	private int AD_Org_ID=0;
	private int AD_Client_ID = 0;
	private int HR_Employee_ID = 0;
	Panel EmpListPanel = new Panel();
	
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList deleteList = new ArrayList();
	//private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpLeavePanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Rows rows = null;
	Row row1 = null;
	Caption title1 = new Caption("Leave Information");
	
	KeyNamePair[] EmpList ;
	ArrayList LeaveList = new ArrayList();
	ArrayList saveLeaveList = new ArrayList();
	Label Leave1;
	String value = null;
	
	
	Row LeaveColRow=null;
	Row LeaveRow=null;
	//private WDateEditor dateField = new WDateEditor();
	WNumberEditor number = new WNumberEditor();
	
	ArrayList enddateList=new ArrayList();
	ArrayList enddateList1=new ArrayList();
	private Textbox desig; 
	private Textbox dept;
	private Textbox org;
	private Textbox ID;
	private Textbox remarks;
	
	
	private Label desigLabel = new Label();
	private Label deptLabel = new Label();
	private Label DOJLabel = new Label();
	private Label IDLabel = new Label();
	private Label EditLabel = new Label();
	private Label ldateLabel = new Label();
	WDateEditor DOJ = new WDateEditor();
	Timestamp DateOfJ = null;
	BigDecimal pleave = Env.ZERO;
	Boolean isprobation = false;
	Boolean isearned = false;
	boolean isCommit=true;
	Checkbox cb;
	Checkbox deletecb;
	WDateEditor leavedate = new WDateEditor("leavedate", false, false, true, "Leave Date");
	int getHistory_id = 0;
	Boolean editleave = false;
	
	
	Timestamp eservice_date = null;
	Timestamp eend_date = null;
	BigDecimal leave_taken = Env.ZERO;
	int HR_Attribute_ID = 0;
	BigDecimal dleave = Env.ZERO;
	
	
	
	
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if(source == EmpField )
		{
			ListItem listemp = EmpField.getSelectedItem();
			Object EmpFieldvalue =null;
			KeyNamePair productCategoryFieldKeyNamePair = null;
		
			if (listemp != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listemp.getValue();
				EmpFieldvalue= productCategoryFieldKeyNamePair.getKey();
				HR_Employee_ID=Integer.valueOf( EmpFieldvalue+"").intValue();
				if (HR_Employee_ID > 0)
				{
					addLeaveList(HR_Employee_ID);
				}
			}
		}
		else if(source == number)
		{
			System.out.println(number.getValue());
			
			cmd_selection(source);
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
	
			//isCheck();
			cmd_save();	
			//sessionClose();						
			
			
		}
		else if (source instanceof Checkbox )
		{
			cmd_selection (source);
			//	need to de-select the others in group	
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	

	}
	
	

	Boolean leaveDelete = true;
	int delid=0;

	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub
		Boolean isdelete = false;
		delid=0;
		if(source == cb)
		{
			boolean selected1 = isSelectionSelected(source);
			System.out.println("cb");
			if(selected1== true)
			{
				editleave = true;
				leavedate.setReadWrite(true);
				for(int i = 0;i<saveLeaveList.size();i++)
				{
					Vector productLine=(Vector)saveLeaveList.get(i);
					((WDateEditor)productLine.get(1)).setReadWrite(false);
					((WNumberEditor)productLine.get(2)).setReadWrite(false);
					//((WDateEditor)productLine.get(3)).setReadWrite(false);
					((Textbox) productLine.get(4)).setReadonly(true);
					((Checkbox)m_selectionList.get(i)).setVisible(false);
					
					
					((WDateEditor)productLine.get(1)).setValue(null);
					((WNumberEditor)productLine.get(2)).setValue(null);
					((WDateEditor)productLine.get(3)).setValue(null);
					((Textbox) productLine.get(4)).setValue(null);
					((Checkbox)m_selectionList.get(i)).setSelected(false);
					
				}
				return;
			}
			if(selected1== false)
			{
				editleave = false;
				
				leavedate.setReadWrite(false);
				leavedate.setValue(null);
				for(int i = 0;i<saveLeaveList.size();i++)
				{
					Vector productLine=(Vector)saveLeaveList.get(i);
					
					
					((WDateEditor)productLine.get(1)).setReadWrite(true);
					((WNumberEditor)productLine.get(2)).setReadWrite(true);
					//((WDateEditor)productLine.get(3)).setReadWrite(true);
					((Textbox) productLine.get(4)).setReadonly(false);
					((Checkbox)m_selectionList.get(i)).setVisible(true);
					((Checkbox)deleteList.get(i)).setVisible(false);
					
					
					((WDateEditor)productLine.get(1)).setValue(null);
					((WNumberEditor)productLine.get(2)).setValue(null);
					((WDateEditor)productLine.get(3)).setValue(null);
					((Textbox) productLine.get(4)).setValue(null);
					((Checkbox)m_selectionList.get(i)).setSelected(false);
					((Checkbox)deleteList.get(i)).setSelected(false);
						
					
					
				}
				return;
			}
			
		}
		//=============== Start  Ayesha 29/06/2020
		else if(deleteList.contains(source)) {
				//===============End Ayesha 29/06/2020
			boolean isDeleteCb=false;
			for (int i = 0; i < deleteList.size(); i++)
			{
					source = deleteList.get(i);
					boolean selected1 = isSelectionSelected(source);
					
					if(selected1 == true)
					{
						isDeleteCb=true;
					}
			}
			
			if(isDeleteCb == true)
			{
						
				try{
						
						trx = Trx.get(Trx.createTrxName("WHRHistoryDelete"), true);
						System.out.println("WHRHistory.java=====trx.getTrxName()::"+trx.getTrxName());
						System.out.println("IsTransaction Active: "+trx.isActive());		      	
						trx.start();
						if(trx.isActive())
						{
							for (int i = 0; i < deleteList.size(); i++)
							{							
									
								source = deleteList.get(i);
														
								boolean selected1 = isSelectionSelected(source);
						
								if(selected1 == true)
								{
									isdelete = true;
									delid = i;
									
									try {
										FDialog.ask(m_WindowNo, form,"Confirmation!", "Do you want to delete ?", new Callback<Boolean>() {
											
											@Override
											public void onCallback(Boolean result) 
											{
													if(result)
													{
														try 
														{
															
															Vector productLine=(Vector)saveLeaveList.get(delid);
															String LeaveType = ((String)productLine.get(0));
															int HR_history_ID = 0;
															Date mindate = null;
															Date maxdate = null;
			
													
															if(LeaveType.contains("Casual Leave"))
															{
																LeaveType = "CLV";
															}
															else if(LeaveType.contains("Medical Leave"))
															{
																LeaveType = "MLV";
															}
															else if(LeaveType.contains("Annual Leave"))
															{
																LeaveType = "ALV";
															}
															else if(LeaveType.contains("Other Leave (Paid)"))
															{
																LeaveType = "OLP";
															}
															else if(LeaveType.contains("Other Leave (Unpaid)"))
															{
																LeaveType = "OLU";
															}
															else if(LeaveType.contains("Maternity Leave"))
															{
																LeaveType = "MAL";
															}
															///added by ahsyamal
															else if(LeaveType.contains("Casual Late Leave"))
															{
																LeaveType = "CLL";
															}
															else if(LeaveType.contains("Annual Late Leave"))
															{
																LeaveType = "ALL";
															}
															else if(LeaveType.contains("Unpaid Late Leave"))
															{
																LeaveType = "ULL";
															}
															//end shyamal
													
													//String LeaveType = ((String)productLine.get(0));
													
															Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
															BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
													
													
															String sqld = (" select  hr_history_ID,servicedate,servicedate + (cast(leavetaken as int)-1) as enddate,leavetype" +
																" from hr_history WHERE HR_EMPLOYEE_ID = '"+HR_Employee_ID+"'"
															+ " AND '"+startDate+"' between servicedate and servicedate + leavetaken and processed = 'Y' and leavetype='"+LeaveType+"'"
															);
															System.out.println(sqld);
															PreparedStatement pstmt = DB.prepareStatement(sqld.toString(), trx.getTrxName());
															try
															{
																ResultSet rs2 = pstmt.executeQuery();
														
																while(rs2.next())
																{
																	HR_history_ID = rs2.getInt(1);
																	//HR_Attribute_ID = HR_history_ID;
																	mindate = rs2.getDate(2);
																	maxdate = rs2.getDate(3);
																}
														
																rs2.close();
																pstmt.close();
															}
															catch (Exception e) {
														
															}
													
															X_HR_History history = new X_HR_History(Env.getCtx(),HR_history_ID,trx.getTrxName());
															dleave = history.getLeaveTaken();
															
															//================= processed date checking
															Timestamp leaveDate = startDate;
															boolean isprocessed=false;
															String sql2 = "select * from hr_attendance where hr_period_id in "
																	+ "(select hr_period_id from hr_period "
																	+ "where ad_client_id = '"
																	+ history.getAD_Client_ID()
																	+ "' and '"
																	+ leaveDate
																	+ "' between startdate and enddate "
																	+ " and (periodno between 1 and 12) "
																	+ ")"
																	+ " and processed='Y' and hr_employee_id='"
																	+ history.getHR_Employee_ID() + "' ";
															System.out.println("sql ::: " + sql2);
															try {
																pstmt = DB.prepareStatement(sql2, trx.getTrxName());
																ResultSet rs = pstmt.executeQuery();
																while (rs.next()) {
																	isprocessed= true;
																	
																}
																rs.close();
																pstmt.close();

															} catch (SQLException e) {
																log.log(Level.SEVERE, sql2.toString(), e);
															}
															
															if(isprocessed) {
																((Checkbox)deleteList.get(delid)).setSelected(false);
																FDialog.error(m_WindowNo, form, "Message", "Salary Processed!!! Deleted leave is not editable.");
																return ;
															}

															//=====================
															
															if(!history.getServiceDate().equals(startDate) || !history.getLeaveTaken().equals(durationValue))
															{
																/**
																 * Rifat Adde for Trx Handaling
																 */
																trx.rollback();
																trx.close();
																if(trx!=null)
																	trx = null;
																//end Rifat
																FDialog.error(m_WindowNo, form, "Message", "Deleted leave is not editable");
																return;
																
															}
															
															
															String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
													
															int HR_Leave_ID = DB.getSQLValue(trx.getTrxName(), sql,history.getHR_Employee_ID());
															if(HR_Leave_ID > 0)//means leave record found
															{
																X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,trx.getTrxName());
																
																///leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().subtract(history.getLeaveTaken()));
																//add by shyamal
																BigDecimal remLv=leave.getTotalLeaveTaken().subtract(history.getLeaveTaken());
										      			
																if(remLv.compareTo(Env.ZERO)==1)
																{
																	leave.setTotalLeaveTaken(remLv);
																}
																else 
																{
																	leave.setTotalLeaveTaken(Env.ZERO);
																}
																//end shyamal
													
																leaveDelete = leave.save();
										      			
															}
														
															if(!LeaveType.equals("CLV") || !LeaveType.equals("ALL") || !LeaveType.equals("ULL"))  ///added by shyamal
															{
																if(leaveDelete==true)
																{
																	int k=0;
																	int j = 0;
																	leaveDelete=history.delete(true, trx.getTrxName());
																	String sql1 = "Delete from hr_hoswsummery where cast(minentry as date) = '"+mindate+"'" +
																			 " and cast(maxentry  as date) = '"+maxdate+"' and late = '"+LeaveType+"' ";
																	System.out.println(sql1);
																	try{
																		k = DB.executeUpdate(sql1, trx.getTrxName());
																		
																		j = Update_Leave(HR_Employee_ID,startDate,LeaveType);
																		
																	}catch (SQLException e1) {
												                		// TODO Auto-generated catch block
												                		e1.printStackTrace();
																	}
																	
																	
																	if(k==-1 || j <= 0)
																	{
																		leaveDelete = false;
																	
																	}
																
																
																}
															}
															
														} 
														catch (Exception e) {
														// TODO: handle exception
														}
													}
													else{
														/**
														 * Rifat Adde for Trx Handaling
														 */
														trx.rollback();
														trx.close();
														if(trx!=null)
															trx = null;
														//end Rifat
														((Checkbox)deleteList.get(delid)).setSelected(false);
														return;
														
													}
													
													if(leaveDelete)
													{
														trx.commit();
														trx.close();
														if(trx!=null)
															trx = null;
														FDialog.error(m_WindowNo, form, "Message", "Leave deleted successfully");
														SessionManager.getAppDesktop().closeActiveWindow();
														return;
														
													}
													else
													{
														trx.rollback();
														trx.close();
														if(trx!=null)
															trx = null;
														FDialog.error(m_WindowNo, form, "Message", "Leave not deleted");
														return;
													}
													
													 
											}
										});
									} 
									catch (Exception e) {
										
									}
			
									
									
									
									
								/*	
								 * blocked for ask method changing for adempiere to idempiere convert T20
								 
								boolean ask=FDialog.ask(m_WindowNo, form," Do you want to delete ?");
								if(ask)
								{
									
									Vector productLine=(Vector)saveLeaveList.get(i);
									String LeaveType = ((String)productLine.get(0));
									int HR_history_ID = 0;
									Date mindate = null;
									Date maxdate = null;
			
							
									if(LeaveType.contains("Casual Leave"))
									{
										LeaveType = "CLV";
									}
									else if(LeaveType.contains("Medical Leave"))
									{
										LeaveType = "MLV";
									}
									else if(LeaveType.contains("Annual Leave"))
									{
										LeaveType = "ALV";
									}
									else if(LeaveType.contains("Other Leave (Paid)"))
									{
										LeaveType = "OLP";
									}
									else if(LeaveType.contains("Other Leave (Unpaid)"))
									{
										LeaveType = "OLU";
									}
									else if(LeaveType.contains("Maternity Leave"))
									{
										LeaveType = "MAL";
									}
									///added by ahsyamal
									else if(LeaveType.contains("Casual Late Leave"))
									{
										LeaveType = "CLL";
									}
									else if(LeaveType.contains("Annual Late Leave"))
									{
										LeaveType = "ALL";
									}
									else if(LeaveType.contains("Unpaid Late Leave"))
									{
										LeaveType = "ULL";
									}
									//end shyamal
							
							//String LeaveType = ((String)productLine.get(0));
							
									Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
									BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
							
							
									String sqld = (" select  hr_history_ID,servicedate,servicedate + (cast(leavetaken as int)-1) as enddate,leavetype" +
										" from hr_history WHERE HR_EMPLOYEE_ID = '"+HR_Employee_ID+"'"
									+ " AND '"+startDate+"' between servicedate and servicedate + leavetaken and processed = 'Y' and leavetype='"+LeaveType+"'"
									);
									System.out.println(sqld);
									PreparedStatement pstmt = DB.prepareStatement(sqld.toString(), trx.getTrxName());
									try
									{
										ResultSet rs2 = pstmt.executeQuery();
								
										while(rs2.next())
										{
											HR_history_ID = rs2.getInt(1);
											//HR_Attribute_ID = HR_history_ID;
											mindate = rs2.getDate(2);
											maxdate = rs2.getDate(3);
										}
								
										rs2.close();
										pstmt.close();
									}
									catch (Exception e) {
								
									}
							
									X_HR_History history = new X_HR_History(Env.getCtx(),HR_history_ID,trx.getTrxName());
									dleave = history.getLeaveTaken();
									
									
									if(!history.getServiceDate().equals(startDate) || !history.getLeaveTaken().equals(durationValue))
									{
										/**
										 * Rifat Adde for Trx Handaling
										 *
										trx.rollback();
										trx.close();
										if(trx!=null)
											trx = null;
										//end Rifat
										FDialog.error(m_WindowNo, form, "Message", "Deleted leave is not editable");
										return;
										
									}
									
									
									String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
							
									int HR_Leave_ID = DB.getSQLValue(trx.getTrxName(), sql,history.getHR_Employee_ID());
									if(HR_Leave_ID > 0)//means leave record found
									{
										X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,trx.getTrxName());
										
										///leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().subtract(history.getLeaveTaken()));
										//add by shyamal
										BigDecimal remLv=leave.getTotalLeaveTaken().subtract(history.getLeaveTaken());
				      			
										if(remLv.compareTo(Env.ZERO)==1)
										{
											leave.setTotalLeaveTaken(remLv);
										}
										else 
										{
											leave.setTotalLeaveTaken(Env.ZERO);
										}
										//end shyamal
							
										leaveDelete = leave.save();
				      			
									}
								
									if(!LeaveType.equals("CLV") || !LeaveType.equals("ALL") || !LeaveType.equals("ULL"))  ///added by shyamal
									{
										if(leaveDelete==true)
										{
											int k=0;
											int j = 0;
											leaveDelete=history.delete(true, trx.getTrxName());
											String sql1 = "Delete from hr_hoswsummery where cast(minentry as date) = '"+mindate+"'" +
													 " and cast(maxentry  as date) = '"+maxdate+"' and late = '"+LeaveType+"' ";
											System.out.println(sql1);
											try{
												k = DB.executeUpdate(sql1, trx.getTrxName());
												
												j = Update_Leave(HR_Employee_ID,startDate,LeaveType);
												
											}catch (SQLException e1) {
						                		// TODO Auto-generated catch block
						                		e1.printStackTrace();
											}
											
											
											if(k==-1 || j <= 0)
											{
												leaveDelete = false;
											
											}
										
										
										}
									}
									
								}
								else
								{
									/**
									 * Rifat Adde for Trx Handaling
									 *
									trx.rollback();
									trx.close();
									if(trx!=null)
										trx = null;
									//end Rifat
									((Checkbox)deleteList.get(i)).setSelected(false);
									return;
									
								}*/
			
							
			
					
				      		}
								
						}
					/*if(leaveDelete)
						{
							trx.commit();
							trx.close();
							if(trx!=null)
								trx = null;
							FDialog.error(m_WindowNo, form, "Message", "Leave deleted successfully");
							SessionManager.getAppDesktop().closeActiveWindow();
							return;
							
						}
						else
						{
							trx.rollback();
							trx.close();
							if(trx!=null)
								trx = null;
							FDialog.error(m_WindowNo, form, "Message", "Leave not deleted");
							return;
						}*/	
					}
				}
				catch(Exception e)
				{
					try
					{
						trx.rollback();
						trx.close();
						if(trx!=null)
							trx = null;
					}
					catch(Exception e1)
					{
							
					}
						
				}
			}
		}
		//=============== Start  Ayesha 29/06/2020
		else
		{
			//=============== End  Ayesha 29/06/2020
			//m_selectionList.clear();
			enddateList.clear();
			Label status = new Label();
			StringBuffer sql = new StringBuffer("");
			ResultSet rs=null;
			PreparedStatement pstmt=null;
			boolean isperiod = false;
			boolean processedperiod = false;
			BigDecimal a = new BigDecimal(.5);	
			Timestamp  EndDate = null;
			ResultSet rs1=null;
			PreparedStatement pstmt1=null;
			ResultSet rs2=null;
			PreparedStatement pstmt2=null;
			
			
			
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				//if (source == m_selectionList.get(i))
				//{
					
					source = m_selectionList.get(i);
	
					//System.out.println(source);
					boolean selected1 = isSelectionSelected(source);	
					if(selected1 == true)
					{
						if(saveLeaveList != null && saveLeaveList.size() >0)
						{
							
								Vector productLine=(Vector)saveLeaveList.get(i);
								
								String LeaveType = ((String)productLine.get(0));
								System.out.println(LeaveType);
								
								
								Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
								BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
								
								System.out.println("StartDate: " +startDate);
								System.out.println("leavetaken: " +durationValue);
								
							
								
								
								if(durationValue == null)
									durationValue = Env.ZERO;
								//int h = durationValue.compareTo(Env.ZERO);
								
								if(durationValue.compareTo(Env.ZERO)== -1)
								{
									FDialog.error(m_WindowNo, form, "Warning", "LeaveTaken must be greater than zero");
									((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
									return;
								}
								
														
								
								BigDecimal k1[] = durationValue.divideAndRemainder(a);
								
								System.out.println("remainder" +k1[1]);
								
								if(k1[1].compareTo(Env.ZERO) == 1)
								{
									FDialog.error(m_WindowNo, form, "Warning", "Enter Integer or multiple of 0.5 for leave days.");
									((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
									return;
									
								}
								
								///////////////////////leave checking//////////////////////
								
								if(LeaveType.contains("Casual Leave"))
								{
									LeaveType = "CLV";
								}
								else if(LeaveType.contains("Medical Leave"))
								{
									LeaveType = "MLV";
								}
								else if(LeaveType.contains("Annual Leave"))
								{
									LeaveType = "ALV";
								}
								else if(LeaveType.contains("Other Leave (Paid)"))
								{
									LeaveType = "OLP";
								}
								else if(LeaveType.contains("Other Leave (Unpaid)"))
								{
									LeaveType = "OLU";
								}
								else if(LeaveType.contains("Maternity Leave"))
								{
									LeaveType = "MAL";
								}
								else if(LeaveType.contains("Casual Late Leave"))
								{
									LeaveType = "CLL";
								}
								else if(LeaveType.contains("Annual Late Leave"))
								{
									LeaveType = "ALL";
								}
								else if(LeaveType.contains("Unpaid Late Leave"))
								{
									LeaveType = "ULL";
								}
								
								
								Date now = new Date();
								int year = now.getYear() + 1900;
								////////////// added by shyamal
								String qryExtn="";
								String qryExtnValue="";
								
								if(LeaveType.equals("CLV") || LeaveType.equals("CLL"))
								{
										qryExtn=" or leavetype in('CLV','CLL')" ;
										qryExtnValue=" or value in('CLV','CLL')" ;
								}
								else if(LeaveType.equals("ALV") || LeaveType.equals("ALL"))
								{
										qryExtn=" or leavetype in('ALV','ALL')" ;
										qryExtnValue=" or value in('ALV','ALL')" ;
								}
								//////////////end
								
								
								
								String sql1 = "SELECT qty FROM hr_leavetype WHERE Value = '"+LeaveType+"' " +
									qryExtnValue +
										" ";
								int allowedLeave = DB.getSQLValue(get_TrxName(), sql1);
								
								boolean isProbation= isProbation(startDate,HR_Employee_ID);
								if(isProbation)
								{
									MHREmployee emp = new MHREmployee(Env.getCtx(),HR_Employee_ID,null);
									String sqlPL = "SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"+HR_Employee_ID+"'"+
									   " and processed = 'Y' "
									   //+ " and date_part('year',cast(servicedate as date)) =" +year+
									   + " and servicedate::date >= '" +emp.getStartDate()+"' "+
									    " and (leavetype = '"+LeaveType+"' "+qryExtn+" )"+ //by ayesha for probation @24april2022
									   "";
								BigDecimal TotalLVTakenOnPro = DB.getSQLValueBD(get_TrxName(), sqlPL);
								
								//=======by ayesha
								//if(LeaveType.equalsIgnoreCase("CLV")) {
								if(LeaveType.equalsIgnoreCase("CLV") || LeaveType.equalsIgnoreCase("CLL")) {
									BigDecimal LAllow=new BigDecimal(5).subtract(TotalLVTakenOnPro);
									allowedLeave=5;
									if(LAllow.compareTo(Env.ZERO)==-1) LAllow=Env.ZERO;
									if((LAllow.subtract(durationValue).signum() < 0 ) && !LeaveType.equalsIgnoreCase("OLP") && !LeaveType.equalsIgnoreCase("OLU") && !LeaveType.equalsIgnoreCase("ULL") &&  durationValue != null)
									{
										//FDialog
										FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for this category "+LeaveType+ "."
												+ " AllowedLeave is "+allowedLeave+" days" + ". "
												+ " Already " +TotalLVTakenOnPro+ " Days taken" );
										//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
										((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
										return;
									}
								}
								if(LeaveType.equalsIgnoreCase("MLV")) {
									BigDecimal LAllow=new BigDecimal(7).subtract(TotalLVTakenOnPro);
									allowedLeave=7;
									if(LAllow.compareTo(Env.ZERO)==-1) LAllow=Env.ZERO;
									if((LAllow.subtract(durationValue).signum() < 0 ) && !LeaveType.equalsIgnoreCase("OLP") && !LeaveType.equalsIgnoreCase("OLU") && !LeaveType.equalsIgnoreCase("ULL") &&  durationValue != null)
									{
										//FDialog
										FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for this category "+LeaveType+ "."
												+ "AllowedLeave is "+allowedLeave+" days" + ". "
														+ " Already " +TotalLVTakenOnPro+ " Days taken" );
										//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
										((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
										return;
									}
								}
												
								/*
								BigDecimal LAllow=new BigDecimal(4).subtract(TotalLVTakenOnPro);
									allowedLeave=LAllow.intValue();
									if(LAllow.compareTo(Env.ZERO)==-1) LAllow=Env.ZERO;
									if((LAllow.subtract(durationValue).signum() < 0 ) && !LeaveType.equalsIgnoreCase("OLP") && !LeaveType.equalsIgnoreCase("OLU") && !LeaveType.equalsIgnoreCase("ULL") &&  durationValue != null)
									{
										//FDialog
										FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for this category "+LeaveType+ ".AllowedLeave is "+LAllow+" days" + ". Already " +TotalLVTakenOnPro+ " Days taken" );
										//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
										((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
										return;
									}
									*/
								//end
								}
								
							///	Date now = new Date();
							///	int year = now.getYear() + 1900;
								
								sql1 = "SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"+HR_Employee_ID+"'"+
									   " and processed = 'Y' and date_part('year',cast(servicedate as date)) =" +year+
									   " and (leavetype = '"+LeaveType+"' "+qryExtn+" )"+
									   "";
								BigDecimal TotalLeaveTaken = DB.getSQLValueBD(get_TrxName(), sql1);
								if(!LeaveType.equalsIgnoreCase("OLP") && !LeaveType.equalsIgnoreCase("OLU") && !LeaveType.equalsIgnoreCase("ULL") &&  durationValue != null && TotalLeaveTaken!= null && allowedLeave != 0 && allowedLeave > 0)
								{
									if((new BigDecimal(allowedLeave).subtract(TotalLeaveTaken.add(durationValue) ).signum() < 0 ) && !isProbation) 
									{
										//FDialog
										FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for this category "+LeaveType+ ".AllowedLeave is "+allowedLeave+" days" + ". Already " +TotalLeaveTaken+ " Days taken" );
										//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
										((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
										return;
									}
									
									else if((new BigDecimal(allowedLeave).subtract(durationValue).signum() < 0 ) && isProbation) 
									{
										//FDialog
										FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for this category "+LeaveType+ ".AllowedLeave is "+allowedLeave+" days" + ". Already " +TotalLeaveTaken+ " Days taken" );
										//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
										((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
										return;
									}
								}
								
								////////////
								
								if(startDate!=null && (LeaveType.equals("CLL") || LeaveType.equals("ALL") || LeaveType.equals("ULL")))
								{
									long duration=Math.round(durationValue.floatValue());
									long duration1=duration-1;
					                EndDate = new Timestamp(startDate.getTime() + (duration1*60*60*24*1000 ));
					                String name = getDayName(startDate,Locale.US);
					             /*   if(EndDate.getMonth() != startDate.getMonth())
					                {
					                	((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
					                	java.sql.Date  date = new java.sql.Date(EndDate.getTime()); 
					                	((WDateEditor)productLine.get(3)).setValue("");
					                	FDialog.error(m_WindowNo, form, "Warning", "LeaveTaken " +duration+ " days."+"Leave Enddate will be " +date+". Enter The Leave For The Same Payroll Period.");
					                	return;
					                	
					                }*/
					                if(startDate != null && !durationValue.equals(Env.ZERO))
					                {
					                	((WNumberEditor)productLine.get(2)).setValue(durationValue);
		                				 ((WDateEditor)productLine.get(1)).setValue(startDate);
		                				 ((WDateEditor)productLine.get(3)).setValue(EndDate);
					                }
					                
					               /// lateLeaveEntry(startDate,EndDate,LeaveType,HR_Employee_ID);
					                
					                
									////return;
								}
								//////////
								else 
								{
								if(startDate != null && !durationValue.equals(Env.ZERO) )
						        {
									
										long duration=Math.round(durationValue.floatValue());
										long duration1=duration-1;
						                long l = startDate.getTime();
						                EndDate = new Timestamp(startDate.getTime() + (duration1*60*60*24*1000 ));
						                String name = getDayName(startDate,Locale.US);
						                	sql = new StringBuffer("");
						                	sql.append(""+
						                		   " select * from hr_hoswsummery"+
						                		   " where trunc(minentry) between ('"+startDate+"')"+
						                		   " and ('"+EndDate+"')"+
						                		   " and late not like '%LV%'  and late not like '%MAL%' and late not like '%OL%' and work_no = '"+value+"'");
						                
						                	System.out.println(sql);
						                	pstmt1 = DB.prepareStatement(sql.toString(), null);
										
						                	try {
						                		rs1 = pstmt1.executeQuery();
						                		while(rs1.next())
						                		{
						                			/* // blocked by ayesha
						                			if(name.compareTo("Saturday")==0 && editleave == false)
						                			{
						                				FDialog.error(m_WindowNo, form, "Warning", "Employee is present in requested leave date " );
						                				if(editleave == false)
						                				 {
						                					 ((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
						                					 ((WDateEditor)productLine.get(3)).setValue("");
						                				 }
						                				else
						                				{
						                					((WNumberEditor)productLine.get(2)).setValue(leave_taken);
							                				 ((WDateEditor)productLine.get(1)).setValue(eservice_date);
							                				 ((WDateEditor)productLine.get(3)).setValue(eend_date);
						                				}
						                				return;
						                				
						                			}
						                			*/
						                			
						                			 if(!durationValue.equals(new BigDecimal(.5)))
										                {
						                				 FDialog.error(m_WindowNo, form, "Warning", "Employee is present in requested leave date " );
						                				 if(editleave == false)
						                				 {
						                					 ((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
						                					 ((WDateEditor)productLine.get(3)).setValue("");
						                				 }
						                				 else
							                			 {
						                					 
							                					 ((WNumberEditor)productLine.get(2)).setValue(leave_taken);
								                				 ((WDateEditor)productLine.get(1)).setValue(eservice_date);
								                				 ((WDateEditor)productLine.get(3)).setValue(eend_date);
								                			
							                			 }
						                				 return;
										                }
						                			 else
						                			 {
						                				 sql = new StringBuffer("");
						                				 sql.append("select leavetaken from HR_History WHERE HR_Employee_ID ="+HR_Employee_ID+
						                						 " AND IsActive = 'Y' AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' ) AND trunc(servicedate) = '"+startDate+"'" +
						                						 " AND processed = 'Y' and leavetaken=.5 ");
						                				 System.out.println(sql);
										                 pstmt2 = DB.prepareStatement(sql.toString(), null);
										                 try {
										                		rs2 = pstmt2.executeQuery();
										                		if(rs2.next())
										                		{
										                			FDialog.error(m_WindowNo, form, "Warning", ".5 day leave already entered on requested leave date " );
									                				 ((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
									                				 ((WDateEditor)productLine.get(3)).setValue("");
									                				 return;
										                			
										                		}
										                		rs2.close();
										                		pstmt2.close();
										                 }
										                 catch (SQLException e1) {
										                		// TODO Auto-generated catch block
										                		e1.printStackTrace();
										                 }
										                 
						                				 
						                			 }
												
						                		}
						                		rs1.close();
						                		pstmt1.close();
						                	} catch (SQLException e1) {
						                		// TODO Auto-generated catch block
						                		e1.printStackTrace();
						                	}
						                
						                
						                if(EndDate.getMonth() != startDate.getMonth())
						                {
						                	((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
						                	java.sql.Date      date      = new           java.sql.Date(EndDate.getTime()); 
						                	((WDateEditor)productLine.get(3)).setValue("");
						                	FDialog.error(m_WindowNo, form, "Warning", "LeaveTaken " +duration+ " days."+"Leave Enddate will be " +date+". Enter The Leave For The Same Payroll Period.");
						                	return;
						                	
						                }
						                String sqlperiod="SELECT hr_period_id from hr_period where cast('"+startDate+"' as date) between cast(startdate as date) and cast(enddate as date) and PeriodNo<=12 ";
						                int periodID=DB.getSQLValue(null, sqlperiod);
						                
						                
						                sql = new StringBuffer("");
						                
						                //sql.append("SELECT processed,hr_period_id,name from hr_period where cast('"+startDate+"' as date) between cast(startdate as date) and cast(enddate as date) ");
										sql.append("SELECT processed,hr_process_id,hr_period_id, name from hr_process where ad_org_id=(select ad_org_id from hr_employee where hr_employee_id="+HR_Employee_ID+") and hr_period_id="+periodID+" ");
										System.out.println(sql);
										pstmt = DB.prepareStatement(sql.toString(), null);
										try {
											rs = pstmt.executeQuery();
											if(rs.next())
											{
												if(rs.getString(1).equals("Y"))
												{
													((WDateEditor)productLine.get(1)).setValue("");
													((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
								                	((WDateEditor)productLine.get(3)).setValue("");
													FDialog.error(m_WindowNo, form, "Warning", "Payroll " +rs.getString(2)+" Is Already Processed");
													return;
												}
												
											}
										/*	else
											{
												((WDateEditor)productLine.get(1)).setValue("");
												((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
							                	((WDateEditor)productLine.get(3)).setValue("");
												FDialog.error(m_WindowNo, form, "Warning", "No Payroll Period Is Defined");
												return;
											}*/
											rs.close();
											pstmt.close();
										} catch (SQLException e) {
											// TODO Auto-generated catch block
											e.printStackTrace();
										}
						                
						                Boolean R = RLeave_Check(LeaveType,startDate,EndDate,durationValue);
						                if(R == false)
						                {
						                	FDialog.error(m_WindowNo, form, "Warning", "Already Leave is entered.");
						                	((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
						                	((WDateEditor)productLine.get(3)).setValue("");
						                	return;
						                }
						                
						        		Vector<Object> line2 = new Vector<Object>();
						        		line2.add(LeaveType);
						        		line2.add(startDate);
						        		line2.add(EndDate);
						        		///
						        		line2.add(durationValue);
						        		///
						                enddateList.add(line2);
						                int k = leavecheck(startDate);
						                int j = nextleavecheck(EndDate);
						                int L = isLeaveExistBWDate(startDate,EndDate);
						                if(k==1 && j==1 && L==1)
						                {
						                	((WDateEditor)productLine.get(3)).setValue(EndDate);
						                }
						                else
						                {
						                	if(editleave== true)
						                	{
						                		FDialog.error(m_WindowNo, form, "Warning", "Already Is In Leave.");
						                		((WNumberEditor)productLine.get(2)).setValue(leave_taken);
				                				((WDateEditor)productLine.get(1)).setValue(eservice_date);
				                				((WDateEditor)productLine.get(3)).setValue(eend_date);
							                	return;
						                		
						                	}
						                	else
						                	{
						                	
						                	((WDateEditor)productLine.get(1)).setValue("");
						                	((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
						                	((WDateEditor)productLine.get(3)).setValue("");
						                	FDialog.error(m_WindowNo, form, "Warning", "Already Is In Leave.");
						                	return;
						                	}
						                }
						        }
								}
						}
					}
					if(selected1==false)
					{
						Vector productLine=(Vector)saveLeaveList.get(i);
						((WDateEditor)productLine.get(1)).setValue("");
						((WNumberEditor)productLine.get(2)).setValue(null);
	               	    ((WDateEditor)productLine.get(3)).setValue("");
	               	    ((Textbox)productLine.get(4)).setValue(null);
					}
			}
		}
	}



///durationValue parameter added by shyamal for the purpose of 2 leave on same date 
	private  Boolean RLeave_Check(String leaveType, Timestamp startDate, Timestamp endDate,BigDecimal durationValue) {
		// TODO Auto-generated method stub
		
		if(enddateList.size()>0 && enddateList != null)
			{
				for(int i=0;i<enddateList.size();i++)
				{
					Vector Line=(Vector)enddateList.get(i);
					String lev = ((String)Line.get(0));
					Date sdate = ((Date)Line.get(1));
					Date edate = ((Date)Line.get(2));
					BigDecimal LVTaken = ((BigDecimal)Line.get(3));
					if(startDate.compareTo(sdate) > 0)
					{
						if(endDate.compareTo(sdate) == 0)
						{
							return true;
						}
						if(endDate.compareTo(edate) == 0)
						{
							return false;
						}
						if(startDate.compareTo(edate) == 0)
						{
							return false;
						}
						if(startDate.compareTo(edate) < 0)
						{
							return false;
						}
						//return true;
					}
					else
					{
						if(startDate.compareTo(sdate) == 0)
						{
							//if added by shyamal to enable 2 type of leave on same date with .5 and .5
							if(LVTaken.compareTo(Env.ONE)==-1 && durationValue.compareTo(Env.ONE)==-1)
							{
								BigDecimal lvSum=LVTaken.add(durationValue);
								if(lvSum.compareTo(Env.ONE)==0) return true;
							}
							else return false;
						}
						if(endDate.compareTo(sdate) > 0)
						{
							return false;
						}
						if(endDate.compareTo(sdate) == 0)
						{
							return false;
						}
					}
				}
			}
		
		return true;
	}
	
	

	private  Boolean RLeave_Check1(String leaveType, Timestamp startDate,Timestamp endDate) {
		// TODO Auto-generated method stub
		
		
		if(enddateList1.size()>0 && enddateList1 != null)
			{
				for(int i=0;i<enddateList1.size();i++)
				{
					Vector Line=(Vector)enddateList1.get(i);
					String lev = ((String)Line.get(0));
					Date sdate = ((Date)Line.get(1));
					Date edate = ((Date)Line.get(2));
					if(startDate.compareTo(sdate) > 0)
					{
						if(endDate.compareTo(sdate) == 0)
						{
							return true;
						}
						if(endDate.compareTo(edate) == 0)
						{
							return false;
						}
						if(startDate.compareTo(edate) == 0)
						{
							return false;
						}
						if(startDate.compareTo(edate) < 0)
						{
							return false;
						}
						return true;
					}
					else
					{
						if(startDate.compareTo(sdate) == 0)
						{
							return false;
						}
						if(endDate.compareTo(sdate) > 0)
						{
							return false;
						}
						if(endDate.compareTo(sdate) == 0)
						{
							return false;
						}
						
					}
				}
			}
		
		return true;
	}




	private int leavecheck(Timestamp endDate) {
		// TODO Auto-generated method stub
		
		Boolean Check = true;
		Date Sdate;
		Date Sdate1;
		Date datecheck;
		Date now = new Date();
		int year = now.getYear() + 1900;
		String sql1 = "select cast(max(servicedate) as date) from HR_History WHERE HR_Employee_ID ="+HR_Employee_ID+  //,max(leavetaken) as days
				  " AND IsActive = 'Y' AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' ) AND processed = 'Y' AND cast(servicedate as date) <= cast('"+endDate+"' as date)"+
				  " AND date_part('year',cast(servicedate as date))=" +year+
				  " ";
		System.out.println(sql1);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Sdate = rs.getDate(1);
				if(Sdate != null)
				{
				String s=Sdate.toString();
				
				System.out.println(Sdate);
				if( s != null)
				{
					
					String sql2 = "select leavetaken from HR_History WHERE HR_Employee_ID ="+HR_Employee_ID+ 
							" AND IsActive = 'Y' AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' ) AND trunc(servicedate) = '"+Sdate+"'AND processed = 'Y'";
							System.out.println(sql2);
					PreparedStatement pstmt1 = DB.prepareStatement(sql2.toString(), null);
					ResultSet rs1 = pstmt1.executeQuery();
					while(rs1.next())
					{
						BigDecimal lday1 = rs1.getBigDecimal(1);
						int i1 = Math.round(lday1.floatValue());
						int i2 = i1-1;
						Sdate1 = new Date(Sdate.getTime() + ( i2*86400*1000 ));
					
						java.sql.Date date      = new java.sql.Date(endDate.getTime()); 
						java.sql.Date date1     = new java.sql.Date(Sdate.getTime());
						
						boolean s1 = Sdate1.after(date);
				
						if (Sdate1.after(date) || Sdate1.equals(date) || date.equals(date1))
						{
								System.out.println("Start date is greater than end date");
								return 0;
						}
						else
						{
							
						}
						return 1;
					}
					rs1.close();
					pstmt1.close();
				
				}
				}
			}

			rs.close();
			pstmt.close();
			
			}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE, sql1.toString(), e1);
		}
		return 1;
		
	}
	
	
	
	private int nextleavecheck(Timestamp endDate) {
		// TODO Auto-generated method stub
		
		Boolean Check = true;
		Date Sdate;
		Date Sdate1;
		Date datecheck;
		Date now = new Date();
		int year = now.getYear() + 1900;
		String sql1 = "select cast(min(servicedate) as date) from HR_History WHERE HR_Employee_ID ="+HR_Employee_ID+  //,max(leavetaken) as days
				  " AND IsActive = 'Y' AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' ) AND processed = 'Y' AND cast(servicedate as date) >= cast('"+endDate+"' as date)"+
				  " AND date_part('year',cast(servicedate as date))=" +year;
		System.out.println(sql1);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Sdate = rs.getDate(1);
				if(Sdate != null)
				{
				String s=Sdate.toString();
				
				System.out.println(Sdate);
				if( s != null)
				{
					
					String sql2 = "select leavetaken from HR_History WHERE HR_Employee_ID ="+HR_Employee_ID+ 
							" AND IsActive = 'Y' AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' ) AND trunc(servicedate) = '"+Sdate+"'AND processed = 'Y'";
							System.out.println(sql2);
					PreparedStatement pstmt1 = DB.prepareStatement(sql2.toString(), null);
					ResultSet rs1 = pstmt1.executeQuery();
					while(rs1.next())
					{
						BigDecimal lday1 = rs1.getBigDecimal(1);
						int i1 = Math.round(lday1.floatValue());
						int i2 = i1-1;
						Sdate1 = new Date(Sdate.getTime() + ( i2*86400*1000 ));
					
						java.sql.Date date      = new java.sql.Date(endDate.getTime()); 
						java.sql.Date date1     = new java.sql.Date(Sdate.getTime());
						
						boolean s1 = date.after(Sdate1);
				
						if (date.after(date1) || date1.equals(date) || date.equals(Sdate1))
						{
								if(date.after(Sdate1))
								{	
									return 1;	
								}
								System.out.println("Start date is greater than end date");
								return 0;
						}
						else
						{
							
						}
					}
					rs1.close();
					pstmt1.close();
				}
				}
			}

			rs.close();
			pstmt.close();
			
			}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE, sql1.toString(), e1);
		}
		return 1;
	}
	

	private boolean isSelectionSelected(Object source) {
		// TODO Auto-generated method stub
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}




	private void cmd_save(){
		// TODO Auto-generated method stub
		
		
		
		int k =0;
		BigDecimal m = Env.ZERO;
		BigDecimal tday = Env.ZERO;
		BigDecimal four = new BigDecimal(4);
		BigDecimal five = new BigDecimal(5);
		BigDecimal seven = new BigDecimal(7);
		String LeaveType = null;
		//trx=null;
      	//trx = Trx.get(Trx.createTrxName(trxName1), true);
		
		//=============by ayesha
		String leaveType="";
		
		
		X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),HR_Employee_ID,get_TrxName());
		String givenMovementList_msg="<b><font size=1>Confirm Leave.</font></b>";
				
		
		givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
				"<tr>" +
				"<td BGCOLOR='#339999' colspan=3><font size=-2>EmpName :"+emp.getName()+"</font></td>" +
				"</tr>"+
				"<tr BGCOLOR='#C0C0C0'>" +
				"<td><font size=1>LeaveTYpe</font></td>"+		 	
				"<td><font size=1>StartDate</font></td>" +
				"<td><font size=1>LeaveTaken</font></td>" +
				"</tr>";
		
		boolean isAtLeastOneSelected=false;
		if(isprobation == true)
		{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			boolean selected1 = isSelectionSelected(m_selectionList.get(i));
			if(selected1 == true)
			{
				
				isAtLeastOneSelected=true;
				if(saveLeaveList != null && saveLeaveList.size() >0)
				{
					Vector productLine=(Vector)saveLeaveList.get(i);
					LeaveType = ((String)productLine.get(0));
					BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
					m = durationValue.add(m);
					
					if(LeaveType.contains("Casual Leave"))
					{
						leaveType = "'CLV'";
					}
					else if(LeaveType.contains("Medical Leave"))
					{
						leaveType = "'MLV'";
					}				
					else if(LeaveType.contains("Casual Late Leave"))
					{
						leaveType = "'CLL'";
					}
					String qryExtn="";
					if(leaveType.equals("'CLV'") || leaveType.equals("'CLL'"))
					{
							qryExtn=" or leavetype in('CLV','CLL')" ;
					}
					tday = Env.ZERO;
					pleave=  Env.ZERO;
					
					if(  leaveType != null && !leaveType.isEmpty() && !leaveType.isBlank()  ) {
					
						PreparedStatement pstmt=null;
						ResultSet rs=null;
						StringBuffer sql = new StringBuffer("");
						/*
						sql.append("select "+
								" sum(totalleavetaken) " +
								" from hr_leave " +
								" where HR_Employee_ID=" +HR_Employee_ID
								+" and (leavetype like " +leaveType  +qryExtn+")"
								);
							*/
						sql.append( "SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"+HR_Employee_ID+"'"+
						   " and processed = 'Y' "
						   //+ " and date_part('year',cast(servicedate as date)) =" +year+
						   + " and servicedate::date >= '" +emp.getStartDate()+"' "+
						    " and (leavetype = '"+LeaveType+"' "+qryExtn+" )"+ //by ayesha for probation @24april2022
						   "");
						System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"+sql.toString());
						pstmt = DB.prepareStatement(sql.toString(), null);
						try {
							ResultSet rs2 = pstmt.executeQuery();
							if (rs2.next())
							{
								pleave = rs2.getBigDecimal(1);
							}
							pstmt.close();
							rs2.close();
						} catch (SQLException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
					
					if (pleave != null)
					{
						tday = m.add(pleave);
					}
					else
					{
						tday = m;
						pleave = Env.ZERO;
					}
					
					//if(tday.compareTo(five)== 1 && (LeaveType.contains("Casual Leave")))
					if( tday.compareTo(five)== 1 && (leaveType.equals("'CLV'") || leaveType.equals("'CLL'") ) )
					{
						FDialog.error(m_WindowNo, form, "Warning", "Employee is in probation period."
								+ "Casual leave must not be greater than 5 days.");
						//isEntered=false;// 29 July 09
						return;
						
					}
					if(tday.compareTo(seven)== 1 && ( LeaveType.contains("Medical Leave")))
					{
						FDialog.error(m_WindowNo, form, "Warning", "Employee is in probation period."
								+ "Medical leave must not be greater than 7 days.");
						//isEntered=false;// 29 July 09
						return;
						
					}
					
				}
			}
		}
	
		
		
		
		//end
		
		//===========blocked by ayesha
		/*
		if (pleave != null)
		{
			tday = m.add(pleave);
		}
		else
		{
			tday = m;
			pleave = Env.ZERO;
		}
		
		
		if(tday.compareTo(four)== 1 && (LeaveType.contains("Casual Leave") || LeaveType.contains("Medical Leave")))
		{
			FDialog.error(m_WindowNo, form, "Warning", "Employee is in probation period.leave must not be greater than 4 days.");
			//isEntered=false;// 29 July 09
			return;
			
		}
		*/		
		//end
		}

		for (int i = 0; i < m_selectionList.size(); i++)
		{
			//source = (object) m_selectionList.get(i);

			//System.out.println(source);
			boolean selected1 = isSelectionSelected(m_selectionList.get(i));	
			if(selected1 == true)
			{
				
				isAtLeastOneSelected=true;
				if(saveLeaveList != null && saveLeaveList.size() >0)
				{
					
						Vector productLine=(Vector)saveLeaveList.get(i);
						
						LeaveType = ((String)productLine.get(0));
						System.out.println(LeaveType);
						Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
						BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
						String remark = ((Textbox) productLine.get(4)).getValue();
						
						
						System.out.println("StartDate: " +startDate);
						System.out.println("leavetaken: " +durationValue);
						System.out.println("remark: " +remark);
						
						if(startDate == null)
						{
							FDialog.error(m_WindowNo, form, "Error", "Please enter The startdate for " +LeaveType);
							return;
							
						}
						if(durationValue == null || durationValue.compareTo(Env.ZERO)<=0)
						{
							FDialog.error(m_WindowNo, form, "Error", "LeaveTaken must be greater than zero for " +LeaveType);
							return;
							
							
						}
						if(durationValue.compareTo(new BigDecimal(.5))==0 && (!LeaveType.contains("Annual Late Leave") && !LeaveType.contains("Casual Late Leave") && !LeaveType.contains("Unpaid Late Leave")))
						{
							String name1 = getDayName(startDate,Locale.US);
							//if(!name1.equals("Saturday")) // blocked by ayesha
							//{
							
								if(remark=="")
								{
									FDialog.error(m_WindowNo, form, "Warning", "Please fill up remarks for .5 day leave" );
									return;
								}
								else
								{
									if(!remark.startsWith("1") && !remark.startsWith("2"))
									{
										FDialog.error(m_WindowNo, form, "Warning", "Remarks will be start with 1 or 2.1 for 1st half leave and 2 for 2nd half leave" );
										return;
									}
								}
							//}
						}
						
						
						givenMovementList_msg=givenMovementList_msg+"" +
						"<tr>" +
						"<td BGCOLOR='#4E9258'><font size=-2>"+LeaveType+"</font></td>" +
						"<td BGCOLOR='#66FFCC'><font size=-2>"+startDate+"</font></td>" +
						"<td BGCOLOR='#66FFCC'><font size=-2>"+durationValue+"</font></td>" +						
						"</tr>" ;
				}
			}
		}
		
		if(!isAtLeastOneSelected)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			//isEntered=false;// 29 July 09
			return;
		}
		
		givenMovementList_msg=givenMovementList_msg+"</table>";
		
		
		try {
			FDialog.ask(m_WindowNo, form,givenMovementList_msg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
					String LeaveType= null;

					int k =0;
						if(result)
						{

							try{
								isCommit=true;
								String info = " ";
								String info1 = " ";
								trx = Trx.get(Trx.createTrxName("WHRHistory"), true);
								System.out.println("WHRHistory.java=====trx.getTrxName()::"+trx.getTrxName());
								System.out.println("IsTransaction Active: "+trx.isActive());		      	
						      	trx.start();
						      	if(trx.isActive())
								{
									for (int i = 0; i < m_selectionList.size(); i++)
										{
											boolean selected1 = isSelectionSelected(m_selectionList.get(i));	
											if(selected1 == true)
											{
												if(saveLeaveList != null && saveLeaveList.size() >0)
												{
												try {
														int HR_Attendance_ID = 0;
														
														String msgLeaveType = null;
														
														Vector productLine=(Vector)saveLeaveList.get(i);
															
														 LeaveType = ((String)productLine.get(0));
														System.out.println(LeaveType);
															
														Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
														BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
														Timestamp enddate = (Timestamp)(((WDateEditor)productLine.get(3)).getValue());
														String remark = ((Textbox) productLine.get(4)).getValue();
															
														System.out.println("StartDate: " +startDate);
														System.out.println("leavetaken: " +durationValue);
														
														
														if(LeaveType.contains("Casual Leave"))
														{
															LeaveType = "CLV";
														}
														else if(LeaveType.contains("Medical Leave"))
														{
															LeaveType = "MLV";
														}
														else if(LeaveType.contains("Annual Leave"))
														{
															LeaveType = "ALV";
														}
														else if(LeaveType.contains("Other Leave (Paid)"))
														{
															LeaveType = "OLP";
														}
														else if(LeaveType.contains("Other Leave (Unpaid)"))
														{
															LeaveType = "OLU";
														}
														else if(LeaveType.contains("Maternity Leave"))
														{
															LeaveType = "MAL";
														}
														else if(LeaveType.contains("Casual Late Leave"))
														{
															LeaveType = "CLL";
														}
														else if(LeaveType.contains("Annual Late Leave"))
														{
															LeaveType = "ALL";
														}
														else if(LeaveType.contains("Unpaid Late Leave"))
														{
															LeaveType = "ULL";
														}
												      		if(getHistory_id == 0)
												      		{
												      			X_HR_History history = new X_HR_History(Env.getCtx(),0,trx.getTrxName());
												      			history.setAD_Org_ID(AD_Org_ID);
												      			history.setHR_Employee_ID(HR_Employee_ID);
												      			history.setServiceDate(startDate);
												      			history.setLeaveTaken(durationValue);
												      			history.setLeaveType(LeaveType);
												      			history.setValue(value);
												      			history.setType("V");
												      			history.setProcessed(false);
												      			history.setProcessing(false);
												      			history.setDescription(remark);
												      			history.save();
															
												      			msgLeaveType = history.getLeaveType();
												      			HR_Attribute_ID = history.getHR_History_ID();
												      		}
												      		else
												      		{
												      			Boolean is_leaveupdate = false;
												      			Boolean is_historyupdate = false;
															
													      		HR_Attribute_ID = getHistory_id;
													      		X_HR_History history = new X_HR_History(Env.getCtx(),getHistory_id,trx.getTrxName());
													      		BigDecimal EditLeave = history.getLeaveTaken();
													      		history.setProcessed(false);
													      		history.setServiceDate(startDate);
													      		history.setLeaveTaken(durationValue);
													      		history.setLeaveType(LeaveType);
													      		history.setDescription(remark);
															
															
													      		String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
															
													      		int HR_Leave_ID = DB.getSQLValue(get_TrxName(), sql,history.getHR_Employee_ID());
													      		if(HR_Leave_ID > 0)//means leave record found
													      		{
													      			X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,trx.getTrxName());
													      			
													      			leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().subtract(EditLeave));
																
													      			is_leaveupdate = leave.save();
													      			if(!is_leaveupdate){
													      				isCommit=false;
													      			}
													      		}
													      		if (is_leaveupdate==true)
													      		{
													      			is_historyupdate = history.save();
													      			if(!is_historyupdate){
													      				isCommit=false;
													      			}
													      		}
													      		msgLeaveType = history.getLeaveType();
															}
														//orgField.setReadWrite(true);
														EmpField.setDisabled(true);
														/*
														 * blocked for avoiding error T20*/
														HRHistoryProcessing1 process1 = new HRHistoryProcessing1();
														System.out.println(HR_Attribute_ID);
														String mag = process1.prepare1(HR_Attribute_ID,trx);
														
														if(mag.compareTo("1") == 0 && isCommit)
														{
															if(LeaveType.equals("ALL") || LeaveType.equals("CLL") || LeaveType.equals("ULL"))
															{
																k=1;
															}
															else
															{
															k = Update_Leave(HR_Employee_ID,startDate,LeaveType);
															}
															if(k != 0)
															{
																confirmPanel.setEnabled("Ok", false);
																info =  "Leave Created For Employee Attendance ID "+k;
															}
															else
															{
																isCommit = false;
																info1 = info1 + " Leave is not processed";
															}
														}
														else if(mag.compareTo("01") == 0)
														{
															isCommit = false;
															FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for "+msgLeaveType);
															//trx.rollback();
//															trx.rollback();
//															trx.close();
//															if(trx!=null)
//																trx = null;
															info1 = info1 + " Not enough leave left for " +msgLeaveType;
															//return;
														}
														else
														{
															isCommit = false;
															FDialog.info(m_WindowNo, form, "Message ","Leave is not processed");
//															trx.rollback();
//															trx.close();
//															if(trx!=null)
//																trx = null;
															//return;
															info1 = info1 + " Leave is not processed";
														}
														//trx.commit();
													} catch (Exception e) {
															// TODO Auto-generated catch block
															e.printStackTrace();
															//FDialog.error(m_WindowNo, form, "Rollbacked", e.getMessage());

															//trx.rollback();
															k =0;
													}
//													finally
//													{
//														trx.close();	
//													}
													}
												}
											}
									if(isCommit)
									{
										trx.commit();
										trx.close();
										if(trx != null)
											trx = null;
										
										FDialog.info(m_WindowNo, form, "Message",info);
										SessionManager.getAppDesktop().closeActiveWindow();
									}
									else
									{
										trx.rollback();
										trx.close();
										if(trx!=null)
											trx = null;
										
										FDialog.info(m_WindowNo, form, "Message","Rollbacked " + info1);
										
										
									}
							
						

									}
							}
								catch(Exception e)
								{
									try{
									trx.rollback();
									trx.close();
									if(trx!=null)
										trx = null;
									
									FDialog.info(m_WindowNo, form, "Message","Leave Not processed");
									}
									catch(Exception e1)
									{
										
									}
								
								}
							
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}

	/*	boolean ask=FDialog.ask(m_WindowNo, form, givenMovementList_msg);
		
					
			if(ask == true)
			{
			try{
				isCommit=true;
				String info = " ";
				String info1 = " ";
				trx = Trx.get(Trx.createTrxName("WHRHistory"), true);
				System.out.println("WHRHistory.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());		      	
		      	trx.start();
		      	if(trx.isActive())
				{
					for (int i = 0; i < m_selectionList.size(); i++)
						{
							boolean selected1 = isSelectionSelected(m_selectionList.get(i));	
							if(selected1 == true)
							{
								if(saveLeaveList != null && saveLeaveList.size() >0)
								{
								try {
										int HR_Attendance_ID = 0;
										
										String msgLeaveType = null;
										
										Vector productLine=(Vector)saveLeaveList.get(i);
											
										 LeaveType = ((String)productLine.get(0));
										System.out.println(LeaveType);
											
										Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
										BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
										Timestamp enddate = (Timestamp)(((WDateEditor)productLine.get(3)).getValue());
										String remark = ((Textbox) productLine.get(4)).getValue();
											
										System.out.println("StartDate: " +startDate);
										System.out.println("leavetaken: " +durationValue);
										
										
										if(LeaveType.contains("Casual Leave"))
										{
											LeaveType = "CLV";
										}
										else if(LeaveType.contains("Medical Leave"))
										{
											LeaveType = "MLV";
										}
										else if(LeaveType.contains("Annual Leave"))
										{
											LeaveType = "ALV";
										}
										else if(LeaveType.contains("Other Leave (Paid)"))
										{
											LeaveType = "OLP";
										}
										else if(LeaveType.contains("Other Leave (Unpaid)"))
										{
											LeaveType = "OLU";
										}
										else if(LeaveType.contains("Maternity Leave"))
										{
											LeaveType = "MAL";
										}
										else if(LeaveType.contains("Casual Late Leave"))
										{
											LeaveType = "CLL";
										}
										else if(LeaveType.contains("Annual Late Leave"))
										{
											LeaveType = "ALL";
										}
										else if(LeaveType.contains("Unpaid Late Leave"))
										{
											LeaveType = "ULL";
										}
								      		if(getHistory_id == 0)
								      		{
								      			X_HR_History history = new X_HR_History(Env.getCtx(),0,trx.getTrxName());
								      			history.setAD_Org_ID(AD_Org_ID);
								      			history.setHR_Employee_ID(HR_Employee_ID);
								      			history.setServiceDate(startDate);
								      			history.setLeaveTaken(durationValue);
								      			history.setLeaveType(LeaveType);
								      			history.setValue(value);
								      			history.setType("V");
								      			history.setProcessed(false);
								      			history.setProcessing(false);
								      			history.setDescription(remark);
								      			history.save();
											
								      			msgLeaveType = history.getLeaveType();
								      			HR_Attribute_ID = history.getHR_History_ID();
								      		}
								      		else
								      		{
								      			Boolean is_leaveupdate = false;
								      			Boolean is_historyupdate = false;
											
									      		HR_Attribute_ID = getHistory_id;
									      		X_HR_History history = new X_HR_History(Env.getCtx(),getHistory_id,trx.getTrxName());
									      		BigDecimal EditLeave = history.getLeaveTaken();
									      		history.setProcessed(false);
									      		history.setServiceDate(startDate);
									      		history.setLeaveTaken(durationValue);
									      		history.setLeaveType(LeaveType);
									      		history.setDescription(remark);
											
											
									      		String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
											
									      		int HR_Leave_ID = DB.getSQLValue(get_TrxName(), sql,history.getHR_Employee_ID());
									      		if(HR_Leave_ID > 0)//means leave record found
									      		{
									      			X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,trx.getTrxName());
									      			
									      			leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().subtract(EditLeave));
												
									      			is_leaveupdate = leave.save();
									      			if(!is_leaveupdate){
									      				isCommit=false;
									      			}
									      		}
									      		if (is_leaveupdate==true)
									      		{
									      			is_historyupdate = history.save();
									      			if(!is_historyupdate){
									      				isCommit=false;
									      			}
									      		}
									      		msgLeaveType = history.getLeaveType();
											}
										//orgField.setReadWrite(true);
										EmpField.setDisabled(true);
										/*
										 * blocked for avoiding error T20
										HRHistoryProcessing1 process1 = new HRHistoryProcessing1();
										System.out.println(HR_Attribute_ID);
										String mag = process1.prepare1(HR_Attribute_ID,trx);
										
										if(mag.compareTo("1") == 0 && isCommit)
										{
											if(LeaveType.equals("ALL") || LeaveType.equals("CLL") || LeaveType.equals("ULL"))
											{
												k=1;
											}
											else
											{
											k = Update_Leave(HR_Employee_ID,startDate,LeaveType);
											}
											if(k != 0)
											{
												confirmPanel.setEnabled("Ok", false);
												info =  "Leave Created For Employee Attendance ID "+k;
											}
											else
											{
												isCommit = false;
												info1 = info1 + " Leave is not processed";
											}
										}
										else if(mag.compareTo("01") == 0)
										{
											isCommit = false;
											FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for "+msgLeaveType);
											//trx.rollback();
//											trx.rollback();
//											trx.close();
//											if(trx!=null)
//												trx = null;
											info1 = info1 + " Not enough leave left for " +msgLeaveType;
											//return;
										}
										else
										{
											isCommit = false;
											FDialog.info(m_WindowNo, form, "Message ","Leave is not processed");
//											trx.rollback();
//											trx.close();
//											if(trx!=null)
//												trx = null;
											//return;
											info1 = info1 + " Leave is not processed";
										}
										//trx.commit();
									} catch (Exception e) {
											// TODO Auto-generated catch block
											e.printStackTrace();
											//FDialog.error(m_WindowNo, form, "Rollbacked", e.getMessage());

											//trx.rollback();
											k =0;
									}
//									finally
//									{
//										trx.close();	
//									}
									}
								}
							}
					if(isCommit)
					{
						trx.commit();
						trx.close();
						if(trx != null)
							trx = null;
						
						FDialog.info(m_WindowNo, form, "Message",info);
						SessionManager.getAppDesktop().closeActiveWindow();
					}
					else
					{
						trx.rollback();
						trx.close();
						if(trx!=null)
							trx = null;
						
						FDialog.info(m_WindowNo, form, "Message","Rollbacked " + info1);
						
						
					}
			
		

					}
			}
				catch(Exception e)
				{
					try{
					trx.rollback();
					trx.close();
					if(trx!=null)
						trx = null;
					
					FDialog.info(m_WindowNo, form, "Message","Leave Not processed");
					}
					catch(Exception e1)
					{
						
					}
				
				}
			}*/
			
//		if(k != 0)
//		{
//				FDialog.info(m_WindowNo, form, "Message","Leave Created For Employee Attendance ID "+k);
//				SessionManager.getAppDesktop().closeActiveWindow();
//
//							
//		}

		
		
		
	}

	




	private BigDecimal LeaveCount(String leaveType) {
		// TODO Auto-generated method stub
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		sql = new StringBuffer("");
		sql.append("" +
				" Select sum(totalleavetaken)"+
				" from hr_leave"+
				" where HR_Employee_ID=" +HR_Employee_ID+
				" and leavetype like" +leaveType
				);
		System.out.println(sql);
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			return rs.getBigDecimal(1);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		return Env.ZERO;
	}




	private int Update_Leave(int HR_Employee_ID, Timestamp startDate, String LeaveType) throws SQLException {
		// TODO Auto-generated method stub
		
		StringBuffer sql = new StringBuffer("");
		//Trx trx = null;
		//trx = Trx.get(get_TrxName(), true);
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		ResultSet rs1=null;
		ResultSet rs2=null;
		ResultSet rs3=null;
		ResultSet rs4=null;
		Integer HR_Period_ID = 0;
		Timestamp startdate = null;
		Timestamp enddate = null;
		//Integer HR_Employee_ID = 0;
		//Integer AD_Org_ID = 0;
		BigDecimal present = Env.ZERO;
		//BigDecimal a = new BigDecimal(1);
		boolean active = true;
		PreparedStatement sql1;
		int HR_Attendance_ID = 0;

		
		if(HR_Employee_ID > 0)
		{
			sql = new StringBuffer("");
			sql.append("SELECT hr_period_id,startdate,enddate from hr_period where cast('"+startDate+"' as date) between cast(startdate as date) and cast(enddate as date) and PeriodNo<=12 ");
			System.out.println(sql);
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs1 = pstmt.executeQuery();
			
			
			if(rs1.next())
			{
				HR_Period_ID = rs1.getInt(1);
				startdate = rs1.getTimestamp(2);
				enddate = rs1.getTimestamp(3);
			}
			rs1.close();
			pstmt.close();
			
			
			if(HR_Period_ID > 0)
			{
			String sqld = ("SELECT HR_Attendance_ID FROM HR_Attendance WHERE HR_EMPLOYEE_ID = '"+HR_Employee_ID+"'"
						+ " AND HR_PERIOD_ID = '"+HR_Period_ID+"'"
						);
			System.out.println(sqld);
			pstmt = DB.prepareStatement(sqld.toString(), trx.getTrxName());
			rs2 = pstmt.executeQuery();
			if(rs2.next())
			{
				HR_Attendance_ID = rs2.getInt(1);
				System.out.println("HR_Attendance_ID " +HR_Attendance_ID);
				
			}
			pstmt.close();
			rs2.close();

				
				
			if(HR_Attribute_ID != 0)
			{
				X_HR_History HRHistory = new X_HR_History(Env.getCtx(),HR_Attribute_ID,trx.getTrxName());
				present = HRHistory.getLeaveTaken();
				String LType = HRHistory.getLeaveType();
			}
			else
				present = dleave;
			
			if(HR_Attendance_ID > 0)
			{
				X_HR_Attendance HRAttendance = new X_HR_Attendance(Env.getCtx(),HR_Attendance_ID,trx.getTrxName());
				System.out.println("object created");
				
				if(LeaveType.contains("CLV"))
				{
					if(editleave==false)
						///if(HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO)==0 && HRAttendance.getPresent().compareTo(Env.ZERO)==1) return 0;
						///else 
						HRAttendance.setCasualLeave((HRAttendance.getCasualLeave()).add(present));
					else
						HRAttendance.setCasualLeave((HRAttendance.getCasualLeave()).subtract(present));
				}
				else if(LeaveType.contains("MLV"))
				{
					if(editleave==false)
						///if(HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO)==0 && HRAttendance.getPresent().compareTo(Env.ZERO)==1) return 0;
						///else 
						HRAttendance.setMedicalLeave((HRAttendance.getMedicalLeave()).add(present));
					else
						HRAttendance.setMedicalLeave((HRAttendance.getMedicalLeave()).subtract(present));
				}
				else if(LeaveType.contains("ALV"))
				{
					if(editleave==false)
						//if added by shyamal:when attendance is same to period days the try to take leave and update attendance then escape
						///if(HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO)==0 && HRAttendance.getPresent().compareTo(Env.ZERO)==1) return 0;
						///else 
						HRAttendance.setAnnualLeave((HRAttendance.getAnnualLeave()).add(present));
					else
						HRAttendance.setAnnualLeave((HRAttendance.getAnnualLeave()).subtract(present));
				}
				
				else if(LeaveType.contains("Unauthorized Absent"))
				{
					if(editleave==false)
						HRAttendance.setUnauthorizedAbsent((HRAttendance.getUnauthorizedAbsent()).add(present));
					else
						HRAttendance.setUnauthorizedAbsent((HRAttendance.getUnauthorizedAbsent()).subtract(present));
				}
				else if(LeaveType.contains("OLP"))
				{
					if(editleave==false)
						///if(HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO)==0 && HRAttendance.getPresent().compareTo(Env.ZERO)==1) return 0;
						///else 
						HRAttendance.setOtherLeave1((HRAttendance.getOtherLeave1()).add(present));
					else
						HRAttendance.setOtherLeave1((HRAttendance.getOtherLeave1()).subtract(present));
				}
				//else if(LeaveType.contains("Weekly Holiday"))
					//HRAttendance.setWeeklyHoliday(present);
				else if(LeaveType.contains("OLU"))
				{
					if(editleave==false)
						///if(HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO)==0 && HRAttendance.getPresent().compareTo(Env.ZERO)==1) return 0;
						///else 
						HRAttendance.setOtherLeave2((HRAttendance.getOtherLeave2()).add(present));
					else
						HRAttendance.setOtherLeave2((HRAttendance.getOtherLeave2()).subtract(present));
				}
				//else if(LeaveType.contains("Festival Holiday"))
					//HRAttendance.setFestivalHoliday(present);
				else if(LeaveType.contains("MAL"))
				{
					if(editleave==false)
						///if(HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO)==0 && HRAttendance.getPresent().compareTo(Env.ZERO)==1) return 0;
						///else 
						HRAttendance.setMaternityLeave((HRAttendance.getMaternityLeave()).add(present));
					else
						HRAttendance.setMaternityLeave((HRAttendance.getMaternityLeave()).subtract(present));
				}
			//added by shyamal: when any leave is entered then increase leave and decrease UnauthAbsent (if unAuth>0)	
				
				if((!LeaveType.equals("ALL") && !LeaveType.equals("CLL") && !LeaveType.equals("ULL")))
				{
					BigDecimal remUnAuthAbsent=Env.ZERO;
					if(!editleave && HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO)==1 )
					{
						remUnAuthAbsent=HRAttendance.getUnauthorizedAbsent().subtract(present);
					}
					else
					{
						remUnAuthAbsent=HRAttendance.getUnauthorizedAbsent().add(present);
					}
					if(remUnAuthAbsent.compareTo(Env.ZERO)==-1)
					{
						HRAttendance.setUnauthorizedAbsent(Env.ZERO);
					}
					else
					{
						HRAttendance.setUnauthorizedAbsent(remUnAuthAbsent);
					}
				}
				
				
				Boolean is_Save=HRAttendance.save();
				if(is_Save==false)
					throw new AdempiereException("Data Not Updated in HR_Attendance For employee" +rs.getInt(1));
				else
					//FDialog.info(m_WindowNo, form, "Message ","Leave updated For Employee Attendance ID "+HRAttendance.getHR_Attendance_ID());
					return HRAttendance.getHR_Attendance_ID();
				
			}
			else
			{
				System.out.println("----------Attendance Processing----------");
				X_HR_Attendance HRAttendance = new X_HR_Attendance(Env.getCtx(),0,trx.getTrxName());
			
				HRAttendance.setAD_Org_ID(AD_Org_ID);
				HRAttendance.setIsActive(active);
				HRAttendance.setHR_Period_ID(HR_Period_ID);
				HRAttendance.setHR_Employee_ID(HR_Employee_ID);
				HRAttendance.setValue(value);
				HRAttendance.setProcessing(false);
				if(LeaveType.contains("CLV"))
				{
					if(editleave==false)
						HRAttendance.setCasualLeave((HRAttendance.getCasualLeave()).add(present));
					else
						HRAttendance.setCasualLeave((HRAttendance.getCasualLeave()).subtract(present));
				}
				else if(LeaveType.contains("MLV"))
				{
					if(editleave==false)
						HRAttendance.setMedicalLeave((HRAttendance.getMedicalLeave()).add(present));
					else
						HRAttendance.setMedicalLeave((HRAttendance.getMedicalLeave()).subtract(present));
				}
				else if(LeaveType.contains("ALV"))
				{
					if(editleave==false)
						HRAttendance.setAnnualLeave((HRAttendance.getAnnualLeave()).add(present));
					else
						HRAttendance.setAnnualLeave((HRAttendance.getAnnualLeave()).subtract(present));
				}
				
				else if(LeaveType.contains("Unauthorized Absent"))
				{
					if(editleave==false)
						HRAttendance.setUnauthorizedAbsent((HRAttendance.getUnauthorizedAbsent()).add(present));
					else
						HRAttendance.setUnauthorizedAbsent((HRAttendance.getUnauthorizedAbsent()).subtract(present));
				}
				else if(LeaveType.contains("OLP"))
				{
					if(editleave==false)
						HRAttendance.setOtherLeave1((HRAttendance.getOtherLeave1()).add(present));
					else
						HRAttendance.setOtherLeave1((HRAttendance.getOtherLeave1()).subtract(present));
				}
				//else if(LeaveType.contains("Weekly Holiday"))
					//HRAttendance.setWeeklyHoliday(present);
				else if(LeaveType.contains("OLU"))
				{
					if(editleave==false)
						HRAttendance.setOtherLeave2((HRAttendance.getOtherLeave2()).add(present));
					else
						HRAttendance.setOtherLeave2((HRAttendance.getOtherLeave2()).subtract(present));
				}
				//else if(LeaveType.contains("Festival Holiday"))
					//HRAttendance.setFestivalHoliday(present);
				else if(LeaveType.contains("MAL"))
				{
					if(editleave==false)
						HRAttendance.setMaternityLeave((HRAttendance.getMaternityLeave()).add(present));
					else
						HRAttendance.setMaternityLeave((HRAttendance.getMaternityLeave()).subtract(present));
				}
				
				Boolean is_Save=HRAttendance.save();
				
				if(is_Save==false)
					throw new AdempiereException("Data not inserted in HR_Attendance For employee" +rs.getInt(1));
				else
					//FDialog.info(m_WindowNo, form, "Message","Leave Created For Employee Attendance ID "+HRAttendance.getHR_Attendance_ID());
					return HRAttendance.getHR_Attendance_ID();

			}
			}
			else
			{
				FDialog.error(m_WindowNo, form, "Warning", "No Payroll Period Is Defined");
				
			}

		}
		return 0;
		
		
	}







	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx



	public String get_TrxName() {
		// TODO Auto-generated method stub
		return m_trxName;
	}




	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		//BigDecimal leave = ;
		//Date days;
		Date Days;
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		//Object b=e.
		System.out.println("name::"+name);
		if (value == null)
		{
			HR_Employee_ID=0;
		}
		
			
		if(((String)name).equals("AD_Org_ID"))
		{
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
					//productRow.getChildren().clear();
					//addEmpList(AD_Org_ID);
					confirmPanel.setEnabled("Ok", true);
				}
				else
				{
					AD_Org_ID=0;
				}

		}	
		else if(((String)name).equals("Number"))
		{
			BigDecimal leave = (BigDecimal) value;
			System.out.println("leave: " +leave);
			cmd_selection("Number");

				

		}
		else if(((String)name).equals("Date"))
		{
			Days = (Date) value;
			System.out.println("Date: " +Days);
			cmd_selection1("Date");
		}
		
		else if(((String)name).equals("HR_Employee_ID"))
		{
			if(value != null)
			{
			HR_Employee_ID = (Integer) value;
			
			if(HR_Employee_ID != 0)
			{
				//HR_Employee_ID = empid;
				getinfo(HR_Employee_ID);
				addLeaveList(HR_Employee_ID);
			}
			}
			else
			{
				org.setValue("");
				ID.setValue("");
				dept.setValue("");
				DOJ.setValue("");
				desig.setValue("");
				grpSelectProd.setVisible(false);
				
			}
			
		}
		else if(((String)name).equals("leavedate"))
		{
			Days = (Date) value;
			System.out.println("Date: " +Days);
			editleaveinfo(HR_Employee_ID,Days);
			
		}
		
		

		
	}
	
	private void editleaveinfo(Integer empid,Date leavedate) {
		
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String LeaveType = null;
		Boolean Isexist = false;
		
		sql = new StringBuffer("");
		sql.append(" select servicedate,leavetaken,servicedate + (cast(leavetaken as int)-1) as enddate,leavetype,description,hr_history_id from hr_history "+
				   " where '"+leavedate+"' between servicedate and servicedate + (cast(leavetaken as int)-1)"+
				   " and HR_EMPLOYEE_ID = '"+HR_Employee_ID+"' order by leavetype");
		System.out.println("editleaveinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next())
			{
				Isexist = true;
				
				
				eservice_date = rs.getTimestamp(1);
				leave_taken = rs.getBigDecimal(2);
				eend_date = rs.getTimestamp(3);
				
				
				
				for(int i = 0;i<saveLeaveList.size();i++)
				{
					Vector productLine=(Vector)saveLeaveList.get(i);
					LeaveType = ((String)productLine.get(0));

					
					if(LeaveType.contains("Casual Leave"))
					{
						LeaveType = "CLV";
					}
					else if(LeaveType.contains("Medical Leave"))
					{
						LeaveType = "MLV";
					}
					else if(LeaveType.contains("Annual Leave"))
					{
						LeaveType = "ALV";
					}
					else if(LeaveType.contains("Other Leave (Paid)"))
					{
						LeaveType = "OLP";
					}
					else if(LeaveType.contains("Other Leave (Unpaid)"))
					{
						LeaveType = "OLU";
					}
					else if(LeaveType.contains("Maternity Leave"))
					{
						LeaveType = "MAL";
					}
					else if(LeaveType.contains("Casual Late Leave"))
					{
						LeaveType = "CLL";
					}
					else if(LeaveType.contains("Annual Late Leave"))
					{
						LeaveType = "ALL";
					}
					else if(LeaveType.contains("Unpaid Late Leave"))
					{
						LeaveType = "ULL";
					}
					
					
					
					
					if((LeaveType).matches(rs.getString(4)))
					{
						getHistory_id = rs.getInt(6);
						
						((WDateEditor)productLine.get(1)).setReadWrite(false);
						((WNumberEditor)productLine.get(2)).setReadWrite(false);
						//((WDateEditor)productLine.get(3)).setReadWrite(true);
						((Textbox) productLine.get(4)).setReadonly(true);
						((Checkbox)m_selectionList.get(i)).setVisible(true);
						((Checkbox)deleteList.get(i)).setVisible(true);
						
						((WDateEditor)productLine.get(1)).setValue(rs.getTimestamp(1));
						((WNumberEditor)productLine.get(2)).setValue(rs.getBigDecimal(2));
						((WDateEditor)productLine.get(3)).setValue(rs.getTimestamp(3));
						((Textbox) productLine.get(4)).setValue(rs.getString(5));
						((Checkbox)m_selectionList.get(i)).setSelected(true);
						
					}
				/*	else
					{
						((WDateEditor)productLine.get(1)).setReadWrite(false);
						((WNumberEditor)productLine.get(2)).setReadWrite(false);
						//((WDateEditor)productLine.get(3)).setReadWrite(false);
						((Textbox) productLine.get(4)).setReadonly(true);
						((Checkbox)m_selectionList.get(i)).setVisible(false);
						
						((WDateEditor)productLine.get(1)).setValue(null);
						((WNumberEditor)productLine.get(2)).setValue(null);
						((WDateEditor)productLine.get(3)).setValue(null);
						((Textbox) productLine.get(4)).setValue(null);
						((Checkbox)m_selectionList.get(i)).setVisible(false);
						((Checkbox)deleteList.get(i)).setVisible(false);
						
						
						
						
					}*/
					
					
				}
				
			}
			
			if(Isexist == false)
			{
				for(int i = 0;i<saveLeaveList.size();i++)
				{
					Vector productLine=(Vector)saveLeaveList.get(i);
					
					
					((WDateEditor)productLine.get(1)).setReadWrite(false);
					((WNumberEditor)productLine.get(2)).setReadWrite(false);
					((WDateEditor)productLine.get(3)).setReadWrite(false);
					((Textbox) productLine.get(4)).setReadonly(true);
					((Checkbox)m_selectionList.get(i)).setVisible(false);
					
					
					((WDateEditor)productLine.get(1)).setValue(null);
					((WNumberEditor)productLine.get(2)).setValue(null);
					((WDateEditor)productLine.get(3)).setValue(null);
					((Textbox) productLine.get(4)).setValue(null);
					((Checkbox)m_selectionList.get(i)).setSelected(false);
						
					
					
				}
				FDialog.error(m_WindowNo, form, "Warning", "No Leave Found");
				return;
			}
			
			
			
			
			
		}catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
		
	}
	
	
	

	private void getinfo(Integer empid) {
		// TODO Auto-generated method stub
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		sql = new StringBuffer("");
		
		sql.append("Select" +
				" dept.name as dept,org.name as org,emp.startdate as doj," +
				" job.name as desig,emp.value as id,emp.ad_org_id"+
				" from" +
				" hr_employee as emp"+
				" left join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)" +
				" left join ad_org as org on (org.ad_org_id = emp.ad_org_id)" +
				" left join hr_job as job on (job.hr_job_id = emp.hr_job_id)" +
				" where" +
				" emp.hr_employee_id = " +empid +
				" and emp.isactive = 'Y'");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next())
			{
				org.setValue(rs.getString(2));
				dept.setValue(rs.getString(1));
				DOJ.setValue(rs.getTimestamp(3));
				desig.setValue(rs.getString(4));
				ID.setValue(rs.getString(5));
				DateOfJ = rs.getTimestamp(3);
				AD_Org_ID = rs.getInt(6);
				cb.setVisible(true);
			}
			else
			{
				FDialog.error(m_WindowNo, form, "Warning", "No Employee Found");
				return;
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}




	private void cmd_selection1(Object source) {
		// TODO Auto-generated method stub
		Boolean isdelete = false;
		if(source == cb)
		{
			boolean selected1 = isSelectionSelected(source);
			System.out.println("cb");
			if(selected1== true)
			{
				editleave = true;
				leavedate.setReadWrite(true);
				for(int i = 0;i<saveLeaveList.size();i++)
				{
					Vector productLine=(Vector)saveLeaveList.get(i);
					((WDateEditor)productLine.get(1)).setReadWrite(false);
					((WNumberEditor)productLine.get(2)).setReadWrite(false);
					//((WDateEditor)productLine.get(3)).setReadWrite(false);
					((Textbox) productLine.get(4)).setReadonly(true);
					((Checkbox)m_selectionList.get(i)).setVisible(false);
					
					
					((WDateEditor)productLine.get(1)).setValue(null);
					((WNumberEditor)productLine.get(2)).setValue(null);
					((WDateEditor)productLine.get(3)).setValue(null);
					((Textbox) productLine.get(4)).setValue(null);
					((Checkbox)m_selectionList.get(i)).setSelected(false);
					
				}
				return;
			}
			if(selected1== false)
			{
				editleave = false;
				
				leavedate.setReadWrite(false);
				leavedate.setValue(null);
				for(int i = 0;i<saveLeaveList.size();i++)
				{
					Vector productLine=(Vector)saveLeaveList.get(i);
					
					
					((WDateEditor)productLine.get(1)).setReadWrite(true);
					((WNumberEditor)productLine.get(2)).setReadWrite(true);
					//((WDateEditor)productLine.get(3)).setReadWrite(true);
					((Textbox) productLine.get(4)).setReadonly(false);
					((Checkbox)m_selectionList.get(i)).setVisible(true);
					((Checkbox)deleteList.get(i)).setVisible(false);
					
					
					((WDateEditor)productLine.get(1)).setValue(null);
					((WNumberEditor)productLine.get(2)).setValue(null);
					((WDateEditor)productLine.get(3)).setValue(null);
					((Textbox) productLine.get(4)).setValue(null);
					((Checkbox)m_selectionList.get(i)).setSelected(false);
					((Checkbox)deleteList.get(i)).setSelected(false);
						
					
					
				}
				return;
			}
			
		}
		
		boolean isDeleteCb=false;
		for (int i = 0; i < deleteList.size(); i++)
		{
			
			
				source = deleteList.get(i);
				boolean selected1 = isSelectionSelected(source);
				
				if(selected1 == true)
				{
					isDeleteCb=true;
				}
		}
		
		if(isDeleteCb == true)
		{
				
		try{
				Boolean leaveDelete = true;
				trx = Trx.get(Trx.createTrxName("WHRHistoryDelete"), true);
				System.out.println("WHRHistory.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());		      	
				trx.start();
				if(trx.isActive())
				{
					for (int i = 0; i < deleteList.size(); i++)
					{
							
							
						source = deleteList.get(i);
						
						
						int loc=i;
						
						boolean selected1 = isSelectionSelected(source);
				
						if(selected1 == true)
						{
							isdelete = true;
							
							try {
								FDialog.ask(m_WindowNo, form,"", " Do you want to delete ?", new Callback<Boolean>() {
									
									@Override
									public void onCallback(Boolean result) 
									{
										Boolean leaveDelete = true;
											if(result)
											{
	
												
												Vector productLine=(Vector)saveLeaveList.get(loc);
												String LeaveType = ((String)productLine.get(0));
												int HR_history_ID = 0;
												Date mindate = null;
												Date maxdate = null;
	
										
												if(LeaveType.contains("Casual Leave"))
												{
													LeaveType = "CLV";
												}
												else if(LeaveType.contains("Medical Leave"))
												{
													LeaveType = "MLV";
												}
												else if(LeaveType.contains("Annual Leave"))
												{
													LeaveType = "ALV";
												}
												else if(LeaveType.contains("Other Leave (Paid)"))
												{
													LeaveType = "OLP";
												}
												else if(LeaveType.contains("Other Leave (Unpaid)"))
												{
													LeaveType = "OLU";
												}
												else if(LeaveType.contains("Maternity Leave"))
												{
													LeaveType = "MAL";
												}
												else if(LeaveType.contains("Casual Late Leave"))
												{
													LeaveType = "CLL";
												}
												else if(LeaveType.contains("Annual Late Leave"))
												{
													LeaveType = "ALL";
												}
												else if(LeaveType.contains("Unpaid Late Leave"))
												{
													LeaveType = "ULL";
												}
										
										//String LeaveType = ((String)productLine.get(0));
										
												Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
												BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
										
										
												String sqld = (" select  hr_history_ID,servicedate,servicedate + (cast(leavetaken as int)-1) as enddate,leavetype" +
													" from hr_history WHERE HR_EMPLOYEE_ID = '"+HR_Employee_ID+"'"
												+ " AND '"+startDate+"' between servicedate and servicedate + leavetaken and processed = 'Y'"
												);
												System.out.println(sqld);
												PreparedStatement pstmt = DB.prepareStatement(sqld.toString(), trx.getTrxName());
												try
												{
													ResultSet rs2 = pstmt.executeQuery();
											
													while(rs2.next())
													{
														HR_history_ID = rs2.getInt(1);
														//HR_Attribute_ID = HR_history_ID;
														mindate = rs2.getDate(2);
														maxdate = rs2.getDate(3);
													}
											
													rs2.close();
													pstmt.close();
												}
												catch (Exception e) {
											
												}
										
												X_HR_History history = new X_HR_History(Env.getCtx(),HR_history_ID,trx.getTrxName());
												dleave = history.getLeaveTaken();
												
												
												if(!history.getServiceDate().equals(startDate) || !history.getLeaveTaken().equals(durationValue))
												{
													/**
													 * Rifat Adde for Trx Handaling
													 */
													trx.rollback();
													trx.close();
													if(trx!=null)
														trx = null;
													//end Rifat
													FDialog.error(m_WindowNo, form, "Message", "Deleted leave is not editable");
													return;
													
												}
												
												
												String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
										
												int HR_Leave_ID = DB.getSQLValue(trx.getTrxName(), sql,history.getHR_Employee_ID());
												if(HR_Leave_ID > 0)//means leave record found
												{
													X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,trx.getTrxName());
							      			
													
													///leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().subtract(history.getLeaveTaken()));
													//add by shyamal
													BigDecimal remLv=leave.getTotalLeaveTaken().subtract(history.getLeaveTaken());
							      			
													if(remLv.compareTo(Env.ZERO)==1)
													{
														leave.setTotalLeaveTaken(remLv);
													}
													else 
													{
														leave.setTotalLeaveTaken(Env.ZERO);
													}
													//end shyamal
										
													leaveDelete = leave.save();
							      			
												}
											
												if(!LeaveType.equals("CLV") || !LeaveType.equals("ALL") || !LeaveType.equals("ULL"))  /// if added by shyamal
												{
												if(leaveDelete==true)
												{
													int k=0;
													int j = 0;
													leaveDelete=history.delete(true, trx.getTrxName());
													String sql1 = "Delete from hr_hoswsummery where cast(minentry as date) = '"+mindate+"'" +
															 " and cast(maxentry  as date) = '"+maxdate+"' and late = '"+LeaveType+"' ";
													System.out.println(sql1);
													try{
														k = DB.executeUpdate(sql1, trx.getTrxName());
														
														j = Update_Leave(HR_Employee_ID,startDate,LeaveType);
														
													}catch (SQLException e1) {
								                		// TODO Auto-generated catch block
								                		e1.printStackTrace();
													}
													
													
													if(k==-1 || j <= 0)
													{
														leaveDelete = false;
													
													}
												
												
												}
											}
												
											
											}else
											{
												/**
												 * Rifat Adde for Trx Handaling
												 */
												trx.rollback();
												trx.close();
												if(trx!=null)
													trx = null;
												//end Rifat
												((Checkbox)deleteList.get(loc)).setSelected(false);
												return;
												
											}
											
											if(leaveDelete)
											{
												trx.commit();
												trx.close();
												if(trx!=null)
													trx = null;
												FDialog.error(m_WindowNo, form, "Message", "Leave deleted successfully");
												SessionManager.getAppDesktop().closeActiveWindow();
												return;
												
											}
											else
											{
												trx.rollback();
												trx.close();
												if(trx!=null)
													trx = null;
												FDialog.error(m_WindowNo, form, "Message", "Leave not deleted");
												return;
											}
									}
								});
							} catch (Exception e) {
								// TODO: handle exception
							}
							
				/*		boolean ask=FDialog.ask(m_WindowNo, form," Do you want to delete ?");
						if(ask)
						{
							
							Vector productLine=(Vector)saveLeaveList.get(i);
							String LeaveType = ((String)productLine.get(0));
							int HR_history_ID = 0;
							Date mindate = null;
							Date maxdate = null;
	
					
							if(LeaveType.contains("Casual Leave"))
							{
								LeaveType = "CLV";
							}
							else if(LeaveType.contains("Medical Leave"))
							{
								LeaveType = "MLV";
							}
							else if(LeaveType.contains("Annual Leave"))
							{
								LeaveType = "ALV";
							}
							else if(LeaveType.contains("Other Leave (Paid)"))
							{
								LeaveType = "OLP";
							}
							else if(LeaveType.contains("Other Leave (Unpaid)"))
							{
								LeaveType = "OLU";
							}
							else if(LeaveType.contains("Maternity Leave"))
							{
								LeaveType = "MAL";
							}
							else if(LeaveType.contains("Casual Late Leave"))
							{
								LeaveType = "CLL";
							}
							else if(LeaveType.contains("Annual Late Leave"))
							{
								LeaveType = "ALL";
							}
							else if(LeaveType.contains("Unpaid Late Leave"))
							{
								LeaveType = "ULL";
							}
					
					//String LeaveType = ((String)productLine.get(0));
					
							Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
							BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
					
					
							String sqld = (" select  hr_history_ID,servicedate,servicedate + (cast(leavetaken as int)-1) as enddate,leavetype" +
								" from hr_history WHERE HR_EMPLOYEE_ID = '"+HR_Employee_ID+"'"
							+ " AND '"+startDate+"' between servicedate and servicedate + leavetaken and processed = 'Y'"
							);
							System.out.println(sqld);
							PreparedStatement pstmt = DB.prepareStatement(sqld.toString(), trx.getTrxName());
							try
							{
								ResultSet rs2 = pstmt.executeQuery();
						
								while(rs2.next())
								{
									HR_history_ID = rs2.getInt(1);
									//HR_Attribute_ID = HR_history_ID;
									mindate = rs2.getDate(2);
									maxdate = rs2.getDate(3);
								}
						
								rs2.close();
								pstmt.close();
							}
							catch (Exception e) {
						
							}
					
							X_HR_History history = new X_HR_History(Env.getCtx(),HR_history_ID,trx.getTrxName());
							dleave = history.getLeaveTaken();
							
							
							if(!history.getServiceDate().equals(startDate) || !history.getLeaveTaken().equals(durationValue))
							{
								/**
								 * Rifat Adde for Trx Handaling
								 
								trx.rollback();
								trx.close();
								if(trx!=null)
									trx = null;
								//end Rifat
								FDialog.error(m_WindowNo, form, "Message", "Deleted leave is not editable");
								return;
								
							}
							
							
							String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
					
							int HR_Leave_ID = DB.getSQLValue(trx.getTrxName(), sql,history.getHR_Employee_ID());
							if(HR_Leave_ID > 0)//means leave record found
							{
								X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,trx.getTrxName());
		      			
								
								///leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().subtract(history.getLeaveTaken()));
								//add by shyamal
								BigDecimal remLv=leave.getTotalLeaveTaken().subtract(history.getLeaveTaken());
		      			
								if(remLv.compareTo(Env.ZERO)==1)
								{
									leave.setTotalLeaveTaken(remLv);
								}
								else 
								{
									leave.setTotalLeaveTaken(Env.ZERO);
								}
								//end shyamal
					
								leaveDelete = leave.save();
		      			
							}
						
							if(!LeaveType.equals("CLV") || !LeaveType.equals("ALL") || !LeaveType.equals("ULL"))  /// if added by shyamal
							{
							if(leaveDelete==true)
							{
								int k=0;
								int j = 0;
								leaveDelete=history.delete(true, trx.getTrxName());
								String sql1 = "Delete from hr_hoswsummery where cast(minentry as date) = '"+mindate+"'" +
										 " and cast(maxentry  as date) = '"+maxdate+"' and late = '"+LeaveType+"' ";
								System.out.println(sql1);
								try{
									k = DB.executeUpdate(sql1, trx.getTrxName());
									
									j = Update_Leave(HR_Employee_ID,startDate,LeaveType);
									
								}catch (SQLException e1) {
			                		// TODO Auto-generated catch block
			                		e1.printStackTrace();
								}
								
								
								if(k==-1 || j <= 0)
								{
									leaveDelete = false;
								
								}
							
							
							}
						}
							
						}
						else
						{
							/**
							 * Rifat Adde for Trx Handaling
							 
							trx.rollback();
							trx.close();
							if(trx!=null)
								trx = null;
							//end Rifat
							((Checkbox)deleteList.get(i)).setSelected(false);
							return;
							
						}*/
	
					
	
			
		      		}
						
				}
			/*if(leaveDelete)
				{
					trx.commit();
					trx.close();
					if(trx!=null)
						trx = null;
					FDialog.error(m_WindowNo, form, "Message", "Leave deleted successfully");
					SessionManager.getAppDesktop().closeActiveWindow();
					return;
					
				}
				else
				{
					trx.rollback();
					trx.close();
					if(trx!=null)
						trx = null;
					FDialog.error(m_WindowNo, form, "Message", "Leave not deleted");
					return;
				}*/	
			}
		}
		catch(Exception e)
		{
			try
			{
				trx.rollback();
				trx.close();
				if(trx!=null)
					trx = null;
			}
			catch(Exception e1)
			{
					
			}
				
		}
		}
				//if(isdelete == false)
					//return;
	
		
		
		//if(isdelete == false)
			//return;
		
		
		//object source1;
		//m_selectionList.clear();
		enddateList.clear();
		Label status = new Label();
		StringBuffer sql = new StringBuffer("");
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		boolean isperiod = false;
		boolean processedperiod = false;
		BigDecimal a = new BigDecimal(.5);	
		Timestamp  EndDate = null;
		ResultSet rs1=null;
		PreparedStatement pstmt1=null;
		ResultSet rs2=null;
		PreparedStatement pstmt2=null;
		
		
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			//if (source == m_selectionList.get(i))
			//{
				
				source = m_selectionList.get(i);

				//System.out.println(source);
				boolean selected1 = isSelectionSelected(source);	
				if(selected1 == true)
				{
					if(saveLeaveList != null && saveLeaveList.size() >0)
					{
						
							Vector productLine=(Vector)saveLeaveList.get(i);
							
							String LeaveType = ((String)productLine.get(0));
							System.out.println(LeaveType);
							
							
							Timestamp startDate = (Timestamp)(((WDateEditor)productLine.get(1)).getValue());
							BigDecimal durationValue = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
							
							System.out.println("StartDate: " +startDate);
							System.out.println("leavetaken: " +durationValue);
							
						
							
							
							if(durationValue == null)
								durationValue = Env.ZERO;
							//int h = durationValue.compareTo(Env.ZERO);
							
							if(durationValue.compareTo(Env.ZERO)== -1)
							{
								FDialog.error(m_WindowNo, form, "Warning", "LeaveTaken must be greater than zero");
								return;
							}
							
													
							
							BigDecimal k1[] = durationValue.divideAndRemainder(a);
							
							System.out.println("remainder" +k1[1]);
							
							if(k1[1].compareTo(Env.ZERO) == 1)
							{
								FDialog.error(m_WindowNo, form, "Warning", "Enter Integer or multiple of 0.5 for leave days.");
								((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
								return;
								
							}
							
							///////////////////////leave checking//////////////////////
							
							if(LeaveType.contains("Casual Leave"))
							{
								LeaveType = "CLV";
							}
							else if(LeaveType.contains("Medical Leave"))
							{
								LeaveType = "MLV";
							}
							else if(LeaveType.contains("Annual Leave"))
							{
								LeaveType = "ALV";
							}
							else if(LeaveType.contains("Other Leave (Paid)"))
							{
								LeaveType = "OLP";
							}
							else if(LeaveType.contains("Other Leave (Unpaid)"))
							{
								LeaveType = "OLU";
							}
							else if(LeaveType.contains("Maternity Leave"))
							{
								LeaveType = "MAL";
							}
							else if(LeaveType.contains("Casual Late Leave"))
							{
								LeaveType = "CLL";
							}
							else if(LeaveType.contains("Annual Late Leave"))
							{
								LeaveType = "ALL";
							}
							else if(LeaveType.contains("Unpaid Late Leave"))
							{
								LeaveType = "ULL";
							}
							
							
							Date now = new Date();
							int year = now.getYear() + 1900;
				////////////// added by shyamal
							String qryExtn="";
							String qryExtnValue="";
							
							if(LeaveType.equals("CLV") || LeaveType.equals("CLL"))
							{
									qryExtn=" or leavetype in('CLV','CLL')" ;
									qryExtnValue=" or value in('CLV','CLL')" ;
							}
							else if(LeaveType.equals("ALV") || LeaveType.equals("ALL"))
							{
									qryExtn=" or leavetype in('ALV','ALL')" ;
									qryExtnValue=" or value in('ALV','ALL')" ;
							}
							//////////////
							
							//qryExtnValue added by shyamal
							
							String sql1 = "SELECT qty FROM hr_leavetype WHERE Value = '"+LeaveType+"' " +
							qryExtnValue +
								" ";
							int allowedLeave = DB.getSQLValue(get_TrxName(), sql1);
							
							///added by shyamal
							boolean isProbation= isProbation(startDate,HR_Employee_ID);
							if(isProbation)
							{

								String sqlPL = "SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"+HR_Employee_ID+"'"+
								   " and processed = 'Y' and date_part('year',cast(servicedate as date)) =" +year+
								   "";
							BigDecimal TotalLVTakenOnPro = DB.getSQLValueBD(get_TrxName(), sqlPL);
							BigDecimal LAllow=new BigDecimal(4).subtract(TotalLVTakenOnPro);
								allowedLeave=LAllow.intValue();
								if(LAllow.compareTo(Env.ZERO)==-1) LAllow=Env.ZERO;
								if((LAllow.subtract(durationValue).signum() < 0 ) && !LeaveType.equalsIgnoreCase("OLP") && !LeaveType.equalsIgnoreCase("OLU") && !LeaveType.equalsIgnoreCase("ULL") &&  durationValue != null)
								{
									//FDialog
									FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for this category "+LeaveType+ ".AllowedLeave is "+LAllow+" days" + ". Already " +TotalLVTakenOnPro+ " Days taken" );
									//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
									((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
									return;
								}
							}
							//end
							
						///	Date now = new Date();
						///	int year = now.getYear() + 1900;
							
							//"+qryExtn+" ) added by shyamal
							
							sql1 = "SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"+HR_Employee_ID+"'"+
							   " and processed = 'Y' and date_part('year',cast(servicedate as date)) =" +year+
							   " and (leavetype = '"+LeaveType+"' "+qryExtn+" )"+
							   "";
						BigDecimal TotalLeaveTaken = DB.getSQLValueBD(get_TrxName(), sql1);
						if(!LeaveType.equalsIgnoreCase("OLP") && !LeaveType.equalsIgnoreCase("OLU") && !LeaveType.equalsIgnoreCase("ULL") &&  durationValue != null && TotalLeaveTaken!= null && allowedLeave != 0 && allowedLeave > 0)
						{
							if((new BigDecimal(allowedLeave).subtract(TotalLeaveTaken.add(durationValue) ).signum() < 0 ) && !isProbation)
							{
								//FDialog
								FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for this category "+LeaveType+ ".AllowedLeave is "+allowedLeave+" days" + ". Already " +TotalLeaveTaken+ " Days taken" );
								//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
								((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
								return;
							}
							else if((new BigDecimal(allowedLeave).subtract(durationValue).signum() < 0 ) && isProbation)
							{
								//FDialog
								FDialog.info(m_WindowNo, form, "Message ","Not enough leave left for this category "+LeaveType+ ".AllowedLeave is "+allowedLeave+" days" + ". Already " +TotalLeaveTaken+ " Days taken" );
								//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
								((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
								return;
							}
						}
						
						//////////// added by shyamal
						
						if(startDate!=null && (LeaveType.equals("CLL") || LeaveType.equals("ALL") || LeaveType.equals("ULL")))
						{
							long duration=Math.round(durationValue.floatValue());
							long duration1=duration-1;
			                EndDate = new Timestamp(startDate.getTime() + (duration1*60*60*24*1000 ));
			                String name = getDayName(startDate,Locale.US);
			             /*   if(EndDate.getMonth() != startDate.getMonth())
			                {
			                	((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
			                	java.sql.Date  date = new java.sql.Date(EndDate.getTime()); 
			                	((WDateEditor)productLine.get(3)).setValue("");
			                	FDialog.error(m_WindowNo, form, "Warning", "LeaveTaken " +duration+ " days."+"Leave Enddate will be " +date+". Enter The Leave For The Same Payroll Period.");
			                	return;
			                	
			                }*/
			                if(startDate != null && !durationValue.equals(Env.ZERO))
			                {
			                	((WNumberEditor)productLine.get(2)).setValue(durationValue);
             				 ((WDateEditor)productLine.get(1)).setValue(startDate);
             				 ((WDateEditor)productLine.get(3)).setValue(EndDate);
			                }
			                
			               /// lateLeaveEntry(startDate,EndDate,LeaveType,HR_Employee_ID);
			                
			                
							return;
						}
						////////// end shyamal
							
							if(startDate != null && !durationValue.equals(Env.ZERO) )
					        {
								
									long duration=Math.round(durationValue.floatValue());
									long duration1=duration-1;
					                long l = startDate.getTime();
					                EndDate = new Timestamp(startDate.getTime() + (duration1*60*60*24*1000 ));
					                String name = getDayName(startDate,Locale.US);
					                	sql = new StringBuffer("");
					                	sql.append(""+
					                		   " select * from hr_hoswsummery"+
					                		   " where trunc(minentry) between ('"+startDate+"')"+
					                		   " and ('"+EndDate+"')"+
					                		   " and late not like '%LV%'  and late not like '%MAL%' and late not like '%OL%' and work_no = '"+value+"'");
					                
					                	System.out.println(sql);
					                	pstmt1 = DB.prepareStatement(sql.toString(), null);
									
					                	try {
					                		rs1 = pstmt1.executeQuery();
					                		while(rs1.next())
					                		{
					                			if(name.compareTo("Saturday")==0 && editleave == false)
					                			{
					                				FDialog.error(m_WindowNo, form, "Warning", "Employee is present in requested leave date " );
					                				if(editleave == false)
					                				 {
					                					 ((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
					                					 ((WDateEditor)productLine.get(3)).setValue("");
					                				 }
					                				else
					                				{
					                					((WNumberEditor)productLine.get(2)).setValue(leave_taken);
						                				 ((WDateEditor)productLine.get(1)).setValue(eservice_date);
						                				 ((WDateEditor)productLine.get(3)).setValue(eend_date);
					                				}
					                				return;
					                				
					                			}
					                			
					                			
					                			 if(!durationValue.equals(new BigDecimal(.5)))
									                {
					                				 FDialog.error(m_WindowNo, form, "Warning", "Employee is present in requested leave date " );
					                				 if(editleave == false)
					                				 {
					                					 ((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
					                					 ((WDateEditor)productLine.get(3)).setValue("");
					                				 }
					                				 else
						                			 {
					                					 
						                					 ((WNumberEditor)productLine.get(2)).setValue(leave_taken);
							                				 ((WDateEditor)productLine.get(1)).setValue(eservice_date);
							                				 ((WDateEditor)productLine.get(3)).setValue(eend_date);
							                			
						                			 }
					                				 return;
									                }
					                			 else
					                			 {
					                				 sql = new StringBuffer("");
					                				 sql.append("select leavetaken from HR_History WHERE HR_Employee_ID ="+HR_Employee_ID+
					                						 " AND IsActive = 'Y' AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' ) AND trunc(servicedate) = '"+startDate+"'" +
					                						 " AND processed = 'Y' and leavetaken=.5 ");
					                				 System.out.println(sql);
									                 pstmt2 = DB.prepareStatement(sql.toString(), null);
									                 try {
									                		rs2 = pstmt2.executeQuery();
									                		if(rs2.next())
									                		{
									                			FDialog.error(m_WindowNo, form, "Warning", ".5 day leave already entered on requested leave date " );
								                				 ((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
								                				 ((WDateEditor)productLine.get(3)).setValue("");
								                				 return;
									                			
									                		}
									                		rs2.close();
									                		pstmt2.close();
									                 }
									                 catch (SQLException e1) {
									                		// TODO Auto-generated catch block
									                		e1.printStackTrace();
									                 }
									                 
					                				 
					                			 }
											
					                		}
					                		rs1.close();
					                		pstmt1.close();
					                	} catch (SQLException e1) {
					                		// TODO Auto-generated catch block
					                		e1.printStackTrace();
					                	}
					                
					                
					                if(EndDate.getMonth() != startDate.getMonth())
					                {
					                	((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
					                	java.sql.Date      date      = new           java.sql.Date(EndDate.getTime()); 
					                	((WDateEditor)productLine.get(3)).setValue("");
					                	FDialog.error(m_WindowNo, form, "Warning", "LeaveTaken " +duration+ " days."+"Leave Enddate will be " +date+". Enter The Leave For The Same Payroll Period.");
					                	return;
					                	
					                }
					              ///added by shyamal :check employee payroll is processed or not for the period
					                String sqlperiod="SELECT hr_period_id from hr_period where cast('"+startDate+"' as date) between cast(startdate as date) and cast(enddate as date) and PeriodNo<=12 ";
					                int periodID=DB.getSQLValue(null, sqlperiod);
					                
					                
					                sql = new StringBuffer("");
					                
					                ///sql.append("SELECT processed,hr_period_id,name from hr_period where cast('"+startDate+"' as date) between cast(startdate as date) and cast(enddate as date) ");
									sql.append("SELECT processed,hr_process_id,hr_period_id, name from hr_process where ad_org_id=(select ad_org_id from hr_employee where hr_employee_id="+HR_Employee_ID+") and hr_period_id="+periodID+" ");
									//end
									
									System.out.println(sql);
									pstmt = DB.prepareStatement(sql.toString(), null);
									try {
										rs = pstmt.executeQuery();
										if(rs.next())
										{
											if(rs.getString(1).equals("Y"))
											{
												((WDateEditor)productLine.get(1)).setValue("");
												((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
							                	((WDateEditor)productLine.get(3)).setValue("");
												FDialog.error(m_WindowNo, form, "Warning", "Payroll  " +rs.getString(2)+" Is Already Processed");
												return;
											}
											
										}
									/*	else
										{
											((WDateEditor)productLine.get(1)).setValue("");
											((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
						                	((WDateEditor)productLine.get(3)).setValue("");
											FDialog.error(m_WindowNo, form, "Warning", "No Payroll Period Is Defined");
											return;
										}*/
										rs.close();
										pstmt.close();
									} catch (SQLException e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
					                
					                
					                
					                Boolean R = RLeave_Check(LeaveType,startDate,EndDate,durationValue);
					                if(R == false)
					                {
					                	FDialog.error(m_WindowNo, form, "Warning", "Already Leave is entered.");
					                	((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
					                	((WDateEditor)productLine.get(3)).setValue("");
					                	return;
					                }
					                
					        		Vector<Object> line2 = new Vector<Object>();
					        		line2.add(LeaveType);
					        		line2.add(startDate);
					        		line2.add(EndDate);
					                enddateList.add(line2);
					                int k = leavecheck(startDate);
					                int j = nextleavecheck(EndDate);
					                int L=isLeaveExistBWDate(startDate,EndDate); //added by shyamal: when leave exist b/w  leave entry date
					                if(k==1 && j==1 && L==1)
					                {
					                	((WDateEditor)productLine.get(3)).setValue(EndDate);
					                }
					                else
					                {
					                	if(editleave== true)
					                	{
					                		FDialog.error(m_WindowNo, form, "Warning", "Already Is In Leave.");
					                		((WNumberEditor)productLine.get(2)).setValue(leave_taken);
			                				((WDateEditor)productLine.get(1)).setValue(eservice_date);
			                				((WDateEditor)productLine.get(3)).setValue(eend_date);
						                	return;
					                		
					                	}
					                	else
					                	{
					                	
					                	((WDateEditor)productLine.get(1)).setValue("");
					                	((WNumberEditor)productLine.get(2)).setValue(Env.ZERO);
					                	((WDateEditor)productLine.get(3)).setValue("");
					                	FDialog.error(m_WindowNo, form, "Warning", "Already Is In Leave.");
					                	return;
					                	}
					                }
					        }
						
					}

					
				}
				if(selected1==false)
				{
					Vector productLine=(Vector)saveLeaveList.get(i);
					((WDateEditor)productLine.get(1)).setValue("");
					((WNumberEditor)productLine.get(2)).setValue(null);
               	    ((WDateEditor)productLine.get(3)).setValue("");
               	    ((Textbox)productLine.get(4)).setValue(null);
					
				}
			//}

		}
		
		
	}

    
	public static final String getDayName(final Timestamp minentry, final java.util.Locale locale)
    {
     SimpleDateFormat df=new SimpleDateFormat("EEEE",locale);
     return df.format(minentry);
    }

	public WHRHistory() {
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

	/*
	@Override
	protected void initForm() {
		// TODO Auto-generated method stub
		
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
	
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
	
//		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
//		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
//		orgField.addValueChangeListener(this);
//		EmpField.addActionListener(this);
		
		///added by shyamal: payroll Employee  column of Employee table
		String sqlcol="select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID=DB.getSQLValue(null, sqlcol);
		//end shyamal
		
		int AD_Column_ID = columnID; ///1000255;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		//bpartnerSearch.addValueChangeListener(this);
		
		
		
//		 for (int i = 0; i < orgL.getSize(); i++)
//	     {
//            Object obj = orgL.getElementAt(i);
//            if (obj instanceof KeyNamePair)
//            {
//            	
//                KeyNamePair lookupKNPair = (KeyNamePair) obj;
//                int y=lookupKNPair.getKey();
//                if(orgL.getSize()==2 && y!=-1)
//                {
//                	AD_Org_ID=lookupKNPair.getKey();
//                }
//                else
//                {
//                	//System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
//                }
//            }
//	     }
		//  Date set to Login Date
		//dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// ClientField.setValue(Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID"));
		 AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		 //ClientField.setValue(AD_Client_ID);
		
	} 
	
	
	
	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		//locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		
		orgLabel.setText("Organization");
		EmpLabel.setValue("Employee");
		

		
		//Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		
		//row1.appendChild(orgField.getComponent());
		
		//row1.appendChild(EmpLabel.rightAlign());
		//EmpField.setStyle("width:200px");
		row1.appendCellChild(EmpLabel,1);
		row1.appendCellChild(bpartnerSearch.getComponent(),2);
		
		
		row1.appendCellChild(orgLabel,1);
		org = new Textbox();
		org.setValue("");
		org.setReadonly(true);
		row1.appendCellChild(org,2);
		
		row1 = rows.newRow();
		desigLabel.setValue("Designation");
		desig = new Textbox();
		desig.setValue("");
		desig.setReadonly(true);
		row1.appendCellChild(desigLabel);
		row1.appendCellChild(desig,2);
		
		deptLabel.setValue("Dept");
		dept = new Textbox();
		dept.setValue("");
		dept.setReadonly(true);
		row1.appendCellChild(deptLabel,1);
		row1.appendCellChild(dept,2);
		
		row1 = rows.newRow();
		DOJLabel.setValue("DOJ");
		row1.appendCellChild(DOJLabel,1);
		DOJ.setReadWrite(false);
		row1.appendCellChild(DOJ.getComponent(),2);
		
		
		IDLabel.setValue("ID");
		ID = new Textbox();
		ID.setValue("");
		ID.setReadonly(true);
		row1.appendCellChild(IDLabel);
		row1.appendCellChild(ID,2);
		
		row1 = rows.newRow();
		EditLabel.setValue("Edit Leave");
		
		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		cb.setVisible(false);
		
		row1.appendCellChild(EditLabel,1);
		row1.appendCellChild(cb,2);
		
		ldateLabel.setValue("Start Date");
		leavedate.setReadWrite(false);
		leavedate.addValueChangeListener(this);
		row1.appendCellChild(ldateLabel);
		row1.appendCellChild(leavedate.getComponent(),2);
		
		
		
		if(AD_Org_ID >0)
			addEmpList(AD_Org_ID);
		
		
		//dateField.setReadWrite(false);
		//row1.appendChild(bpartnerSearch.getComponent());
		
	
		grpSelectionPanel.appendChild(selectionPanel);
		
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel
	
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		saveLeaveList.clear();
	
		
		//m_EmpList.clear();
		//EmpList.length;
		//m_StatusList.clear();
		//m_selectionList.clear();
		//m_selectionList1.clear();
		//dtList.clear();
		//dtList1.clear();
		//LeaveEmpList.clear();
		
		
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.appendChild(grpLeavePanel); // for leave panel
		form.setBorder("normal");
		
		grpSelectProd.getChildren().clear();
		grpLeavePanel.getChildren().clear();
		grpLeavePanel.setVisible(false);
		
		if(AD_Org_ID >0)
		{	
			getEmpList(AD_Org_ID);
			
			confirmPanel.setEnabled("Ok", true);
		}
		else
		{
			confirmPanel.setEnabled("Ok", false);
		}
	}	//	createMainPanel

	
	private KeyNamePair[] getEmpList(int AD_Org_ID) {
		
		LeaveList.clear();
		m_selectionList.clear();
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
	    list.add (new KeyNamePair(-1, ""));
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql1 = "";
		try
		{
		sql1=("Select hr_employee_id,e.name " +
				"FROM hr_employee as e where "+
				"e.isactive = 'Y' and e.AD_Org_ID="+AD_Org_ID
				+" and e.AD_Client_ID = "+AD_Client_ID+""
				);
		
		System.out.println("getEmpList sql.toString()$$$$$$$$$$$$::"+sql1.toString());
		pstmt = DB.prepareStatement(sql1.toString(), null);
		rs = pstmt.executeQuery();
			while (rs.next())
			{	
				//value = rs.getString(3);
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--emp id,name
				list.add(pp);
			
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        return retValue;
		
	}
	
	
	public void addEmpList (int AD_Org_ID)
	{
		
		//LeaveList.clear();
		grpSelectProd.setVisible(false);
		EmpField.removeAllItems();
		
		if(AD_Org_ID>0) 
		{
			
			EmpList=getEmpList(AD_Org_ID);
				
		}
		
		if(EmpList != null && EmpList.length > 0)
		{
			EmpField.setRows(1);
			EmpField.setMold("select");
			
			for (int i = 0; i < EmpList.length; i++)
			{
				EmpField.appendItem(EmpList[i].getName(), EmpList[i]);
				
				//bpartnerSearch.
				//if(EmpKeyNamePair[i].getKey() !=-1)
				//{
					//int pricelistid_key=EmpKeyNamePair[i].getKey();
					//if(pricelistid_key==pricelist_id)
					//{
					//	priceList_index=i;
					//}
				//}
			}
			row1.appendCellChild(EmpLabel,1);
			row1.appendCellChild(EmpField,2);
			EmpField.addActionListener(this);
			EmpField.addEventListener(Events.ON_SELECT, this);
			
		}
		
		
	}
	@SuppressWarnings("rawtypes")
	public void addLeaveList (int HR_Employee_ID)
	{
		if (saveLeaveList != null)
		{
			saveLeaveList.clear();
		}
		if (deleteList !=null	) {
			deleteList.clear();//=====ayesha 28/06/2020
		}
		
		LeaveField.removeAllItems();
		
		if(productRow != null)
		{
			productRow.getChildren().clear();
			
		}
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}
		if(LeaveColRow !=null)
		{
			LeaveColRow.getChildren().clear();
		}
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		
		
		grpSelectProd.appendChild(title1);
		
		if(HR_Employee_ID > 0)
		{
			LeaveList = getLeaveList(HR_Employee_ID);
			
		}
		if(LeaveList !=null && LeaveList.size()>0)
		{
			LeaveColRow = productRows.newRow();
			
			
			
			Label t=new Label("select");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,1);

			
			t=new Label("LeaveType ");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,2);
			
			
			t=new Label("StartDate");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,2);
			
			
			
			t=new Label("LeaveTaken");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,2);
			
			
			
			t=new Label("EndDate");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,2);
			
			
			t=new Label("Remarks");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,2);
			
			
			t=new Label("Delete");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,2);
			
			grpSelectProd.setVisible(true);
			grpSelectProd.appendChild(EmpListPanel);
			grpSelectProd.setStyle("height:50%; width:100%;overflow:auto");
			EmpListPanel.setStyle("height:250px; width:98%; overflow:auto");
			EmpListPanel.appendChild(productLayout);

			for (int i = 0; i < LeaveList.size(); i++)
			{
			Vector Leavetype = (Vector)LeaveList.get(i);
			
			String Leave = "";
			
			Leave = (String)Leavetype.get(1);
			saveLeaveList = addDisplay(Leave);
			}
			//return saveLeaveList;
		}
	}

	
	private ArrayList getLeaveList(int HR_Employee_ID) {

		m_selectionList.clear();
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		
		String status = null;
		isearned = false;
		isprobation= false;
		
	if(HR_Employee_ID != 0)
	{
		sql = new StringBuffer("");
		sql.append("select sex,value from HR_Employee where HR_Employee_ID='"+HR_Employee_ID+"'");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs1 = pstmt.executeQuery();
			while(rs1.next())
			{
				status = rs1.getString(1);
				value = rs1.getString(2);
			}
			rs1.close();
			pstmt.close();
			
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
			
		}
		
		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		System.out.println(dateFormat.format(date));
		
		int NOD = (int)((date.getTime() - DateOfJ.getTime())/ (1000 * 60 * 60 * 24));
		System.out.println("NO Of Days :" +NOD);
		if (NOD < 180)
		{
			isprobation = true;
			isearned = false;
			sql = new StringBuffer("");
			sql.append("select "+
					" sum(totalleavetaken) " +
					" from hr_leave " +
					" where HR_Employee_ID=" +HR_Employee_ID
					);
			System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"+sql.toString());
			pstmt = DB.prepareStatement(sql.toString(), null);
			try {
				ResultSet rs2 = pstmt.executeQuery();
				if (rs2.next())
				{
					pleave = rs2.getBigDecimal(1);
				}
				pstmt.close();
				rs2.close();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
		if(NOD < 365 && NOD > 180)
		{
			isearned = true;
			isprobation = false;
		}
		
		
		sql = new StringBuffer("");
		//sql.append("Select HR_Leavetype_ID,name from HR_Leavetype where isactive = 'Y'");
		/// remove AD_Reference_ID=1000023 
		sql.append("select AD_Ref_List_ID,name from AD_Ref_List where AD_Reference_ID=(select AD_Reference_ID from AD_Reference where name='Payroll Leave Type') order by AD_Ref_List_ID");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				if(status != null)
				{
					if(status.contains("M"))
					{
						if (!rs.getString(2).contains("Maternity Leave"))
						{
							if(isprobation == true && isearned == false) //probation
							{
								
								if (rs.getString(2).contains("Casual Leave") || (rs.getString(2).contains("Medical Leave")) || (rs.getString(2).contains("Casual Late Leave")) || (rs.getString(2).contains("Unpaid Late Leave")) || (rs.getString(2).contains("Other Leave (Unpaid)")) || (rs.getString(2).contains("Other Leave (Paid)")))
								{
								line.add(rs.getBigDecimal(1));           
								line.add(rs.getString(2)); 
								data.add(line);
								}
							}
							else if(isprobation == false && isearned == true)
							{
								if (rs.getString(2).contains("Annual Leave") || rs.getString(2).contains("Annual Late Leave"))
								{
									continue;
								}
								else
								{
									line.add(rs.getBigDecimal(1));           
									line.add(rs.getString(2)); 
									data.add(line);
								}
							}
							else{
									line.add(rs.getBigDecimal(1));           
									line.add(rs.getString(2)); 
									data.add(line);
								}
						}
					}
					else
					{
							if(isprobation == true && isearned == false) //permanent
							{
								
								if (rs.getString(2).contains("Casual Leave") || (rs.getString(2).contains("Medical Leave")) || (rs.getString(2).contains("Casual Late Leave")) || (rs.getString(2).contains("Unpaid Late Leave")) || (rs.getString(2).contains("Other Leave (Unpaid)")) || (rs.getString(2).contains("Other Leave (Paid)")))
									
								{
								line.add(rs.getBigDecimal(1));           
								line.add(rs.getString(2)); 
								data.add(line);
								}
							}
							else if(isprobation == false && isearned == true)
							{
								if (!rs.getString(2).contains("Annual Leave") || !rs.getString(2).contains("Annual Late Leave"))
								{
									line.add(rs.getBigDecimal(1));           
									line.add(rs.getString(2)); 
									data.add(line);
								}
							}
								
						
							else{
									
									line.add(rs.getBigDecimal(1));           
									line.add(rs.getString(2)); 
									data.add(line);
									
									
								}
								
						
							
			    		
					}
				}
				else
				{
					line.add(rs.getBigDecimal(1));           
					line.add(rs.getString(2)); 
					data.add(line);
					
				}
			}
		rs.close();
		pstmt.close();
			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		System.out.println("data::"+data);
		return data;
	}
	return data;
	}
	
	private ArrayList addDisplay (String Leave)   //use for label name and display data
	{
		productRow =productRows.newRow();
		
		
		Vector<Object> line1 = new Vector<Object>();

		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		
		
		
		
		
		Leave1 = new Label(Leave);
		productRow.appendCellChild(Leave1,2);
		line1.add(Leave1.getValue());
		
		
		
		dateField = new WDateEditor();
		productRow.appendCellChild(dateField.getComponent(),2);
		line1.add(dateField);
		dateField.addValueChangeListener(this);

		
		
		number = new WNumberEditor();
		productRow.appendCellChild(number.getComponent(),2);
		line1.add(number);
		number.addValueChangeListener(this);
		
		
		
		dateField1 = new WDateEditor();
		dateField1.setReadWrite(false);
		productRow.appendCellChild(dateField1.getComponent(),2);
		line1.add(dateField1);
		
		
		remarks = new Textbox();
		remarks.setValue("");
		productRow.appendCellChild(remarks,2);
		line1.add(remarks);
		
		deletecb = new Checkbox();
		deletecb.setSelected(false);
		deletecb.setVisible(false);
		deletecb.addActionListener(this);
		deleteList.add(deletecb);
		productRow.appendCellChild(deletecb,2);
		
		saveLeaveList.add(line1);
		confirmPanel.setEnabled("Ok", true);
		System.out.println(saveLeaveList);
		return saveLeaveList;
		
		
	}
	
	///////Method add by shyamal: check either any leave exist within the leave taking days or not
	
	private int isLeaveExistBWDate(Timestamp startDate,Timestamp endDate) {
		// TODO Auto-generated method stub
		
		int datecount=0;
		Date now = new Date();
		int year = now.getYear() + 1900;
		String sql1 = "select count(servicedate) from HR_History WHERE HR_Employee_ID ="+HR_Employee_ID+ 
				  " AND IsActive = 'Y' AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' ) AND processed = 'Y' AND cast(servicedate as date) between cast('"+startDate+"' as date) and  cast('"+endDate+"' as date)"+
				  " AND date_part('year',cast(servicedate as date))=" +year+
				  " ";
		datecount=DB.getSQLValue(null, sql1);
		if(datecount>0)
			return 0;
		else
		return 1;
		
	}
	
	private boolean isProbation(Timestamp LeaveEntryDate,int HR_Employee_ID)
	{
		if(LeaveEntryDate!=null){
		String sql = "SELECT '"+LeaveEntryDate+"'-e.StartDate+1 FROM hr_employee e WHERE hr_employee_id="+HR_Employee_ID;         
		 int joinToPeriodend = DB.getSQLValue(get_TrxName(), sql);
		 if(joinToPeriodend<180 && joinToPeriodend>0)
		 {
			 return true;
		 }
		}
		 return false;
	}
	
	
	
	private void lateLeaveEntry(Timestamp startDate,Timestamp EndDate,String LeaveType,int HR_Employee_ID)
	{
		if(LeaveType.equals("CLL") || LeaveType.equals("ALL") || LeaveType.equals("ULL"))
		{
			
			
		}
	}
	
	

}
