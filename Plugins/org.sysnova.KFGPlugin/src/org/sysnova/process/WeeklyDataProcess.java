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
package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.X_AD_Sequence;
import org.compiere.process.SvrProcess;
import org.sysnova.model.X_T_ProductionData;
import org.sysnova.model.X_T_WeeklyData;
import org.sysnova.model.X_T_WeeklyDataTmp;
import org.compiere.util.DB;
import org.compiere.util.Env;

//##################### Start: T20 ##################

/*
 * unused packages
 * 
import org.jfree.data.time.Week;
import org.compiere.util.Msg;
import org.compiere.model.MProduct;
import org.compiere.model.MTable;
import java.util.HashMap;

 * */

//##################### End: T20 ####################


/**
 *	Update/Insert T_WeeklyData Table
 *	
 *  @author priyanka
 *  @version $Id: 1
 */

/**
 * @Change
 *
 */
public class WeeklyDataProcess extends SvrProcess
{
	/**	Variable List		*/
	private	ArrayList data=new ArrayList();
	ArrayList ProductionList=new ArrayList();
	private	ArrayList invdata=new ArrayList();
	ArrayList invProductionList=new ArrayList();
	ArrayList mvProductionList=new ArrayList();
	ArrayList shipmntProductionList=new ArrayList();
	ArrayList mvNewProductionList=new ArrayList();
	Boolean is_commit = true;
	String info="";
	int count=0;
	int tmp_count=0;
	String msg="";
	BigDecimal total = Env.ZERO;
	int processedData = 0;

	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		//Not needed
	}	//	prepare


	/**
	 *  Perform process.
	 *  @return clear Message
	 *  @throws Exception
	 */
	protected String doIt() throws Exception
	{
		ProductionList.clear();
		data.clear();
		
		int processeTarget=10000;
		int seq_next=0;
		int currentnext=0;
		int invcurrentnext = 0;
		int inv_seq_next = 0;
		int mvcurrentnext = 0;
		int mv_seq_next = 0;
		int shipmntcurrentnext = 0;
		int shipmnt_seq_next = 0;
		Boolean ProductionFlag = false;
		Boolean InventoryFlag = false;
		Boolean MovementFlag = false;
		Boolean ShipmentFlag = false;
		Boolean MovementNewFlag = false;
		int mvcurrentNewnext = 0;
		int mv_newseq_next = 0;
		
		
		
		try{
			//==================to get production sequence=============================//
			
			int AD_Sequence_ID=getProductionRange();
			X_AD_Sequence seq=new X_AD_Sequence(getCtx(), AD_Sequence_ID, get_TrxName());
			
			/*max production check*/
			int MaxProduction = GetMaxProductionID();
			if(seq.getCurrentNext() >= MaxProduction)
			{
				ProductionFlag = true;	
			}
			
			//===================to get inventory sequence=============================//
			int AD_InvSeq_ID = getInventoryRange();
			X_AD_Sequence inv_seq = new X_AD_Sequence(getCtx(), AD_InvSeq_ID, get_TrxName());
			
			/*max inventory check*/
			int MaxInventory = GetMaxInventoryID();
			if(inv_seq.getCurrentNext() >= MaxInventory)
			{
				InventoryFlag = true;
			}
			
			
			//===================to get movement sequence=============================//
			int AD_MvSeq_ID = getMovementRange();
			X_AD_Sequence mv_seq = new X_AD_Sequence(getCtx(), AD_MvSeq_ID, get_TrxName());
			
			/*max movement check*/
			int MaxMovemnt = GetMaxMovementID();
			if(mv_seq.getCurrentNext() >= MaxMovemnt)
			{
				MovementFlag = true;
			}
			
			//===================to get movement seq for egg grading=======================//
			//added by priyanka,Nov4,2019
			int AD_NewMVSeq_ID = getMovementNewRange();
			X_AD_Sequence mv_newseq = new X_AD_Sequence(getCtx(), AD_NewMVSeq_ID, get_TrxName());
			
			/*max movement check*/
			int MaxNewMovemnt = GetMaxNewMovementID();
			if(mv_newseq.getCurrentNext() >= MaxNewMovemnt)
			{
				MovementNewFlag = true;
			}
			
			/**end**/
			
			
			//===================to get shipment sequence=============================//
			int AD_shipmentSeq_ID = getShipmentRange();
			X_AD_Sequence shipment_seq = new X_AD_Sequence(getCtx(), AD_shipmentSeq_ID, get_TrxName());
			
			/*max shipment check*/
			int MaxShipment = GetMaxShipmentID();
			if(shipment_seq.getCurrentNext() >= MaxShipment)
			{
				ShipmentFlag = true;
			}
			
			
			
			Boolean NewData = false;
			
			
			/*
			if(seq.getCurrentNext() < MaxProduction && ProductionFlag == false)
			{
				
				//=================get production data=================================//
				currentnext=seq.getCurrentNext()+1;
				//ProductionList = getProductiondata(currentnext,processeTarget);
				ProductionList = getProductiondataupdate();
				seq_next = currentnext + processeTarget;
				NewData = true;
			}
			*/
			
			
			ProductionList = getProductiondataupdate();
			if(ProductionList.size() > 0)
				NewData = true;

			
			if(inv_seq.getCurrentNext() < MaxInventory && InventoryFlag == false)
			{
				
				//=================get internal use data=============================//
				invcurrentnext = inv_seq.getCurrentNext()+1;
				invProductionList = getInternalUsedata(invcurrentnext,processeTarget);
				inv_seq_next = invcurrentnext + processeTarget;
				NewData = true;
			}
			if(mv_seq.getCurrentNext() < MaxMovemnt && MovementFlag == false)
			{
				
				//=================get movement data=============================//
				mvcurrentnext = mv_seq.getCurrentNext()+1;
				mvProductionList = getMovementdata(mvcurrentnext,processeTarget);
				mv_seq_next = mvcurrentnext + processeTarget;
				NewData = true;
			}
			
			
			if(mv_newseq.getCurrentNext() < MaxNewMovemnt && MovementNewFlag == false)
			{
				
				//=================get movement data For Egg Grading=============================//
				mvcurrentNewnext = mv_newseq.getCurrentNext()+1;
				mvNewProductionList = getMovementNewdata(mvcurrentNewnext,processeTarget);
				mv_newseq_next = mvcurrentNewnext + processeTarget;
				NewData = true;
			}
			
			
			
			if(shipment_seq.getCurrentNext() < MaxShipment && ShipmentFlag == false)
			{
				
				//=================get shipment data==============================//
				shipmntcurrentnext = shipment_seq.getCurrentNext()+1;
				shipmntProductionList = getShipmentdata(shipmntcurrentnext,processeTarget);
				shipmnt_seq_next = shipmntcurrentnext + processeTarget;
				NewData = true;
				
			}
			if(NewData == false)
			{	
				return "@No Data Found for Processing.@";
			}
			
			
			if(ProductionList.size() > 0 || invProductionList.size() > 0 || mvProductionList.size() > 0 || shipmntProductionList.size() > 0 || mvNewProductionList.size() > 0)
			{
		
				for (int i = 0; i < ProductionList.size() && (is_commit==true); i++)
				{
					ProductionFlag = false;
					int T_WeeklyData_ID = 0; 
					Vector productionLine=(Vector)ProductionList.get(i);
				
					int m_locator_id = (Integer)productionLine.get(6);
					int ad_org_id = (Integer)productionLine.get(13);
					String category = (String)productionLine.get(12);
					String flock=(String)productionLine.get(0);
					Timestamp movementDate = (Timestamp) productionLine.get(8);
					
					if ((category.compareTo("DailyProductionEntry")==0 || category.contains("Meat") )&& is_commit == true)
					{
						//=========save data in T_Weeklydata table for bird category product================//
						SaveBirdInfo(productionLine,flock,m_locator_id ,ad_org_id,movementDate);
					}
					else if ((category.compareTo("EggProductionDataEntry")==0 || category.compareTo("HenHoused") ==0 ) && is_commit == true)
					{
						//=========save data in T_Weeklydata table for Egg category product================//
						SaveEggInfo(productionLine,flock,m_locator_id ,ad_org_id,movementDate);
					}
					else if ((category.contains("Setter") || category.contains("Chick")) && is_commit == true)
					{
						SaveHatchInfo(productionLine,flock,m_locator_id ,ad_org_id,movementDate);
						
					}
					else if (is_commit == true)
					{
						 
						//=========save data in T_Weeklydatatmp table for Meat category product============//
						
						/*
						int cons_productID = (Integer)productionLine.get(36);
						String cons_value = (String)productionLine.get(37);
						String product_value=(String)productionLine.get(4);
						int productId = (Integer)productionLine.get(6);

						try
						{
							if(cons_value.endsWith("999") || product_value.endsWith("444") || product_value.endsWith("333"))
							{
								if(!cons_value.endsWith("999"))
								{
									cons_value = product_value;
									cons_productID = productId;
									
								}
								
								
								//==============================Data save in temporary table=============================//
								int T_WeeklyDataTmp_ID = 0;
								BigDecimal Sold_Qty = ((BigDecimal)productionLine.get(23)).multiply(new BigDecimal(-1));
								
								X_T_WeeklyDataTmp WeeklyDataTmp = new X_T_WeeklyDataTmp(Env.getCtx(),T_WeeklyDataTmp_ID,get_TrxName());
								WeeklyDataTmp.setflock_no(flock);
								WeeklyDataTmp.setweek_startdate(movementDate);
								WeeklyDataTmp.setM_Locator_ID(m_locator_id);
								WeeklyDataTmp.setM_Product_ID(cons_productID);
								WeeklyDataTmp.setDescription((String)productionLine.get(26));
								WeeklyDataTmp.setAD_Org_ID(ad_org_id);
								WeeklyDataTmp.setsold_qty(Sold_Qty);
								WeeklyDataTmp.setName("Meat");
								WeeklyDataTmp.setValue(cons_value);
								
								Boolean is_save = WeeklyDataTmp.save();
								if(is_save==false){
									is_commit = false;	
									info=info+" Could not Save in T_WeeklyDataTmp for [ Locator ID : "+m_locator_id+" flock : "+flock+" productID :"+cons_productID+" ]";
									return "@Error@";
								}
								else
									tmp_count = tmp_count + 1;
								
								
							}
						}
						catch (Exception e)
						{
							return "@Error@";	
						}
						*/
					}
	
				}
				
				//==================Internal use data(Inventory table) & save tmp table===============//
				if(invProductionList.size() > 0 && is_commit == true)
				{
					for (int i = 0; i < invProductionList.size() && (is_commit==true); i++)
					{
						Vector productionLine=(Vector)invProductionList.get(i);
						//lastInventorySeq = (Integer)productionLine.get(0);
						SaveInternalUsedata(productionLine);/*check*/
						
					}
					
					
				}
				
				//==================movement data(M_movement) & save tmp table===============//
				if(mvProductionList.size() > 0 && is_commit == true)
				{
					for (int i = 0; i < mvProductionList.size() && (is_commit==true); i++)
					{
						Vector productionLine=(Vector)mvProductionList.get(i);
						//lastMovementSeq = (Integer)productionLine.get(9);
						SaveMovementdata(productionLine);/*check*/
						
					}
					
					
				}
				
				
				
				//==================shipment data(m_inout) & save tmp table===============//
				if(shipmntProductionList.size() > 0 && is_commit == true)
				{
					for (int i = 0; i < shipmntProductionList.size() && (is_commit==true); i++)
					{
						Vector productionLine=(Vector)shipmntProductionList.get(i);
						//lastShipmentSeq = (Integer)productionLine.get(4);
						SaveShipmentdata(productionLine); /*check*/
						
					}
					
					
				}
				
				
				//==================shipment data(m_inout) & save tmp table===============//
				if(mvNewProductionList.size() > 0 && is_commit == true)
				{
					for (int i = 0; i < mvNewProductionList.size() && (is_commit==true); i++)
					{
						Vector productionLine=(Vector)mvNewProductionList.get(i);
						//lastNewMovementSeq = (Integer)productionLine.get(4);
						SaveNewMovementdata(productionLine); /*check*/
						
					}
					
				}
				
				
				
				
				//=========================process temporary table data(mortality & sold qty)==========//
				
				//if (is_commit == true)
					//ProcessInternalDataUse();
				
				
				
				
				if(is_commit == true ){
					Boolean is_save = true;
					int max_production_seq = 0;
					int max_inventory_seq = 0;
					int max_movement_seq = 0;
					int max_newmovement_seq = 0;
					int max_inout_seq = 0;
					
					//========================m_production sequence update==================//
					if(seq_next > 0)
					{
						//=======================changed on Oct8=======================================//
					
						max_production_seq = GetMaxProductionID();
						if(max_production_seq < seq_next)
						{
							seq_next = max_production_seq;
						}
						//=============================================================================//
						seq.setCurrentNext(seq_next);
						is_save = seq.save();
					}
										
					//====================m_inventory sequence update====================//
					if(inv_seq_next>0 && is_save==true)
					{
						
							max_inventory_seq = GetMaxInventoryID();
							if(max_inventory_seq < inv_seq_next)
							{
								inv_seq_next = max_inventory_seq;
							}
							

				
						
						inv_seq.setCurrentNext(inv_seq_next);
						is_save = inv_seq.save();
					}
					
					//=============M_movement sequence update===================//
					if(mv_seq_next>0 && is_save==true)
					{
						
						max_movement_seq = GetMaxMovementID();
						if(max_movement_seq < mv_seq_next)
						{
							mv_seq_next = max_movement_seq;
						}
			
						mv_seq.setCurrentNext(mv_seq_next);
						is_save = mv_seq.save();
						
					}
					
					
					//=============M_movement New sequence update,nov4,2019===================//
					if(mv_newseq_next>0 && is_save==true)
					{
						
						max_newmovement_seq = GetMaxNewMovementID();
						if(max_newmovement_seq < mv_newseq_next)
						{
							mv_newseq_next = max_newmovement_seq;
						}
			
						mv_newseq.setCurrentNext(mv_newseq_next);
						is_save = mv_newseq.save();
						
					}
					
					
					//=============M_inout sequence update===================//
					if(shipmnt_seq_next >0 && is_save==true)
					{
						
						max_inout_seq = GetMaxShipmentID();
						if(max_inout_seq < shipmnt_seq_next)
						{
							shipmnt_seq_next = max_inout_seq;
						}
						shipment_seq.setCurrentNext(shipmnt_seq_next);
						is_save = shipment_seq.save();
						
					}
					
					
					if(is_save==false)
					{
						is_commit = false;	
						info=info+" Could not update AD_Sequence Table.";
						log.warning(""+info);
					}
					else
					{
						/*
						if(seq_next > 0 && inv_seq_next > 0 && mv_seq_next> 0 && shipmnt_seq_next > 0) 
						{
							msg="Total "+count+" Line is inserted in T_WekklyData Table.</br> </br> Data Processed From Production ID "+currentnext+" To "+seq_next
							+ " Data Processed From Inventory ID " +invcurrentnext+" To "+inv_seq_next
							+ " Data Processed From Movement ID " +mvcurrentnext+ " To " +mv_seq_next
							+ " Data Processed From Inout ID " +shipmntcurrentnext+ " To " +shipmnt_seq_next ;
						}
						
						if(ProductionFlag == false)
						{
							msg= "Total "+count+" Line is inserted in T_WeeklyData Table.</br> </br> " +
								"";
							
						}
						else
						{
							msg = "No new data in production.";
						}
						*/
						
						msg = "Processed Data Number : " + processedData;
						
						if(inv_seq_next > 0 && InventoryFlag == false)
						{
							msg = msg + 
								 " Data Processed From Inventory ID " +invcurrentnext+" To "+inv_seq_next+ ".";	
						}
						else
						{
							msg = msg + "No new data in inventory.";
							
						}
						
						if(mv_seq_next > 0 && MovementFlag == false)
						{
							msg = msg + 
								 " Data Processed From Movement ID " +mvcurrentnext+ " To " +mv_seq_next+ ".";
							
						}
						else
						{
							msg = msg + "No new data in movement.";
							
						}
						
						
						if(shipmnt_seq_next > 0 && ShipmentFlag == false)
						{
							msg = msg +
								 " Data Processed From Inout ID " +shipmntcurrentnext+ " To " +shipmnt_seq_next + ".";
							
						}
						else
						{
							msg = msg + "No new data in shipment.";
						}
						
					}
				}
				
				if(is_commit == false)
				{
					return "@Error@";	
				}
				else{
					commitEx();
				}
					
			}
			else
			{
				//msg=" No Data Found for Processing. ";
				msg=" Successfully processed internal use data. ";
				int max_movement_seq = 0;
				int max_inout_seq = 0;
				
				//==================movement data(M_movement) & save tmp table===============//
				if(mvProductionList.size() > 0 && is_commit == true)
				{
					for (int i = 0; i < mvProductionList.size() && (is_commit==true); i++)
					{
						Vector productionLine=(Vector)mvProductionList.get(i);
						//mv_seq_next = (Integer)productionLine.get(9);
						SaveMovementdata(productionLine);
						
					}
					
					
				}
				
								
				//==================shipment data(m_inout) & save tmp table===============//
				if(shipmntProductionList.size() > 0 && is_commit == true)
				{
					for (int i = 0; i < shipmntProductionList.size() && (is_commit==true); i++)
					{
						Vector productionLine=(Vector)shipmntProductionList.get(i);
						//shipmnt_seq_next = (Integer)productionLine.get(4);
						SaveShipmentdata(productionLine);
						
					}
					
					
				}

				
				//=============M_movement sequence update===================//
				if(mv_seq_next>0 && is_commit==true)
				{
					
					max_movement_seq = GetMaxMovementID();
					if(max_movement_seq < mv_seq_next)
					{
						mv_seq_next = max_movement_seq;
					}
		
					mv_seq.setCurrentNext(mv_seq_next);
					is_commit = mv_seq.save();
					
				}
				
				
				//=============M_inout sequence update===================//
				if(shipmnt_seq_next >0 && is_commit==true)
				{
					
					max_inout_seq = GetMaxShipmentID();
					if(max_inout_seq < shipmnt_seq_next)
					{
						shipmnt_seq_next = max_inout_seq;
					}
					shipment_seq.setCurrentNext(shipmnt_seq_next);
					is_commit = shipment_seq.save();
					
				}
				
				
				
				
				if(mv_seq_next > 0 && is_commit==true && MovementFlag == false)
				{
					msg = msg + 
						 " Data Processed From Movement ID " +mvcurrentnext+ " To " +mv_seq_next + ".";
					
				}
				else
				{
					msg = msg +
						"No new data in movement.";
					
				}
				
				
				if(shipmnt_seq_next > 0 && is_commit==true && ShipmentFlag == false)
				{
					msg = msg +
						 " Data Processed From Inout ID " +shipmntcurrentnext+ " To " +shipmnt_seq_next + ".";	
				}
				else
				{
					msg = msg +
							"No new data in shipment.";
				}
				
				
				//=========================process temporary table data(mortality & sold qty)==========//
				//if (is_commit == true)
					//ProcessInternalDataUse();
				
				if(is_commit == false)
				{
					return "@Error@";	
				}
				else{
					commitEx();
				}
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, e.getMessage(), e);
			return "@Error@";	
		}	
		
		return msg;
		
	}
	
	private int GetMaxProductionID() throws Exception
	{
		int max_production_seq = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("select max(m_production_id) from m_production");
		log.fine("SQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if(rs.next())
			{
				max_production_seq = rs.getInt(1);
				
			}

			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
		}
		catch(Exception e)
		{
			
		}
		
		
		return max_production_seq;
		
	}
	
	private int GetMaxMovementID() throws Exception
	{
		int max_movement_seq = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("select max(M_movement_id) from M_movement");
		log.fine("SQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if(rs.next())
			{
				max_movement_seq = rs.getInt(1);
			}
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
		}
		catch (Exception e)
		{
			
		}
		
		return max_movement_seq;
		
	}
	
	private int GetMaxShipmentID() throws Exception
	{
		int max_inout_seq = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("select max(M_inout_id) from M_inout");
		log.fine("SQL=" + sql.toString());
		try{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if(rs.next())
			{
				max_inout_seq = rs.getInt(1);
				
			}

			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
			
		}
		catch(Exception e)
		{
			
		}
		
		
		return max_inout_seq;
		
	}
	
	private int GetMaxInventoryID() throws Exception
	{
		int max_inventory_seq = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("select max(m_inventory_id) from m_inventory");
		log.fine("SQL=" + sql.toString());
		try{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if(rs.next())
			{
				max_inventory_seq = rs.getInt(1);
				
			}

			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
			
		}
		catch(Exception e)
		{
			
		}
		return max_inventory_seq;
		
	}
	
	
	/**
	 * @Rifat
	 * This Process return M_Production_Id from AD_Sequence Table
	 * We decide, make process 10000 Production Record at a time and update Last M_Production_Id in AD_Sequence
	 * table at current Next Field
	 * @return Start M_Production_Id
	 * @throws Exception
	 */
	private int getProductionRange( ) throws Exception 
	{
		int AD_Sequence_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql.append(
				"select AD_Sequence_ID from AD_Sequence where name='WeeklyDataProductionSeq'" +
				"");
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Sequence_ID=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_Sequence_ID;
	}
	
	
	
	/**
	 * @
	 * This Process return M_inout_id from AD_Sequence Table
	 * We decide, make process 
	 * table at current Next Field
	 * @return Start M_Production_Id
	 * @throws Exception
	 */
	private int getShipmentRange( ) throws Exception 
	{
		int AD_Sequence_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql.append(
				"select AD_Sequence_ID from AD_Sequence where name='WeeklyDataShipmentSeq'" +
				"");
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Sequence_ID=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_Sequence_ID;
	}
	
	
	
	/**
	 * @
	 * This Process return M_movement_id from AD_Sequence Table
	 * We decide, make process 
	 * table at current Next Field
	 * @return Start M_Production_Id
	 * @throws Exception
	 */
	private int getMovementRange( ) throws Exception 
	{
		int AD_Sequence_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql.append(
				"select AD_Sequence_ID from AD_Sequence where name='WeeklyDataMovementSeq'" +
				"");
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Sequence_ID=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_Sequence_ID;
	}
	
	
	/**
	 * @
	 * This Process return M_inventory_id from AD_Sequence Table
	 * We decide, make process 
	 * table at current Next Field
	 * @return Start M_Production_Id
	 * @throws Exception
	 */
	private int getInventoryRange( ) throws Exception 
	{
		int AD_Sequence_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql.append(
				"select AD_Sequence_ID from AD_Sequence where name='WeeklyDataInventorySeq'" +
				"");
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Sequence_ID=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_Sequence_ID;
	} 
	
	
	
	
	/**
	 * 
	 * This Process return String
	 * This block processes data for Shipment from m_inout table
	 * table at T_weeklydatatmp
	 * @return String
	 * @throws Exception
	 */
	
	private String SaveShipmentdata(Vector productionLine) throws Exception 
	{
		
		
		
		
		
		
		
		String product_value=(String)productionLine.get(3);
		int m_locator_id = (Integer)productionLine.get(7);
		
		
		String flock = (String)productionLine.get(2);
		//String flock_to = (String)productionLine.get(3);

		int M_Product_ID = (Integer)productionLine.get(9);
		
		BigDecimal Sold_Qty = (BigDecimal)productionLine.get(5);
		int week_no = (Integer)productionLine.get(1);
		
		String Description = (String)productionLine.get(8);
		int AD_Org_ID = (Integer)productionLine.get(6);
		
		
		int T_WeeklyData_ID = 0;
		String gender = (String)productionLine.get(0);
		
		
		//=====================having '999' in product value will save in T_WeeklyDataTmp table=================//
		if(product_value.endsWith("999") && Sold_Qty.compareTo(Env.ZERO)!= 0)
		{
			
			
			int T_WeeklyDataTmp_ID = 0;
			X_T_WeeklyDataTmp WeeklyDataTmp = new X_T_WeeklyDataTmp(Env.getCtx(),T_WeeklyDataTmp_ID,get_TrxName());
			WeeklyDataTmp.setflock_no(flock);
			WeeklyDataTmp.setweek_startdate((Timestamp) productionLine.get(10));
			WeeklyDataTmp.setM_Locator_ID(m_locator_id);
			//WeeklyDataTmp.setM_LocatorTo_ID(m_locatorto_id);
			WeeklyDataTmp.setM_Product_ID(M_Product_ID);
			WeeklyDataTmp.setDescription(Description);
			WeeklyDataTmp.setAD_Org_ID(AD_Org_ID);
			WeeklyDataTmp.setsold_qty(Sold_Qty);
			WeeklyDataTmp.setName("Shipment");
			//WeeklyDataTmp.setM_AttributeSetInstance_ID(m_attributesetinstance_id);
			//WeeklyDataTmp.setM_AttributeSetInstanceTo_ID(m_attributesetinstanceto_id);
			WeeklyDataTmp.setValue(product_value);
			//WeeklyDataTmp.setflock_to_no(flock_to);
			Boolean is_save = WeeklyDataTmp.save();
			if(is_save==false){
				is_commit = false;	
				info=info+" Could not Save in T_WeeklyDataTmp for [ Locator ID : "+m_locator_id+" flock : "+flock+" productID :"+M_Product_ID+" ]";
			}
			else
				tmp_count = tmp_count + 1;
		}
		
		return "";
	}
	
	
	private String SaveNewMovementdata(Vector productionLine) throws Exception 
	{
		if(((String)productionLine.get(4)).endsWith("777"))
		{
		
			int T_WeeklyDataTmp_ID = 0;
			X_T_WeeklyDataTmp WeeklyDataTmp = new X_T_WeeklyDataTmp(Env.getCtx(),T_WeeklyDataTmp_ID,get_TrxName());
			WeeklyDataTmp.setflock_no((String)productionLine.get(5));
			WeeklyDataTmp.setweek_startdate((Timestamp) productionLine.get(0));
			WeeklyDataTmp.setM_Locator_ID((Integer)productionLine.get(7));
			WeeklyDataTmp.setM_LocatorTo_ID((Integer)productionLine.get(8));
			WeeklyDataTmp.setM_Product_ID((Integer)productionLine.get(3));
			WeeklyDataTmp.setAD_Org_ID((Integer)productionLine.get(2));
			WeeklyDataTmp.setName("Egg Grading");
		
			WeeklyDataTmp.setM_AttributeSetInstanceTo_ID((Integer)productionLine.get(1));
			WeeklyDataTmp.setValue((String)productionLine.get(4));
			WeeklyDataTmp.setA_HatchedEggQty((BigDecimal)productionLine.get(9));
			WeeklyDataTmp.setB_HatchedEggQty((BigDecimal)productionLine.get(10));
			BigDecimal EggQty = ((BigDecimal)productionLine.get(9)).add((BigDecimal)productionLine.get(10));
			WeeklyDataTmp.setegg_qty(EggQty);
			Boolean is_save = WeeklyDataTmp.save();
			
			if(is_save==false)
			{
				is_commit = false;	
				info=info+" Could not Save in T_WeeklyDataTmp for [ Locator ID : "+(Integer)productionLine.get(8)+" flock : "+(String)productionLine.get(5)+" productID :"+(Integer)productionLine.get(3)+" ]";
			}
			else
				tmp_count = tmp_count + 1;
		
		}
		
		
		return "";
	}
	
	
	
	/**
	 * 
	 * This Process return String
	 * This block processes data for InternalUse from inventory table
	 * table at T_weeklydatatmp
	 * @return String
	 * @throws Exception
	 */
	
	private String SaveMovementdata(Vector productionLine) throws Exception 
	{
		
		String product_value=(String)productionLine.get(4);
		int m_locator_id = (Integer)productionLine.get(7);
		int m_locatorto_id = (Integer)productionLine.get(8);
		
		String flock = (String)productionLine.get(2);
		String flock_to = (String)productionLine.get(3);

		int M_Product_ID = (Integer)productionLine.get(15);
		
		BigDecimal Bird_Qty = (BigDecimal)productionLine.get(1);
		int week_no = (Integer)productionLine.get(14);
		
		int m_attributesetinstance_id = (Integer)productionLine.get(10);
		int m_attributesetinstanceto_id = (Integer)productionLine.get(11);
		String Description = (String)productionLine.get(5);
		int AD_Org_ID = (Integer)productionLine.get(6);
		
		
		int T_WeeklyData_ID = 0;
		String gender = (String)productionLine.get(13);
		BigDecimal EggQty = (BigDecimal)productionLine.get(16);
		
		
		//=====================having '999' in product value will save in T_WeeklyDataTmp table=================//
		if((product_value.endsWith("999") && Bird_Qty.compareTo(Env.ZERO)!= 0)
			|| (product_value.endsWith("777") && EggQty.compareTo(Env.ZERO)!= 0))
		{
			
			
			int T_WeeklyDataTmp_ID = 0;
			X_T_WeeklyDataTmp WeeklyDataTmp = new X_T_WeeklyDataTmp(Env.getCtx(),T_WeeklyDataTmp_ID,get_TrxName());
			WeeklyDataTmp.setflock_no(flock);
			WeeklyDataTmp.setweek_startdate((Timestamp) productionLine.get(12));
			WeeklyDataTmp.setM_Locator_ID(m_locator_id);
			WeeklyDataTmp.setM_LocatorTo_ID(m_locatorto_id);
			WeeklyDataTmp.setM_Product_ID(M_Product_ID);
			WeeklyDataTmp.setDescription(Description);
			WeeklyDataTmp.setAD_Org_ID(AD_Org_ID);
			WeeklyDataTmp.setbird_qty(Bird_Qty);
			WeeklyDataTmp.setName("Movement");
			WeeklyDataTmp.setM_AttributeSetInstance_ID(m_attributesetinstance_id);
			WeeklyDataTmp.setM_AttributeSetInstanceTo_ID(m_attributesetinstanceto_id);
			WeeklyDataTmp.setValue(product_value);
			WeeklyDataTmp.setflock_to_no(flock_to);
			WeeklyDataTmp.setegg_qty(EggQty);
			WeeklyDataTmp.setHelp(""+week_no);
			Boolean is_save = WeeklyDataTmp.save();
			if(is_save==false){
				is_commit = false;	
				info=info+" Could not Save in T_WeeklyDataTmp for [ Locator ID : "+m_locator_id+" flock : "+flock+" productID :"+M_Product_ID+" ]";
			}
			else
				tmp_count = tmp_count + 1;
		}
		
		return "";
	}

	
	
	
	
	/**
	 * 
	 * This Process return String
	 * This block processes data for InternalUse from inventory table
	 * table at T_weeklydatatmp
	 * @return String
	 * @throws Exception
	 */
	
	private String SaveInternalUsedata(Vector productionLine) throws Exception 
	{
		
		String product_value=(String)productionLine.get(10);
		int m_locator_id = (Integer)productionLine.get(4);
		String flock = (String)productionLine.get(3);
		int M_Product_ID = (Integer)productionLine.get(2);
		BigDecimal Bird_Qty = (BigDecimal)productionLine.get(8);
		int week_no = (Integer)productionLine.get(12);
		int T_WeeklyData_ID = 0;
		String gender = (String)productionLine.get(9);
		
		
		//=====================having '999' in product value will save in T_WeeklyDataTmp table=================//
		if(product_value.endsWith("999") && Bird_Qty.compareTo(Env.ZERO)!= 0)
		{
			
			
			int T_WeeklyDataTmp_ID = 0;
			X_T_WeeklyDataTmp WeeklyDataTmp = new X_T_WeeklyDataTmp(Env.getCtx(),T_WeeklyDataTmp_ID,get_TrxName());
			WeeklyDataTmp.setflock_no(flock);
			WeeklyDataTmp.setweek_startdate((Timestamp) productionLine.get(11));
			WeeklyDataTmp.setM_Locator_ID(m_locator_id);
			WeeklyDataTmp.setM_Product_ID(M_Product_ID);
			WeeklyDataTmp.setDescription((String)productionLine.get(6));
			WeeklyDataTmp.setAD_Org_ID((Integer)productionLine.get(5));
			WeeklyDataTmp.setbird_qty(Bird_Qty);
			WeeklyDataTmp.setName("Internal Use");
			WeeklyDataTmp.setValue(product_value);
			Boolean is_save = WeeklyDataTmp.save();
			if(is_save==false){
				is_commit = false;	
				info=info+" Could not Save in T_WeeklyDataTmp for [ Locator ID : "+m_locator_id+" flock : "+flock+" productID :"+M_Product_ID+" ]";
			}
			else
				tmp_count = tmp_count + 1;
		}
		else
		{
			
			//==================product value without '999' will update in T_WeeklyData table==================//
			
			//==================search T_WeeklyData_ID according to flock,week_no,m_locator_id=================//
			StringBuffer sql = new StringBuffer("");
			sql.append("select T_WeeklyData_ID from T_WeeklyData"+
					   " where flock_no = '"+flock+"' and week_no = '"+week_no+"' "+
					   " and m_locator_id = '"+m_locator_id+"'" +
					   " and isadult = 'Y'");
			log.fine("SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while(rs.next() && is_commit == true)
				{
					T_WeeklyData_ID = rs.getInt(1);
					X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_WeeklyData_ID,get_TrxName());
					
					
					//===========================add internal use==============================//
					//===========================update mortality==============================//
					
					if (gender.compareTo(new String("FLF"))==0)
					{
						WeeklyData.setFLF_Mortality(WeeklyData.getFLF_Mortality().add(Bird_Qty));
					}
					else if (gender.compareTo(new String("FLM"))==0)
					{
						WeeklyData.setFLM_Mortality(WeeklyData.getFLM_Mortality().add(Bird_Qty));
						
					}
					else if (gender.compareTo(new String("MLM"))==0)
					{
						WeeklyData.setMLM_Mortality(WeeklyData.getMLM_Mortality().add(Bird_Qty));
						
					}
					else if (gender.compareTo(new String("MLF"))==0)
					{
						WeeklyData.setMLF_Mortality(WeeklyData.getMLF_Mortality().add(Bird_Qty));
						
					}
					Boolean is_save = WeeklyData.save();
					if(is_save==false){
						is_commit = false;
						
					}
				}
				rs.close();
				pstmt.close();
			}
			catch (Exception e)
			{
				log.log(Level.SEVERE, e.getMessage(), e);
				return "@Error@";	
				
			}
			
		}
		
		return "";
	}
	
	
	
	/**
	 * 
	 * This Process return String
	 * This block processes T_weeklydatatmp table & update mortality 
	 * table at T_weeklydata
	 * @return String
	 * @throws SQLException 
	 * @throws Exception
	 */
	
	private String ProcessInternalDataUse() throws SQLException
	{
		int count = 0;
		StringBuffer sql = new StringBuffer("");
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		sql.append(" Select flock_no,COALESCE(bird_qty,0) as bird_qty,m_locator_id,m_product_id,CAST(substr(value, 3, 1) AS INT) as a " +
				   " ,week_startdate,t_weeklydatatmp_id,name,COALESCE(sold_qty,0) as sold_qty " +
				   " ,m_locatorto_id,m_attributesetinstance_id,m_attributesetinstanceto_id,flock_to_no,COALESCE(egg_qty,0) as egg_qty,help " +
				   " from t_weeklydatatmp where Iscommit = 'N' AND cast(week_startdate as date) > '2021-12-31' ::date "+ 
				   " AND name not like 'Meat-Growing'  "+ 
				   //" and name not like 'Egg Grading'  "+ 
				   " AND flock_no not like 'C%'" + 
				   //" AND flock_no = '2068' " +
				   " Order by week_startdate desc"); 
		log.fine("SQL=" + sql.toString());
		System.out.println("SQL=" + sql.toString());
		try
		{
			 pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			 rs = pstmt.executeQuery();
			while(rs.next())
			{
				count = count  + 1;
				PreparedStatement pstmt1 = null;
				ResultSet rs1 = null;
				if(count > 20000)
				{
					if (rs1!= null)
					{
						rs1.close();
						rs1 = null;
					}
					if (pstmt1!= null)
					{
						pstmt1.close();
						pstmt1 = null;
					}
					break;
				}
				String flock_no = rs.getString(1);
				int m_locator_id = rs.getInt(3);
				Timestamp week_startdate = rs.getTimestamp(6);
				BigDecimal bird_qty = rs.getBigDecimal(2);
				int t_weeklydatatmp_id = rs.getInt(7);
				String name = rs.getString(8);
				BigDecimal sold_qty = rs.getBigDecimal(9);
				int m_locatorto_id = rs.getInt(10);
				String flock_to_no = rs.getString(13);
				boolean FoundData = true;
				BigDecimal EggQty = rs.getBigDecimal(14);
				int week_no  = 0;
				int T_Weeklydata_id = 0;
				String old_flock = null;
				if(rs.getString(15) != null)
				{
					week_no = Integer.parseInt(rs.getString(15));
					
				}
				
				//start,changed by priyanka,19june,2017
				old_flock = flock_no;
				
				/***added by priyanka,November 5,2019,Egg Grading**/
				X_T_WeeklyDataTmp weeklyTmp = new X_T_WeeklyDataTmp(Env.getCtx(), t_weeklydatatmp_id, get_TrxName());
				
				
				/***End**/
				//====================search t_weeklydata_id according to flock_no,m_locator_id=============//
				if(EggQty.compareTo(Env.ZERO)==0 || name.contains("Egg Grading"))
				{
					sql = new StringBuffer("");
					sql.append(" Select t_weeklydata_id,week_startdate,flock_no,week_no,m_locator_id" +
							   " from t_weeklydata where flock_no = '"+flock_no+"' " +
							   " and m_locator_id = '"+m_locator_id+"' " +
							   " and '"+week_startdate+"' between week_startdate and week_startdate+interval '6' day");
					
					log.fine("SQL=" + sql.toString());
					
					
					//============================update t_weeklydata table records with internal use===========//
					pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
					rs1 = pstmt1.executeQuery();
					if(rs1.next())	
					{
						T_Weeklydata_id = rs1.getInt(1);
					}
					if((name.contains("Movement") && EggQty.compareTo(Env.ZERO)==0) || name.contains("Egg Grading"))
					{
						if(T_Weeklydata_id == 0 && is_commit == true )
						{	
							//==============for shipment and movement merge==============//
							FoundData = false;
							m_locator_id = m_locatorto_id;
							flock_no = flock_to_no;
							if(rs1 != null)
							{
								rs1 = null;
							}
							
							//====================search t_weeklydata_id according to flock_no,m_locator_id=============//
							sql = new StringBuffer("");
							sql.append(" Select t_weeklydata_id,week_startdate,flock_no,week_no,m_locator_id" +
									   " from t_weeklydata where flock_no = '"+flock_no+"' " +
									   " and m_locator_id = '"+m_locator_id+"' " +
									   " and '"+week_startdate+"' between week_startdate and week_startdate+interval '6' day ");
							
							log.fine("SQL=" + sql.toString());
							pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
							rs1 = pstmt1.executeQuery();
							if(rs1.next())	
							{
								T_Weeklydata_id = rs1.getInt(1);
							}
						}
						
						}
				}
				
				
				if(EggQty.compareTo(Env.ZERO)==1 && !name.contains("Egg Grading"))
				{
					sql = new StringBuffer("");
					sql.append(" select t_weeklydata_id " +
							   " from t_weeklydata where flock_no = '"+flock_no+"' " +
							   " and week_no = '"+week_no+"' " +
							   " ");
					
					log.fine("SQL=" + sql.toString());
					pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
					rs1 = pstmt1.executeQuery();
					if(rs1.next())	
					{
						T_Weeklydata_id = rs1.getInt(1);
					}
					
				}

				//===== 'rs1 != null &&' is added by Shusmita on 28 Feb 2016 to avoid null pointer exception 
				if( T_Weeklydata_id != 0 && is_commit == true )
				{
					X_T_WeeklyData WeeklyData1 = null;
					
					X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_Weeklydata_id,get_TrxName());
					if(rs.getInt(5)== 1 || rs.getInt(5)== 5 || rs.getInt(5)== 0)
					{
						//==================================FLF=============================================//
						WeeklyData.setFLF_M_Product_ID(rs.getInt(4));
						
						//=========================update mortality from internal use=======================//
						if(name.contains("Internal Use"))
							WeeklyData.setFLF_Mortality(WeeklyData.getFLF_Mortality().add(bird_qty));
						
						//=========================update sold qty from meat category=======================// 
						if(name.contains("Meat"))
							WeeklyData.setFLF_SoldQty(WeeklyData.getFLF_SoldQty().add(sold_qty));
						
						if(name.contains("Movement"))
						{
							//WeeklyData.setFLF_SoldQty(WeeklyData.getFLF_SoldQty().add(sold_qty));
							
							if(EggQty.compareTo(Env.ZERO)==1)
							{
								WeeklyData.setSetterEggQty(WeeklyData.getSetterEggQty().add(EggQty));
								
							}
								
								
							
							if(FoundData == false)
							{
								if(bird_qty.compareTo(Env.ZERO)==1)
									WeeklyData.setFLF_PurchaseQty(WeeklyData.getFLF_PurchaseQty().add(bird_qty));
								
							}
							else
							{
							
								WeeklyData.setFLF_SoldQty(WeeklyData.getFLF_SoldQty().add(bird_qty));
								sql = new StringBuffer("");
								sql.append(" Select t_weeklydata_id,week_startdate,flock_no,week_no,m_locator_id" +
									   " from t_weeklydata where flock_no = '"+flock_to_no+"' " +
									   " and m_locator_id = '"+m_locatorto_id+"' " +
									   " and '"+week_startdate+"' between week_startdate and week_startdate+interval '6' day");
							
								log.fine("SQL=" + sql.toString());
								PreparedStatement pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
								ResultSet rs2 = pstmt2.executeQuery();
								while(rs2.next())
								{
									WeeklyData1 = new X_T_WeeklyData(Env.getCtx(),rs2.getInt(1),get_TrxName());
									
									//changed by priyanka,19june,2017
									if(!old_flock.equals(flock_to_no))
									{
										WeeklyData1.setFLF_PurchaseQty(WeeklyData1.getFLF_PurchaseQty().add(bird_qty));
									}
									else
									{
										WeeklyData1.setFLF_PurchaseQty(bird_qty);
									}
								
								}
							}
							
							
						}
						if(name.contains("Shipment"))
						{
							WeeklyData.setFLF_SoldQty(WeeklyData.getFLF_SoldQty().add(sold_qty));
							
						}
						if(name.contains("Egg Grading"))
						{
							WeeklyData.setA_HatchedEggQty(WeeklyData.getA_HatchedEggQty().add(weeklyTmp.getA_HatchedEggQty()));
							WeeklyData.setB_HatchedEggQty(WeeklyData.getB_HatchedEggQty().add(weeklyTmp.getB_HatchedEggQty()));
						}
						
						
					}
					else if(rs.getInt(5)== 2 || rs.getInt(5)== 6)
					{
						//==================================FLM=============================================//
						WeeklyData.setFLM_M_Product_ID(rs.getInt(4));
						//=========================update mortality from internal use=======================//
						if(name.contains("Internal Use"))
							WeeklyData.setFLM_Mortality(WeeklyData.getFLM_Mortality().add(bird_qty));
						
						//=========================update sold qty from meat category=======================// 
						if(name.contains("Meat"))
							WeeklyData.setFLM_SoldQty(WeeklyData.getFLM_SoldQty().add(sold_qty));
						
						if(name.contains("Movement"))
						{
							
							if(EggQty.compareTo(Env.ZERO)==1)
							{
								WeeklyData.setSetterEggQty(WeeklyData.getSetterEggQty().add(EggQty));
								
							}
							
							
							//if(EggQty.compareTo(Env.ZERO)==1)
							//	WeeklyData.setSetterEggQty(WeeklyData.getEggQty().add(EggQty));
							
							if(FoundData == false)
							{
								if(bird_qty.compareTo(Env.ZERO)==1)
									WeeklyData.setFLM_PurchaseQty(WeeklyData.getFLM_PurchaseQty().add(bird_qty));
								
							}
							else
							{
								WeeklyData.setFLM_SoldQty(WeeklyData.getFLM_SoldQty().add(bird_qty));
								
								sql = new StringBuffer("");
								sql.append(" Select t_weeklydata_id,week_startdate,flock_no,week_no,m_locator_id" +
										   " from t_weeklydata where flock_no = '"+flock_to_no+"' " +
										   " and m_locator_id = '"+m_locatorto_id+"' " +
										   " and '"+week_startdate+"' between week_startdate and week_startdate+interval '6' day");
								
								log.fine("SQL=" + sql.toString());
								PreparedStatement pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
								ResultSet rs2 = pstmt2.executeQuery();
								while(rs2.next())
								{
									WeeklyData1 = new X_T_WeeklyData(Env.getCtx(),rs2.getInt(1),get_TrxName());
									//changed by priyanka,19june,2017
									if(!old_flock.equals(flock_to_no))
									{
										WeeklyData1.setFLM_PurchaseQty(WeeklyData1.getFLM_PurchaseQty().add(bird_qty));
									}
									else
									{
										WeeklyData1.setFLM_PurchaseQty(bird_qty);
									}
								}

							}
						}
						
						if(name.contains("Shipment"))
						{
							WeeklyData.setFLM_SoldQty(WeeklyData.getFLM_SoldQty().add(sold_qty));
							
						}
						
						if(name.contains("Egg Grading"))
						{
							WeeklyData.setA_HatchedEggQty(WeeklyData.getA_HatchedEggQty().add(weeklyTmp.getA_HatchedEggQty()));
							WeeklyData.setB_HatchedEggQty(WeeklyData.getB_HatchedEggQty().add(weeklyTmp.getB_HatchedEggQty()));
						}
						
					
					}
					else if(rs.getInt(5)== 3)
					{
						
						//==================================MLF=============================================//
						WeeklyData.setMLF_M_Product_ID(rs.getInt(4));
						
						//=========================update mortality from internal use=======================//
						if(name.contains("Internal Use"))
							WeeklyData.setMLF_Mortality(WeeklyData.getMLF_Mortality().add(bird_qty));
						
						//=========================update sold qty from meat category=======================// 
						if(name.contains("Meat"))
							WeeklyData.setMLF_SoldQty(WeeklyData.getMLF_SoldQty().add(sold_qty));
						
						if(name.contains("Movement"))
						{
							if(EggQty.compareTo(Env.ZERO)==1)
							{
								WeeklyData.setSetterEggQty(WeeklyData.getSetterEggQty().add(EggQty));
								
							}
							
							
							//if(EggQty.compareTo(Env.ZERO)==1)
							//	WeeklyData.setSetterEggQty(WeeklyData.getEggQty().add(EggQty));
							
							if(FoundData == false)
							{
								if(bird_qty.compareTo(Env.ZERO)==1)
									WeeklyData.setMLF_PurchaseQty(WeeklyData.getFLF_SoldQty().add(bird_qty));
								
							}
							else
							{
							
								WeeklyData.setMLF_SoldQty(WeeklyData.getMLF_SoldQty().add(bird_qty));
								sql = new StringBuffer("");
								sql.append(" Select t_weeklydata_id,week_startdate,flock_no,week_no,m_locator_id" +
									   " from t_weeklydata where flock_no = '"+flock_to_no+"' " +
									   " and m_locator_id = '"+m_locatorto_id+"' " +
									   " and '"+week_startdate+"' between week_startdate and week_startdate+interval '6' day");
							
								log.fine("SQL=" + sql.toString());
								PreparedStatement pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
								ResultSet rs2 = pstmt2.executeQuery();
								while(rs2.next())
								{
									WeeklyData1 = new X_T_WeeklyData(Env.getCtx(),rs2.getInt(1),get_TrxName());
									//changed by priyanka,19june,2017
									if(!old_flock.equals(flock_to_no))
									{
										WeeklyData1.setMLF_PurchaseQty(WeeklyData1.getMLF_PurchaseQty().add(bird_qty));
									}
									else
									{
										WeeklyData1.setMLF_PurchaseQty(bird_qty);
									}
								}
							
								//WeeklyData.setMLF_PurchaseQty(WeeklyData.getMLF_PurchaseQty().add(bird_qty));
							
							}
						}
						
						if(name.contains("Shipment"))
						{
							WeeklyData.setMLF_SoldQty(WeeklyData.getMLF_SoldQty().add(sold_qty));
							
						}
						
						if(name.contains("Egg Grading"))
						{
							WeeklyData.setA_HatchedEggQty(WeeklyData.getA_HatchedEggQty().add(weeklyTmp.getA_HatchedEggQty()));
							WeeklyData.setB_HatchedEggQty(WeeklyData.getB_HatchedEggQty().add(weeklyTmp.getB_HatchedEggQty()));
						}
						
					}
					else if(rs.getInt(5)== 4)
					{
						//==================================MLM=============================================//
						WeeklyData.setMLM_M_Product_ID(rs.getInt(4));
						
						//=========================update mortality from internal use=======================//
						if(name.contains("Internal Use"))
							WeeklyData.setMLM_Mortality(WeeklyData.getMLM_Mortality().add(bird_qty));
						
						//=========================update sold qty from meat category=======================// 
						if(name.contains("Meat"))
							WeeklyData.setMLM_SoldQty(WeeklyData.getMLM_SoldQty().add(sold_qty));
						
						if(name.contains("Movement"))
						{
							if(EggQty.compareTo(Env.ZERO)==1)
							{
								WeeklyData.setSetterEggQty(WeeklyData.getSetterEggQty().add(EggQty));
								
							}
							
							
							//if(EggQty.compareTo(Env.ZERO)==1)
							//	WeeklyData.setSetterEggQty(WeeklyData.getEggQty().add(EggQty));
							
							
							if(FoundData == false)
							{
								if(bird_qty.compareTo(Env.ZERO)==1)
									WeeklyData.setMLM_PurchaseQty(WeeklyData.getMLM_PurchaseQty().add(bird_qty));
								
							}
							else
							{
								WeeklyData.setMLM_SoldQty(WeeklyData.getMLM_SoldQty().add(bird_qty));
								
								sql = new StringBuffer("");
								sql.append(" Select t_weeklydata_id,week_startdate,flock_no,week_no,m_locator_id" +
										   " from t_weeklydata where flock_no = '"+flock_to_no+"' " +
										   " and m_locator_id = '"+m_locatorto_id+"' " +
										   " and '"+week_startdate+"' between week_startdate and week_startdate+interval '6' day");
								
								log.fine("SQL=" + sql.toString());
								PreparedStatement pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
								ResultSet rs2 = pstmt2.executeQuery();
								while(rs2.next())
								{
									WeeklyData1 = new X_T_WeeklyData(Env.getCtx(),rs2.getInt(1),get_TrxName());
									WeeklyData1 = new X_T_WeeklyData(Env.getCtx(),rs2.getInt(1),get_TrxName());
									//changed by priyanka,19june,2017
									if(!old_flock.equals(flock_to_no))
									{
										WeeklyData1.setMLM_PurchaseQty(WeeklyData1.getMLM_PurchaseQty().add(bird_qty));
									}
									else
									{
										WeeklyData1.setMLM_PurchaseQty(bird_qty);
									}
								}
								
							}
							

							
						}
						
						if(name.contains("Shipment"))
						{
							WeeklyData.setMLM_SoldQty(WeeklyData.getMLM_SoldQty().add(sold_qty));
							
						}
						
						if(name.contains("Egg Grading"))
						{
							WeeklyData.setA_HatchedEggQty(WeeklyData.getA_HatchedEggQty().add(weeklyTmp.getA_HatchedEggQty()));
							WeeklyData.setB_HatchedEggQty(WeeklyData.getB_HatchedEggQty().add(weeklyTmp.getB_HatchedEggQty()));
						}
						
					}
					
					Boolean is_save = WeeklyData.save();
					if(is_save==false)
					{
						is_commit = false;
					}
					else
					{
						X_T_WeeklyDataTmp WeeklyDatatmp = new X_T_WeeklyDataTmp(Env.getCtx(),t_weeklydatatmp_id,get_TrxName());
						WeeklyDatatmp.setiscommit(true);//=========update temp table===============//
						
						if(!WeeklyDatatmp.save()){
							is_commit = false;
						}
						else
						{
							if(WeeklyData1 != null)
							{
								if(!WeeklyData1.save())
								{
									is_commit = false;
								}
							}
						}
						
						
					}
					
				}
				//pstmt1.close();
				//rs1.close();
				

				if (rs1!= null)
				{
					rs1.close();
					rs1 = null;
				}
				if (pstmt1!= null)
				{
					pstmt1.close();
					pstmt1 = null;
				}
				
			}

			
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, e.getMessage(), e);
			is_commit = false;
			return "@Error@";	
			
		}
		finally
		{
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
		}
		
		
		return "";
	}
	
	
	/**
	 * 
	 * This Process return String
	 * This block processes data for production plan bird category product
	 * table at T_weeklydata
	 * @return String
	 * @throws Exception
	 */
	private String SaveBirdInfo(Vector productionLine,String flock,int m_locator_id ,int ad_org_id, Timestamp movementDate) throws Exception 
	{
		int T_WeeklyData_ID = 0; 
		int week_no = (Integer)productionLine.get(2);
		
		String product_value=(String)productionLine.get(14);
		
		String birdType = (String)productionLine.get(1);
		
		String category = (String)productionLine.get(12);
		
		int FLF_productId = 0;
		int FLM_productId = 0;
		int MLF_productId = 0;
		int MLM_productId = 0;
		
		BigDecimal FLF_bird_qty  = Env.ZERO;
		BigDecimal FLM_bird_qty = Env.ZERO;
		BigDecimal MLF_bird_qty = Env.ZERO;
		BigDecimal MLM_bird_qty = Env.ZERO;
		
		BigDecimal FLF_feed_consmtn  = Env.ZERO;
		BigDecimal FLM_feed_consmtn =  Env.ZERO;
		BigDecimal MLF_feed_consmtn =  Env.ZERO;
		BigDecimal MLM_feed_consmtn =  Env.ZERO;
		
		BigDecimal FLF_Uniformity = Env.ZERO;
		BigDecimal FLM_Uniformity = Env.ZERO;
		BigDecimal MLF_Uniformity = Env.ZERO;
		BigDecimal MLM_Uniformity = Env.ZERO;
		
		
		BigDecimal FLF_bdywgt = Env.ZERO;
		BigDecimal FLM_bdywgt = Env.ZERO;
		BigDecimal MLF_bdywgt = Env.ZERO;
		BigDecimal MLM_bdywgt = Env.ZERO;
		
		BigDecimal FLF_mortality_qty = Env.ZERO;
		BigDecimal FLM_mortality_qty = Env.ZERO;
		BigDecimal MLF_mortality_qty = Env.ZERO;
		BigDecimal MLM_mortality_qty = Env.ZERO;
		
		BigDecimal FLF_sold_qty = Env.ZERO;
		BigDecimal FLM_sold_qty = Env.ZERO;
		BigDecimal MLF_sold_qty = Env.ZERO;
		BigDecimal MLM_sold_qty = Env.ZERO; 

		
		if(birdType.equals("FLF"))
		{
			if(!category.contains("Meat"))
			{
				FLF_productId = (Integer)productionLine.get(15);
				FLF_bird_qty = (BigDecimal)productionLine.get(3);
				FLF_feed_consmtn = (BigDecimal)productionLine.get(7);
				FLF_Uniformity = (BigDecimal)productionLine.get(10);
				FLF_bdywgt = (BigDecimal)productionLine.get(9);
				FLF_mortality_qty = (BigDecimal)productionLine.get(4);
				FLF_sold_qty = (BigDecimal)productionLine.get(5);
			}
			else
			{
				FLF_productId = (Integer)productionLine.get(15);
				FLF_sold_qty = (BigDecimal)productionLine.get(3);
				
			}
		}
		else if(birdType.equals("FLM"))
		{
			if(!category.contains("Meat"))
			{
				FLM_productId = (Integer)productionLine.get(15);
				FLM_bird_qty = (BigDecimal)productionLine.get(3);
				FLM_feed_consmtn = (BigDecimal)productionLine.get(7);
				FLM_Uniformity = (BigDecimal)productionLine.get(10);
				FLM_bdywgt = (BigDecimal)productionLine.get(9);
				FLM_mortality_qty = (BigDecimal)productionLine.get(4);
				FLM_sold_qty = (BigDecimal)productionLine.get(5);
			}
			else
			{
				FLM_productId = (Integer)productionLine.get(15);
				FLM_sold_qty = (BigDecimal)productionLine.get(3);
			}
			
		}
		else if(birdType.equals("MLM"))
		{
			if(!category.contains("Meat"))
			{
				MLM_productId = (Integer)productionLine.get(15);
				MLM_bird_qty = (BigDecimal)productionLine.get(3);
				MLM_feed_consmtn = (BigDecimal)productionLine.get(7);
				MLM_Uniformity = (BigDecimal)productionLine.get(10);
				MLM_bdywgt = (BigDecimal)productionLine.get(9);
				MLM_mortality_qty = (BigDecimal)productionLine.get(4);
				MLM_sold_qty = (BigDecimal)productionLine.get(5);
			}
			else
			{
				MLM_productId = (Integer)productionLine.get(15);
				MLM_sold_qty = (BigDecimal)productionLine.get(3);
			}
		}
		if(birdType.equals("MLF"))
		{
			if(!category.contains("Meat"))
			{
				MLF_productId = (Integer)productionLine.get(15);
				MLF_bird_qty = (BigDecimal)productionLine.get(3);
				MLF_feed_consmtn = (BigDecimal)productionLine.get(7);
				MLF_Uniformity = (BigDecimal)productionLine.get(10);
				MLF_bdywgt = (BigDecimal)productionLine.get(9);
				MLF_mortality_qty = (BigDecimal)productionLine.get(4);
				MLF_sold_qty = (BigDecimal)productionLine.get(5);
			}
			else
			{
				MLF_productId = (Integer)productionLine.get(15);
				MLF_sold_qty = (BigDecimal)productionLine.get(3);
			}
		}
		
		

		//BigDecimal Hatched_egg_qty = Env.ZERO; 
		
		
		
		
		BigDecimal Egg_qty = Env.ZERO;
		
		
		
		//===========================change for hatching,start============================//
						
		StringBuffer sql = new StringBuffer("");
		sql.append(" select T_WeeklyData_ID from T_WeeklyData"+
				   " where flock_no = '"+flock+"' and week_no = '"+week_no+"' "+
				   " and m_locator_id = '"+m_locator_id+"' ");
		log.fine("SQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while(rs.next() && is_commit == true)
			{
				T_WeeklyData_ID = rs.getInt(1);
				
				//===================== For Updating Existing Entry in T_WeeklyData Table =====================

				X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_WeeklyData_ID,get_TrxName());
				
				
				/*
				if(WeeklyData.isAdult() != true && product_value.endsWith("999") && !category.contains("Meat"))
				{
					WeeklyData.setIsAdult(true);
				}
				*/
				
				//if(WeeklyData.getWeek_StartDate().before(movementDate))
				if(movementDate.before(WeeklyData.getWeek_StartDate()))
				{
					WeeklyData.setWeek_StartDate(movementDate);
				}
				
				
				//============================day update of week===========================//
				WeeklyData.setday_count(WeeklyData.getday_count()+1);

				if(FLF_productId != 0)
				{
					WeeklyData.setFLF_M_Product_ID(FLF_productId);
					if(FLF_bird_qty.compareTo(WeeklyData.getFLF_BirdQty()) < 0 || WeeklyData.getFLF_BirdQty().compareTo(Env.ZERO)==0){
						WeeklyData.setFLF_BirdQty(FLF_bird_qty);	
					}
					
					//added by priyanka,Dec30
					if(FLF_bird_qty.compareTo(WeeklyData.getFLF_OpeningQty()) < 1 || WeeklyData.getFLF_OpeningQty().compareTo(Env.ZERO)==0){
						//WeeklyData.setFLF_BirdQty(FLF_bird_qty);
						WeeklyData.setFLF_OpeningQty(FLF_bird_qty);
					}
					
					
					
					//////////////////////bodyweight heighest///////////////////
					if(FLF_bdywgt.compareTo(WeeklyData.getFLF_BodyWeight()) == 1 || WeeklyData.getFLF_BodyWeight().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setFLF_BodyWeight(FLF_bdywgt);
					}		
					
					//////////////////////Uniformity heighest///////////////////
					if(FLF_Uniformity.compareTo(WeeklyData.getFLF_Uniformity()) == 1 || WeeklyData.getFLF_Uniformity().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setFLF_Uniformity(FLF_Uniformity);
					}
					
					WeeklyData.setFLF_TotalBirdQty(FLF_bird_qty.add(WeeklyData.getFLF_TotalBirdQty()));
					WeeklyData.setFLF_Feedconsumption(FLF_feed_consmtn.add(WeeklyData.getFLF_Feedconsumption()));
					WeeklyData.setFLF_Mortality(FLF_mortality_qty.add(WeeklyData.getFLF_Mortality()));
					WeeklyData.setFLF_SoldQty(FLF_sold_qty.add(WeeklyData.getFLF_SoldQty()));
					//System.out.println(WeeklyData.getFLF_Mortality());
				}
				if(FLM_productId != 0)
				{
					WeeklyData.setFLM_M_Product_ID(FLM_productId);
					if(FLM_bird_qty.compareTo(WeeklyData.getFLM_BirdQty()) < 0 || WeeklyData.getFLM_BirdQty().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setFLM_BirdQty(FLM_bird_qty);	
						
						
					}
					
					//DEC 30
					if(FLM_bird_qty.compareTo(WeeklyData.getFLM_OpeningQty()) < 0 || WeeklyData.getFLM_OpeningQty().compareTo(Env.ZERO)==0)
					{
						//WeeklyData.setFLM_BirdQty(FLM_bird_qty);	
						
						WeeklyData.setFLM_OpeningQty(FLM_bird_qty);
					}
					
					
					//////////////////////bodyweight heighest///////////////////
					if(FLM_bdywgt.compareTo(WeeklyData.getFLM_BodyWeight()) == 1 || WeeklyData.getFLM_BodyWeight().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setFLM_BodyWeight(FLM_bdywgt);
					}		
					
					//////////////////////Uniformity heighest///////////////////
					if(FLM_Uniformity.compareTo(WeeklyData.getFLM_Uniformity()) == 1 || WeeklyData.getFLM_Uniformity().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setFLM_Uniformity(FLM_Uniformity);
					}
					
					WeeklyData.setFLM_TotalBirdQty(FLM_bird_qty.add(WeeklyData.getFLM_TotalBirdQty()));
					WeeklyData.setFLM_Feedconsumption(FLM_feed_consmtn.add(WeeklyData.getFLM_Feedconsumption()));
					WeeklyData.setFLM_Mortality(FLM_mortality_qty.add(WeeklyData.getFLM_Mortality()));
					WeeklyData.setFLM_SoldQty(FLM_sold_qty.add(WeeklyData.getFLM_SoldQty()));
				}
				if(MLF_productId != 0)
				{
					WeeklyData.setMLF_M_Product_ID(MLF_productId);
					if(MLF_bird_qty.compareTo(WeeklyData.getMLF_BirdQty()) < 0 || WeeklyData.getMLF_BirdQty().compareTo(Env.ZERO)==0){
						
						WeeklyData.setMLF_BirdQty(MLF_bird_qty);	
						
					}
					
					//////////////////////bodyweight heighest///////////////////
					if(MLF_bdywgt.compareTo(WeeklyData.getMLF_BodyWeight()) == 1 || WeeklyData.getMLF_BodyWeight().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setMLF_BodyWeight(MLF_bdywgt);
					}		
					
					//////////////////////Uniformity heighest///////////////////
					if(MLF_Uniformity.compareTo(WeeklyData.getMLF_Uniformity()) == 1 || WeeklyData.getMLF_Uniformity().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setMLF_Uniformity(MLF_Uniformity);
					}
			
					WeeklyData.setMLF_TotalBirdQty(MLF_bird_qty.add(WeeklyData.getMLF_TotalBirdQty()));
					WeeklyData.setMLF_Feedconsumption(MLF_feed_consmtn.add(WeeklyData.getMLF_Feedconsumption()));
					WeeklyData.setMLF_Mortality(MLF_mortality_qty.add(WeeklyData.getMLF_Mortality()));
					WeeklyData.setMLF_SoldQty(MLF_sold_qty.add(WeeklyData.getMLF_SoldQty()));
				}
				if(MLM_productId != 0)
				{
					WeeklyData.setMLM_M_Product_ID(MLM_productId);
					if(MLM_bird_qty.compareTo(WeeklyData.getMLM_BirdQty()) < 0 || WeeklyData.getMLM_BirdQty().compareTo(Env.ZERO)==0){
						
						WeeklyData.setMLM_BirdQty(MLM_bird_qty);	
					
					}
					
					//////////////////////bodyweight heighest///////////////////
					if(MLM_bdywgt.compareTo(WeeklyData.getMLM_BodyWeight()) == 1 || WeeklyData.getMLM_BodyWeight().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setMLM_BodyWeight(MLM_bdywgt);
					}		
					
					//////////////////////Uniformity heighest///////////////////
					if(MLM_Uniformity.compareTo(WeeklyData.getMLM_Uniformity()) == 1 || WeeklyData.getMLM_Uniformity().compareTo(Env.ZERO)==0)
					{
						WeeklyData.setMLM_Uniformity(MLM_Uniformity);
					}
					
					
					WeeklyData.setMLM_TotalBirdQty(MLM_bird_qty.add(WeeklyData.getMLM_TotalBirdQty()));
					WeeklyData.setMLM_Feedconsumption(MLM_feed_consmtn.add(WeeklyData.getMLM_Feedconsumption()));
					WeeklyData.setMLM_Mortality(MLM_mortality_qty.add(WeeklyData.getMLM_Mortality()));
					WeeklyData.setMLM_SoldQty(MLM_sold_qty.add(WeeklyData.getMLM_SoldQty()));
				}
				
				
				Boolean is_save = WeeklyData.save();
					
				if(is_save==false){
						is_commit = false;
						
						info=info+" Could not Update in T_WeeklyData for [ Locator ID : "+m_locator_id+" flock : "+flock+" Week :"+week_no+ " ]";
				}
				
				
			}
			
			//===================== For New Entry in T_WeeklyData Table =====================
			
			if(T_WeeklyData_ID == 0 && is_commit == true)
			{
				X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_WeeklyData_ID,get_TrxName());

				
				WeeklyData.setAD_Org_ID(ad_org_id);
				WeeklyData.setM_Locator_ID(m_locator_id);
				WeeklyData.setflock_no(flock);
				WeeklyData.setWeek_No(week_no);
				WeeklyData.setWeek_StartDate(movementDate);

				//====================== For FLF Product =================
				WeeklyData.setFLF_M_Product_ID(FLF_productId);
				WeeklyData.setFLF_BirdQty(FLF_bird_qty);
				WeeklyData.setFLF_BodyWeight(FLF_bdywgt);
				WeeklyData.setFLF_Feedconsumption(FLF_feed_consmtn);
				WeeklyData.setFLF_Mortality(FLF_mortality_qty);
				WeeklyData.setFLF_Uniformity(FLF_Uniformity);
				WeeklyData.setFLF_TotalBirdQty(FLF_bird_qty);
				WeeklyData.setFLF_SoldQty(FLF_sold_qty);

				//====================== For FLM Product =================
				WeeklyData.setFLM_M_Product_ID(FLM_productId);
				WeeklyData.setFLM_BirdQty(FLM_bird_qty);
				WeeklyData.setFLM_BodyWeight(FLM_bdywgt);
				WeeklyData.setFLM_Feedconsumption(FLM_feed_consmtn);
				WeeklyData.setFLM_Mortality(FLM_mortality_qty);
				WeeklyData.setFLM_Uniformity(FLM_Uniformity);
				WeeklyData.setFLM_TotalBirdQty(FLM_bird_qty);
				WeeklyData.setFLM_SoldQty(FLM_sold_qty);
				
				//====================== For MLF Product =================
				WeeklyData.setMLF_M_Product_ID(MLF_productId);
				WeeklyData.setMLF_BirdQty(MLF_bird_qty);
				WeeklyData.setMLF_BodyWeight(MLF_bdywgt);
				WeeklyData.setMLF_Feedconsumption(MLF_feed_consmtn);
				WeeklyData.setMLF_Mortality(MLF_mortality_qty);
				WeeklyData.setMLF_Uniformity(MLF_Uniformity);
				WeeklyData.setMLF_TotalBirdQty(MLF_bird_qty);
				WeeklyData.setMLF_SoldQty(MLF_sold_qty);
				
				//====================== For MLM Product =================
				WeeklyData.setMLM_M_Product_ID(MLM_productId);
				WeeklyData.setMLM_BirdQty(MLM_bird_qty);
				WeeklyData.setMLM_BodyWeight(MLM_bdywgt);
				WeeklyData.setMLM_Feedconsumption(MLM_feed_consmtn);
				WeeklyData.setMLM_Mortality(MLM_mortality_qty);
				WeeklyData.setMLM_Uniformity(MLM_Uniformity);
				WeeklyData.setMLM_TotalBirdQty(MLM_bird_qty);
				WeeklyData.setMLM_SoldQty(MLM_sold_qty);
				
				//========================Day count of week================
				WeeklyData.setday_count(1);
				
				//========================Hatched Egg Qty================
				//WeeklyData.setHatched_EggQty(Hatched_egg_qty);
				//WeeklyData.setHatched_Egg_M_Product_ID(Hatched_Egg_productId);
				//WeeklyData.setEggQty(Egg_qty);
				WeeklyData.setDescription("STD Costing");
				//WeeklyData.setMHatched_EggQty(m_chicksqty);
				//WeeklyData.setM_EggQty(m_eggqty);
				
				//if(week_no == 28)
				//{
				Boolean is_save = WeeklyData.save();
				
				if(is_save==false){
					is_commit = false;
					info=info+" Could not Save in T_WeeklyData for [ Locator ID : "+m_locator_id+" flock : "+flock+" Week :"+week_no+" ]";
					log.warning(""+info);
					
				}
				else{
					count=count+1;
					
					
				}
				//}
				
			}
			if(is_commit == true)
			{
				X_T_ProductionData proData = new X_T_ProductionData(Env.getCtx(), (Integer)productionLine.get(11) ,get_TrxName());
				
				boolean IsCalculated = true;
				proData.setIsCalculated(IsCalculated);
				if(!proData.save())
				{
					is_commit = false;
				}
				/*
				else
				{
					processedData = processedData + 1;
				}
				*/
				
			}
			
			rs.close();
			pstmt.close();	
			
			processedData = processedData + 1;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			is_commit = false;	
			return "@Error@";	
		}
		return "";
		
	}

	
	private ArrayList GetEggQty(int m_productionplan_ID) {
		// TODO Auto-generated method stub
		
		
		ArrayList Eggdata =new ArrayList();
		String Description = null;
		StringBuffer sql = new StringBuffer("");
		sql.append(" select movementqty,m_product_id, "+
				   " CAST(split_part(attr.description,'_',1) as varchar) as flock "+
				   " from m_productionline as mpl "+
				   " join m_attributesetinstance as attr on  "+
				   " (attr.m_attributesetinstance_id = mpl.m_attributesetinstance_id) "+
				   " where m_productionplan_id  = '"+m_productionplan_ID+"' "+
				   " and movementqty < 0 ");
		
		log.fine("SQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				
				line.add(rs.getBigDecimal(1));					//=================movementqty
				line.add(rs.getInt(2));							//=================m_product_id
				line.add(rs.getString(3));						//=================flock
				
				Eggdata.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		
		return Eggdata;
	}


	private String GetAge(Date movement_Date, String flock) {
		// TODO Auto-generated method stub
		
		String Description = null;
		StringBuffer sql = new StringBuffer("");
		sql.append(" select case when ((pcat.name like ('%Meat%') or pcat1.name like ('Bird')) "+
				   " and pl.movementqty < 0)  then  att.description "+
				   " when (pcat_parent1.name in ('Egg','Bird')  and pl.movementqty > 0 ) then "+
				   " att.description  else null end as description1 "+
				   " from m_production p "+
				   " join m_productionplan pp on (p.m_production_id=pp.m_production_id) "+
				   " join m_productionline pl on (pp.m_productionplan_id=pl.m_productionplan_id) "+
				   " LEFT join m_attributesetinstance att on (att.m_attributesetinstance_id=pl.m_attributesetinstance_id) "+
				   " join m_product prod on (prod.m_product_id=pp.m_product_id) "+
				   " join m_product_category pcat on (prod.m_product_category_id=pcat.m_product_category_id) "+
				   " left join m_product_category pcat_parent1 on (pcat_parent1.m_product_category_id=pcat.m_product_category_parent_id) "+
				   " left join m_product prod1 on (prod1.m_product_id=pl.m_product_id) "+
				   " left join m_product_category pcat1 "+
				   " on (prod1.m_product_category_id=pcat1.m_product_category_id) "+
				   " left join m_product_category pcat_parent "+
				   " on (pcat_parent.m_product_category_id=pcat1.m_product_category_id) " +
				   " where CAST(split_part(att.description,'_',1)as varchar) = '"+flock+"' " +
				   " and cast(movementdate as date) = '"+movement_Date+"' " +
				   " and ((pcat_parent1.name in ('Egg') and pl.movementqty > 0 )) " +
				   " and  p.processed = 'Y' ");
		
		log.fine("SQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if(rs.next())
			{
				
				Description = rs.getString(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (Exception e)
		{
			return null;
		}
		return Description;
		
	}


	private Date getMovementDate(int m_productionplan_ID) throws SQLException {
		// TODO Auto-generated method stub
		
		PreparedStatement pstmt =null;
		ResultSet rs = null;
		
		Date movement_date = null;
		StringBuffer sql = new StringBuffer("");
		sql.append(" select case when upper(pcat1.name) like '%EGG%' then mta.description "+
				   " end as description, "+
				   " case when upper(pcat1.name) like '%EGG%' then "+
				   " to_date(split_part(mta.description,'_',8),'YYYY-MM-DD') end as movement_date "+
				   " from "+
				   " m_productionline as pl " +
				   " left join m_product prod1 on (prod1.m_product_id=pl.m_product_id) " +
				   " left join m_product_category pcat1 on (prod1.m_product_category_id=pcat1.m_product_category_id) " +
				   " left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat1.m_product_category_id) " +
				   " join m_attributesetinstance mta on (mta.m_attributesetinstance_id = pl.m_attributesetinstance_id)"+
				   " where m_productionplan_id = '"+m_productionplan_ID+"' and upper(pcat1.name) like '%EGG%'");
		log.fine("SQL=" + sql.toString());
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while(rs.next())
			{
				
				movement_date = rs.getDate(2);
			}
			
		}
		catch (Exception e)
		{
			movement_date = null;
		}
		finally
		{
			if(rs!= null)
				rs.close();
			if(pstmt!= null)
				pstmt.close();
			
		}
		return movement_date;
	}
	
	
	
	private String SaveHatchInfo(Vector productionLine,String flock,int m_locator_id ,int ad_org_id, Timestamp movementDate) throws Exception 
	{
		int T_WeeklyData_ID = 0;
		int week_no = 0;
		week_no = (Integer)productionLine.get(2);
		BigDecimal EggQty = Env.ZERO;
		
		EggQty = (BigDecimal)productionLine.get(18);
		int Egg_productId = (Integer)productionLine.get(15);
		
		String birdType = (String)productionLine.get(1);
		
		String category = (String)productionLine.get(12);
		String product_value=(String)productionLine.get(14);
		StringBuffer sql = new StringBuffer("");
		sql.append(" select T_WeeklyData_ID from T_WeeklyData"+
				   " where flock_no = '"+flock+"' and week_no = '"+week_no+"' "+
				   " and m_locator_id = '"+m_locator_id+"' ");
		log.fine("SQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while(rs.next() && is_commit == true)
			{
				T_WeeklyData_ID = rs.getInt(1);
				
				X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_WeeklyData_ID,get_TrxName());
				
				if(movementDate.before(WeeklyData.getWeek_StartDate()))
				{
					WeeklyData.setWeek_StartDate(movementDate);
				}
				
				if(EggQty.compareTo(Env.ZERO) == 1 && category.contains("Setter") && !birdType.contains("MProduction"))
				{
					WeeklyData.setSetterEggQty(WeeklyData.getSetterEggQty().add(EggQty));
					WeeklyData.setEgg_M_Product_ID(Egg_productId);
				}
				else if(EggQty.compareTo(Env.ZERO) == 1 && category.contains("Setter") && birdType.contains("MProduction"))
				{
					WeeklyData.setM_SetterEggQty(WeeklyData.getM_SetterEggQty().add(EggQty));
					WeeklyData.setEgg_M_Product_ID(Egg_productId);
				}
				
				
				
				if(category.contains("Chick") && !birdType.contains("MProduction"))
				{
					
					BigDecimal Hatched_egg_qty = (BigDecimal)productionLine.get(3);
					WeeklyData.setHatched_EggQty(Hatched_egg_qty.add(WeeklyData.getHatched_EggQty()));
					WeeklyData.setHatched_Egg_M_Product_ID(Egg_productId);
					
				}
				else if(category.contains("Chick") && birdType.contains("MProduction"))
				{
					BigDecimal Hatched_egg_qty = (BigDecimal)productionLine.get(3);
					WeeklyData.setMHatched_EggQty(Hatched_egg_qty.add(WeeklyData.getMHatched_EggQty()));
					WeeklyData.setHatched_Egg_M_Product_ID(Egg_productId);

				}
				
				Boolean is_save = WeeklyData.save();
				if(is_save==false){
					is_commit = false;
					info=info+" Could not Update in T_WeeklyData for [ Locator ID : "+m_locator_id+" flock : "+flock+" Week :"+week_no+"  ]";
					return "";
				}
				
				
			}
			
			//===================== For New Entry in T_WeeklyData Table =====================
			if (T_WeeklyData_ID == 0 && is_commit == true)
			{
				X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_WeeklyData_ID,get_TrxName());
				
				WeeklyData.setAD_Org_ID(ad_org_id);
				WeeklyData.setM_Locator_ID(m_locator_id);
				WeeklyData.setflock_no(flock);
				WeeklyData.setWeek_No(week_no);
				WeeklyData.setWeek_StartDate(movementDate);
				WeeklyData.setDescription("STD Costing");
				
				WeeklyData.setSetterEggQty(Env.ZERO);
				

				
				if(EggQty.compareTo(Env.ZERO) == 1 && category.contains("Setter") && !birdType.contains("MProduction"))
				{
					WeeklyData.setSetterEggQty(EggQty);
					WeeklyData.setEgg_M_Product_ID(Egg_productId);
				}
				else if(EggQty.compareTo(Env.ZERO) == 1 && category.contains("Setter") && birdType.contains("MProduction"))
				{
					WeeklyData.setM_SetterEggQty(EggQty);
					WeeklyData.setEgg_M_Product_ID(Egg_productId);
				}
				
				
				
				if(category.contains("Chick") && !birdType.contains("MProduction"))
				{
					
					BigDecimal Hatched_egg_qty = (BigDecimal)productionLine.get(3);
					WeeklyData.setHatched_EggQty(Hatched_egg_qty);
					WeeklyData.setHatched_Egg_M_Product_ID(Egg_productId);
					
				}
				else if(category.contains("Chick") && birdType.contains("MProduction"))
				{
					BigDecimal Hatched_egg_qty = (BigDecimal)productionLine.get(3);
					WeeklyData.setMHatched_EggQty(Hatched_egg_qty);
					WeeklyData.setHatched_Egg_M_Product_ID(Egg_productId);

				}
				
				
				Boolean is_save = WeeklyData.save();
				if(is_save==false){
					is_commit = false;
					info=info+" Could not Update in T_WeeklyData for [ Locator ID : "+m_locator_id+" flock : "+flock+" Week :"+week_no+" ]";
					return "";
				}
			}
			if(is_commit == true)
			{
				X_T_ProductionData proData = new X_T_ProductionData(Env.getCtx(), (Integer)productionLine.get(11), get_TrxName());
				
				boolean IsCalculated = true;
				proData.setIsCalculated(IsCalculated);
				if(!proData.save())
				{
					is_commit = false;
				}
				/*
				else
				{
					processedData = processedData + 1;
				}
				*/
			}
			
			rs.close();
			pstmt.close();
			
			processedData = processedData + 1;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			return "@Error@";	
		}
		
		return "";
		
	}


	/**
	 * 
	 * This Process return String
	 * This block processes data for production plan egg category product
	 * table at T_weeklydata
	 * @return String
	 * @throws Exception
	 */
	private String SaveEggInfo(Vector productionLine,String flock,int m_locator_id ,int ad_org_id, Timestamp movementDate) throws Exception 
	{
		
		int T_WeeklyData_ID = 0;
		int week_no = 0;
		week_no = (Integer)productionLine.get(2);
		
		String birdType = (String)productionLine.get(1);
		
		BigDecimal Egg_qty = Env.ZERO;
		int Egg_productId = (Integer)productionLine.get(15);

		
		BigDecimal FLF_feed_consmtn  = Env.ZERO;
		BigDecimal MLF_feed_consmtn =  Env.ZERO;

		
		BigDecimal FLF_Uniformity = Env.ZERO;
		BigDecimal MLF_Uniformity = Env.ZERO;

		
		BigDecimal FLF_bdywgt = Env.ZERO;
		BigDecimal MLF_bdywgt = Env.ZERO;
		BigDecimal Egg_Wght = Env.ZERO;
		
		
		BigDecimal m_eggqty = Env.ZERO;
		BigDecimal FLF_mortality_qty = Env.ZERO;
		BigDecimal MLF_mortality_qty = Env.ZERO;
		
		String category = (String)productionLine.get(12);
		String product_value=(String)productionLine.get(14);
		
		//BigDecimal m_chicksqty = (BigDecimal)productionLine.get(41);
		
		BigDecimal FLM_feed_consmtn = Env.ZERO;
		BigDecimal FLM_Uniformity = Env.ZERO;
		BigDecimal FLM_bdywgt = Env.ZERO;
		BigDecimal FLM_mortality_qty = Env.ZERO;
		
		BigDecimal MLM_feed_consmtn = Env.ZERO;
		BigDecimal MLM_Uniformity = Env.ZERO;
		BigDecimal MLM_bdywgt = Env.ZERO;
		BigDecimal MLM_mortality_qty = Env.ZERO;
		
		BigDecimal FLF_sold_qty = Env.ZERO;
		BigDecimal FLM_sold_qty = Env.ZERO;
		BigDecimal MLF_sold_qty = Env.ZERO;
		BigDecimal MLM_sold_qty = Env.ZERO; 
		
		
		BigDecimal H_A_EGGS = Env.ZERO;
		BigDecimal H_B_EGGS = Env.ZERO;
		
		H_A_EGGS = (BigDecimal)productionLine.get(20);
		H_B_EGGS = (BigDecimal)productionLine.get(21);
		
		
		if(birdType.equals("FLF"))
		{
			
			FLF_feed_consmtn = (BigDecimal)productionLine.get(7);
			FLF_Uniformity = (BigDecimal)productionLine.get(10);
			FLF_bdywgt = (BigDecimal)productionLine.get(9);
			FLF_mortality_qty = (BigDecimal)productionLine.get(4);
			Egg_qty = (BigDecimal)productionLine.get(16);
			Egg_Wght = (BigDecimal)productionLine.get(17);
			FLF_sold_qty = (BigDecimal)productionLine.get(5);
		}
		else if(birdType.equals("FLM"))
		{
			
			FLM_feed_consmtn = (BigDecimal)productionLine.get(7);
			FLM_Uniformity = (BigDecimal)productionLine.get(10);
			FLM_bdywgt = (BigDecimal)productionLine.get(9);
			FLM_mortality_qty = (BigDecimal)productionLine.get(4);
			FLM_sold_qty = (BigDecimal)productionLine.get(5);
			Egg_qty = (BigDecimal)productionLine.get(16);
			//Egg_qty = (BigDecimal)productionLine.get(16);
			//Egg_Wght = (BigDecimal)productionLine.get(17);
		}
		else if(birdType.equals("MLF"))
		{
			
			MLF_feed_consmtn = (BigDecimal)productionLine.get(7);
			MLF_Uniformity = (BigDecimal)productionLine.get(10);
			MLF_bdywgt = (BigDecimal)productionLine.get(9);
			MLF_mortality_qty = (BigDecimal)productionLine.get(4);
			m_eggqty = (BigDecimal)productionLine.get(16);
			MLF_sold_qty = (BigDecimal)productionLine.get(5);
			//Egg_Wght = (BigDecimal)productionLine.get(17);
		}
		else if(birdType.equals("MLM"))
		{
			
			MLM_feed_consmtn = (BigDecimal)productionLine.get(7);
			MLM_Uniformity = (BigDecimal)productionLine.get(10);
			MLM_bdywgt = (BigDecimal)productionLine.get(9);
			MLM_mortality_qty = (BigDecimal)productionLine.get(4);
			MLM_sold_qty = (BigDecimal)productionLine.get(5);
			m_eggqty = (BigDecimal)productionLine.get(16);
			//Egg_qty = (BigDecimal)productionLine.get(16);
			//Egg_Wght = (BigDecimal)productionLine.get(17);
		}
		
		
		
		
		StringBuffer sql = new StringBuffer("");
		sql.append(" select T_WeeklyData_ID from T_WeeklyData"+
				   " where flock_no = '"+flock+"' and week_no = '"+week_no+"' "+
				   " and m_locator_id = '"+m_locator_id+"' ");
		log.fine("SQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while(rs.next() && is_commit == true)
			{
				T_WeeklyData_ID = rs.getInt(1);
				//===================== For Updating Existing Entry in T_WeeklyData Table =====================
				
				X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_WeeklyData_ID,get_TrxName());
				
				//if(WeeklyData.getWeek_StartDate().before(movementDate))
				if(movementDate.before(WeeklyData.getWeek_StartDate()))
				{
					WeeklyData.setWeek_StartDate(movementDate);
				}
				WeeklyData.setEgg_M_Product_ID(Egg_productId);
				
				WeeklyData.setEggQty(WeeklyData.getEggQty().add(Egg_qty));
				
				
				//newly added for male line egg qty//
				WeeklyData.setM_EggQty(WeeklyData.getM_EggQty().add(m_eggqty));
				WeeklyData.setday_count(WeeklyData.getday_count()+1);
				//=====Egg_weight===
				WeeklyData.setEGG_Weight(Egg_Wght);
				
				WeeklyData.setFLF_Feedconsumption(WeeklyData.getFLF_Feedconsumption().add(FLF_feed_consmtn));
				WeeklyData.setFLM_Feedconsumption(WeeklyData.getFLM_Feedconsumption().add(FLM_feed_consmtn));
				WeeklyData.setMLF_Feedconsumption(WeeklyData.getMLF_Feedconsumption().add(MLF_feed_consmtn));
				WeeklyData.setMLM_Feedconsumption(WeeklyData.getMLM_Feedconsumption().add(MLM_feed_consmtn));
				
				WeeklyData.setA_HatchedEggQty(WeeklyData.getA_HatchedEggQty().add(H_A_EGGS));
				WeeklyData.setB_HatchedEggQty(WeeklyData.getB_HatchedEggQty().add(H_B_EGGS));
				
				//////////////////////bodyweight highest///////////////////
				if(FLF_bdywgt.compareTo(WeeklyData.getFLF_BodyWeight()) == 1 || WeeklyData.getFLF_BodyWeight().compareTo(Env.ZERO)==0)
				{
					WeeklyData.setFLF_BodyWeight(FLF_bdywgt);
				}		
				
				//////////////////////Uniformity highest///////////////////
				if(FLF_Uniformity.compareTo(WeeklyData.getFLF_Uniformity()) == 1 || WeeklyData.getFLF_Uniformity().compareTo(Env.ZERO)==0)
				{
					WeeklyData.setFLF_Uniformity(FLF_Uniformity);
				}
				
				//////////////////////bodyweight heighest///////////////////
				if(FLM_bdywgt.compareTo(WeeklyData.getFLM_BodyWeight()) == 1 || WeeklyData.getFLM_BodyWeight().compareTo(Env.ZERO)==0)
				{
					WeeklyData.setFLM_BodyWeight(FLM_bdywgt);
				}		
				
				//////////////////////Uniformity heighest///////////////////
				if(FLM_Uniformity.compareTo(WeeklyData.getFLM_Uniformity()) == 1 || WeeklyData.getFLM_Uniformity().compareTo(Env.ZERO)==0)
				{
					WeeklyData.setFLM_Uniformity(FLM_Uniformity);
				}
				
				//////////////////////bodyweight heighest///////////////////
				if(MLF_bdywgt.compareTo(WeeklyData.getMLF_BodyWeight()) == 1 || WeeklyData.getMLF_BodyWeight().compareTo(Env.ZERO)==0)
				{
					WeeklyData.setMLF_BodyWeight(MLF_bdywgt);
				}		
				
				//////////////////////Uniformity heighest///////////////////
				if(MLF_Uniformity.compareTo(WeeklyData.getMLF_Uniformity()) == 1 || WeeklyData.getMLF_Uniformity().compareTo(Env.ZERO)==0)
				{
					WeeklyData.setMLF_Uniformity(MLF_Uniformity);
				}
				
				//////////////////////bodyweight heighest///////////////////
				if(MLM_bdywgt.compareTo(WeeklyData.getMLM_BodyWeight()) == 1 || WeeklyData.getMLM_BodyWeight().compareTo(Env.ZERO)==0)
				{
					WeeklyData.setMLM_BodyWeight(MLM_bdywgt);
				}		
			
				//////////////////////Uniformity heighest///////////////////
				if(MLM_Uniformity.compareTo(WeeklyData.getMLM_Uniformity()) == 1 || WeeklyData.getMLM_Uniformity().compareTo(Env.ZERO)==0)
				{
					WeeklyData.setMLF_Uniformity(MLM_Uniformity);
				}
				
				
				
				WeeklyData.setFLF_Mortality(WeeklyData.getFLF_Mortality().add(FLF_mortality_qty));
				WeeklyData.setFLM_Mortality(WeeklyData.getFLM_Mortality().add(FLM_mortality_qty));
				WeeklyData.setMLF_Mortality(WeeklyData.getMLF_Mortality().add(MLF_mortality_qty));
				WeeklyData.setMLM_Mortality(WeeklyData.getMLM_Mortality().add(MLM_mortality_qty));
				
				WeeklyData.setFLF_SoldQty(FLF_sold_qty.add(WeeklyData.getFLF_SoldQty()));
				WeeklyData.setFLM_SoldQty(FLM_sold_qty.add(WeeklyData.getFLM_SoldQty()));
				WeeklyData.setMLM_SoldQty(MLM_sold_qty.add(WeeklyData.getMLM_SoldQty()));
				WeeklyData.setMLF_SoldQty(MLF_sold_qty.add(WeeklyData.getMLF_SoldQty()));
				
				if(category.contains("HenHoused") && product_value.endsWith("999"))
				{
					WeeklyData.setIsAdult(true);
				}
				
				
				Boolean is_save = WeeklyData.save();
				if(is_save==false){
					is_commit = false;
					info=info+" Could not Update in T_WeeklyData for [ Locator ID : "+m_locator_id+" flock : "+flock+" Week :"+week_no+" productID :"+Egg_productId+" ]";
					return "";
				}
				
				if(is_commit == true)
				{
					X_T_ProductionData proData = new X_T_ProductionData(Env.getCtx(), (Integer)productionLine.get(11),get_TrxName());
					
					boolean IsCalculated = true;
					proData.setIsCalculated(IsCalculated);
					if(!proData.save())
					{
						is_commit = false;
					}
					
				}
			}
			
			//===================== For New Entry in T_WeeklyData Table =====================
			if (T_WeeklyData_ID == 0 && is_commit == true)
			{
				X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_WeeklyData_ID,get_TrxName());
				
				WeeklyData.setAD_Org_ID(ad_org_id);
				WeeklyData.setM_Locator_ID(m_locator_id);
				WeeklyData.setflock_no(flock);
				WeeklyData.setWeek_No(week_no);
				WeeklyData.setWeek_StartDate(movementDate);
				
				
				WeeklyData.setA_HatchedEggQty(H_A_EGGS);
				WeeklyData.setB_HatchedEggQty(H_B_EGGS);
				
				//====================== For Egg =================
				WeeklyData.setEgg_M_Product_ID(Egg_productId);
				WeeklyData.setEggQty(Egg_qty);
				//=====Egg_weight===
				WeeklyData.setEGG_Weight(Egg_Wght);
				WeeklyData.setM_EggQty(m_eggqty);
				
				WeeklyData.setFLF_Feedconsumption(FLF_feed_consmtn);
				WeeklyData.setFLM_Feedconsumption(FLM_feed_consmtn);
				WeeklyData.setMLF_Feedconsumption(MLF_feed_consmtn);
				WeeklyData.setMLM_Feedconsumption(MLM_feed_consmtn);
				WeeklyData.setday_count(1);
				
				
				//======================bdywgt=================
				WeeklyData.setFLF_BodyWeight(FLF_bdywgt);
				WeeklyData.setFLM_BodyWeight(FLM_bdywgt);
				WeeklyData.setMLF_BodyWeight(MLF_bdywgt);
				WeeklyData.setMLM_BodyWeight(MLM_bdywgt);
				
				
				//======================Uniformity=================
				WeeklyData.setFLF_Uniformity(FLF_Uniformity);
				WeeklyData.setFLM_Uniformity(FLM_Uniformity);
				WeeklyData.setMLF_Uniformity(MLF_Uniformity);
				WeeklyData.setMLM_Uniformity(MLM_Uniformity);
				
				//===============soldQty============
				WeeklyData.setFLF_SoldQty(FLF_sold_qty);
				WeeklyData.setFLM_SoldQty(FLM_sold_qty);
				WeeklyData.setMLM_SoldQty(MLM_sold_qty);
				WeeklyData.setMLF_SoldQty(MLF_sold_qty);
				
				
				WeeklyData.setDescription("STD Costing");
				
				//======================mortality=================
				WeeklyData.setFLF_Mortality(FLF_mortality_qty);
				WeeklyData.setFLM_Mortality(FLM_mortality_qty);
				WeeklyData.setMLF_Mortality(MLF_mortality_qty);
				WeeklyData.setMLM_Mortality(MLM_mortality_qty);
				
				if(category.contains("HenHoused") && product_value.endsWith("999"))
				{
					WeeklyData.setIsAdult(true);
				}
				
				Boolean is_save = WeeklyData.save();
				if(is_save==false){
					is_commit = false;	
					info=info+" Could not Save in T_WeeklyData for [ Locator ID : "+m_locator_id+" flock : "+flock+" Week :"+week_no+" productID :"+Egg_productId+" ]";
					
				}
				else{
					count=count+1;
				}
				
				if(is_commit == true)
				{
					X_T_ProductionData proData = new X_T_ProductionData(Env.getCtx(), (Integer)productionLine.get(11),get_TrxName());
					
					boolean IsCalculated = true;
					proData.setIsCalculated(IsCalculated);
					if(!proData.save())
					{
						is_commit = false;
					}
					/*
					else
					{
						processedData = processedData + 1;
					}
					*/
				}
				
			}
			rs.close();
			pstmt.close();	
			
			processedData = processedData + 1;
			
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			return "@Error@";	
		}
		
		return "";
		
	}
	
	
	
	/**
	 * 
	 * @param currentnext,processTarget
	 * @return an arraylist for processed data in m_inout table
	 * @throws Exception
	 */
	private ArrayList getShipmentdata(int currentnext,int processTarget) throws Exception 
	{
		shipmntProductionList.clear();
		StringBuffer sql = new StringBuffer("");
		int next_ID=currentnext+processTarget;
		PreparedStatement pstmt =  null;
		ResultSet rs = null;
		
		
		sql.append(
				"  select " +
				//=======================================gender========================================//
				"  case when CAST(substr(prod.value, 1, 1) AS INT) = 1 and " +
				"  CAST(substr(prod.value, 3, 1)  AS INT) = 1 then 'FLF'  when " +
				"  CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 2 " +
				"  then 'FLM'  when CAST(substr(prod.value, 1, 1) AS INT) = 1 and " +
				"  CAST(substr(prod.value, 3, 1) AS INT) = 3 then 'MLF'  when " +
				"  CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 4 " +
				"  then 'MLM'  when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 5 " + 
				"  then 'FLF'  when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' " + 
				"  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 0 then 'FLF' " + 
				"  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' " +
                "  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' " +
				"  when CAST(substr(prod.value, 4, 3) AS INT) = 777 then 'production' end as gender," +
				// =======================================end gender=========================================//
				" case when substr(prod.value, 4, 3) != '999' and substr(prod.value,4, 3) != '333' "  +
				" and substr(prod.value, 4, 3) != '444' and substr(prod.value, 4, 3) != '777'  then " +
				" ((CAST(substr(prod.value, 4, 3) AS INT)-1)/7)+1 end as week " +
				" ,CAST(split_part(att.description,'_',1)as varchar) as flock " +
				" ,prod.value,mline.m_inout_id,movementqty," +
				" mline.ad_org_id,mline.m_locator_id,att.description,mline.m_product_id," +
				" minout.movementdate,minout.issotrx"+
				" from " +
				" m_inoutline as mline " +
				" join m_inout as minout on (minout.m_inout_id = mline.m_inout_id) "+
				" join m_product as prod on (prod.m_product_id = mline.m_product_id) "+
				" join m_product_category pcat on (prod.m_product_category_id=pcat.m_product_category_id) "+
				" left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat.m_product_category_parent_id) "+
				" join m_attributesetinstance att on (att.m_attributesetinstance_id=mline.m_attributesetinstance_id) " +
				" where pcat_parent.name in ('Bird') "+
				//" and CAST(split_part(att.description,'_',1)as varchar) = '1260'" +
				" and minout.issotrx = 'Y' " +
				" and minout.m_inout_id between "+currentnext+ " and " +next_ID +
				" and cast(minout.created as date) < '2022-02-19' "+
				//" and minout.m_inout_id between "+1037223+ " and " +1047223 +
				//" and prod.value like '%999%' " +// blocked on sep12-18 due to bring sold quantity
				" and ( prod.value like '%999%' or prod.value like '%333%' or prod.value like '%444%' ) " + // added on sep12-18 due to bring sold quantity
				" order by minout.m_inout_id " +
				" "
				);
		log.fine("Shipmentdata=" + sql.toString());
		System.out.println("Shipmentdata=" + sql.toString());
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				
				line.add(rs.getString(1));				//=================Gender
				line.add(rs.getInt(2));					//=================week	
				line.add(rs.getString(3));				//=================flock no
				line.add(rs.getString(4));				//=================product value
				line.add(rs.getInt(5));					//=================m_iout_id
				line.add(rs.getBigDecimal(6));			//=================movement qty
				line.add(rs.getInt(7));					//=================Organization
				line.add(rs.getInt(8));					//=================Locator
				line.add(rs.getString(9));				//=================description
				line.add(rs.getInt(10));				//=================product
				line.add(rs.getTimestamp(11));			//=================Date
				line.add(rs.getString(12));				//=================IsSoTrx
				
				shipmntProductionList.add(line);
			}
			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
			
		}
		return shipmntProductionList;
		
	}
	
	
	/**
	 * 
	 * @param currentnext,processTarget
	 * @return an arraylist for processed data
	 * @throws Exception
	 */
	private ArrayList getMovementdata(int currentnext,int processTarget) throws Exception 
	{
		mvProductionList.clear();
		StringBuffer sql = new StringBuffer("");
		int next_ID=currentnext+processTarget;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		String flock = null;
		int M_ProductionPlan_ID = 0; 	
		
		sql.append(
				"  select " +
				"  prod.name," +
				"  case when pcat_parent.name in ('Bird') then COALESCE(movementqty,0) else 0 end as BirdQty " +
				"  ,CAST(split_part(att.description,'_',1)as varchar) as flock " +
				"  ,CAST(split_part(att_to.description,'_',1)as varchar) as flock_to,prod.value, " +
				"  att.description,mv.ad_org_id,mvl.m_locator_id,mvl.m_locatorto_id, " +
				"  mv.m_movement_id,mvl.m_attributesetinstance_id, " +
				"  mvl.m_attributesetinstanceto_id,mv.movementdate, " +
				
				//=======================================gender========================================//
				"  case when CAST(substr(prod.value, 1, 1) AS INT) = 1 and " +
				"  CAST(substr(prod.value, 3, 1)  AS INT) = 1 then 'FLF'  when " +
				"  CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 2 " +
				"  then 'FLM'  when CAST(substr(prod.value, 1, 1) AS INT) = 1 and " +
				"  CAST(substr(prod.value, 3, 1) AS INT) = 3 then 'MLF'  when " +
				"  CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 4 " +
				"  then 'MLM'  when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 5 " + 
				"  then 'FLF'  when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' " + 
				"  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 0 then 'FLF' " + 
				"  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' " +
                "  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' " +
				"  when CAST(substr(prod.value, 4, 3) AS INT) = 777 then 'production' end as gender," +
				//=======================================gender=========================================//
				" case when substr(prod.value, 4, 3) != '999' and substr(prod.value,4, 3) != '333' "  +
				" and substr(prod.value, 4, 3) != '444' and substr(prod.value, 4, 3) != '777'  then " +
				" ((CAST(substr(prod.value, 4, 3) AS INT)-1)/7)+1 end as week,mvl.m_product_id " +
				" ,0 as EggQty" +
				" from " +
				" m_movementline as mvl " +
				" join m_movement as mv on (mv.m_movement_id = mvl.m_movement_id) " +
				" join AD_Org org on(mv.ad_org_id=org.ad_org_id) "+
				" join m_product as prod on (prod.m_product_id = mvl.m_product_id) "+
				" join m_product_category pcat on (prod.m_product_category_id=pcat.m_product_category_id) "+
				" left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat.m_product_category_parent_id) "+
				" join m_attributesetinstance att on (att.m_attributesetinstance_id=mvl.m_attributesetinstance_id) " +
				" join m_attributesetinstance att_to on (att_to.m_attributesetinstance_id=mvl.m_attributesetinstanceto_id)" +
				" left join M_attributeinstance aka on((att.m_attributesetinstance_id=aka.m_attributesetinstance_id)" +
				" and (aka.m_attribute_id=1000029)) " +
				" join m_locator ml on((mvl.m_locatorto_id=ml.m_locator_id) and (org.ad_org_id=ml.ad_org_id))" +
				" where pcat_parent.name in ('Bird') "+
				//" and CAST(split_part(att.description,'_',1)as varchar) = '1260' " +
				" and (mv.docstatus='CO' or mv.docstatus='CL') " +
				" and mv.m_movement_id between "+currentnext+ " and " +next_ID +
				//" and mv.m_movement_id between "+1015552+ " and " +1025552 +
				" and (prod.value like '%999%') " +
				" and cast(mv.created as date) < '2022-02-19'" +
				//" (prod.value like '%777%' and (ml.value like '%Setter%' or ml.value like '%setter%' ))) " +
				" order by mv.m_movement_id " +
				" "
				);
		log.fine("Movementdata=" + sql.toString());
		System.out.println("Movementdata=" + sql.toString());
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				
				line.add(rs.getString(1));				//=================product name
				line.add(rs.getBigDecimal(2));			//=================Bird qty
				line.add(rs.getString(3));				//=================flock no
				line.add(rs.getString(4));				//=================flock to no
				line.add(rs.getString(5));				//=================product value
				line.add(rs.getString(6));				//=================description
				line.add(rs.getInt(7));					//=================Organization
				line.add(rs.getInt(8));					//=================Locator
				line.add(rs.getInt(9));					//=================Locator To
				line.add(rs.getInt(10));				//=================MovementID				
				line.add(rs.getInt(11));				//=================attribute instance
				line.add(rs.getInt(12));				//=================attribute instance To
				line.add(rs.getTimestamp(13));			//=================Date
				line.add(rs.getString(14));				//=================gender
				line.add(rs.getInt(15));				//=================week	
				line.add(rs.getInt(16));				//=================product
				line.add(rs.getBigDecimal(17));			//=================Egg qty
				mvProductionList.add(line);
			}
			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
			
		}
		
		//---------------------EggMovement--------------------//
		sql = new StringBuffer("");
		//String a = "\\";
		sql.append(
			" SELECT  distinct mp.name,0 as BirdQty," +
			" CAST(split_part(ins.description,'_',1)as varchar) as flock," +
			" '' as flock_to,mp.value,ins.description" +
			" ,mv.ad_org_id,mvl.m_locator_id,mvl.m_locatorto_id," +
			" mv.m_movement_id,mvl.m_attributesetinstance_id,mvl.m_attributesetinstanceto_id,mv.movementdate, " +
			" case when CAST(substr(mp.value, 1, 1) AS INT) = 1 and   CAST(substr(mp.value, 3, 1)  AS INT) = 1 then 'FLF' " +
			" when   CAST(substr(mp.value, 1, 1) AS INT) = 1 and CAST(substr(mp.value, 3, 1) AS INT) = 2   then 'FLM' " +
			" when CAST(substr(mp.value, 1, 1) AS INT) = 1 and   CAST(substr(mp.value, 3, 1) AS INT) = 3 then 'MLF'" +
			" when   CAST(substr(mp.value, 1, 1) AS INT) = 1 and CAST(substr(mp.value, 3, 1) AS INT) = 4   then 'MLM'" +
			" when CAST(substr(mp.value, 1, 1) AS INT) = 2 and CAST(substr(mp.value, 3, 1) AS INT) = 5   then 'FLF'" +
			" when CAST(substr(mp.value, 1, 1) AS INT) = 2 and CAST(substr(mp.value, 3, 1) AS INT) = 6 then 'FLM' " +
			" when CAST(substr(mp.value, 1, 1) AS INT) = 3 and CAST(substr(mp.value, 3, 1) AS INT) = 0 then 'FLF' " +
			" when CAST(substr(mp.value, 1, 1) AS INT) = 3 and CAST(substr(mp.value, 3, 1) AS INT) = 5 then 'FLF'" +
			" when CAST(substr(mp.value, 1, 1) AS INT) = 3 and CAST(substr(mp.value, 3, 1) AS INT) = 6 then 'FLM'" +
			" when CAST(substr(mp.value, 4, 3) AS INT) = 777 then 'production' end as gender," +
			" case when substr(mp.value, 4, 3) = '777'" +
			" then " +
			" ((cast(cast(split_part(inss.description,'_',2) as float) as INT)-1)/7)+1 end as week," +
			" mvl.m_product_id," +
			" case when pcat_parent.name in ('Egg') then COALESCE(mvl.movementqty,0) else 0 end as EggQty" +
			" FROM" +
			" M_Movement mv" +
			" join AD_Org org on(mv.ad_org_id=org.ad_org_id)" +
			" join M_Movementline mvl on((mv.m_movement_id=mvl.m_movement_id))" +
			" join M_Attributesetinstance ins on(mvl.m_attributesetinstance_id=ins.m_attributesetinstance_id)" +
			" left join M_attributeinstance aka on((ins.m_attributesetinstance_id=aka.m_attributesetinstance_id) and" +
			" (aka.m_attribute_id=1000029))" +
			" join m_locator ml on((mvl.m_locatorto_id=ml.m_locator_id) and (org.ad_org_id=ml.ad_org_id))" +
			" join M_Product mp on(mvl.m_product_id=mp.m_product_id)" +
			" join M_attributeValue av on (av.value like split_part(ins.description,'_',1))" +
			" join m_movementline mvll on((ins.m_attributesetinstance_id=mvll.m_attributesetinstanceto_id) and" +
			" (ins.m_attributesetinstance_id<>mvll.m_attributesetinstance_id))" +
			" join M_Attributesetinstance inss on(mvll.m_attributesetinstance_id=inss.m_attributesetinstance_id)" +
			" join m_product_category pcat on (mp.m_product_category_id=pcat.m_product_category_id)" +
			" left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat.m_product_category_parent_id)" +
			" WHERE" +
			" mv.ad_client_id=1000000 and org.isactive='Y'" +
			" and mv.m_movement_id between "+currentnext+ " and " +next_ID +
			//" and split_part(ins.description,'_',1) = '1260'" +
			" and (mv.docstatus='CO' or mv.docstatus='CL')" +
			" and pcat_parent.name in ('Egg')" +
			" and cast(mv.created as date) < '2022-02-19'" +
			" and ((mp.value like '%777%' and (ml.value like '%Setter%' or ml.value like '%setter%')))" +
			" and textregexeq(split_part(inss.description,'_',2),'^[[:digit:]]+("+"\\.[[:digit:]]+)?$')='t' " +
			" order by mv.m_movement_id " +
			" "
			);
		log.fine("Movementdata=" + sql.toString());
		System.out.println("MovementEggdata=" + sql.toString());
		try
		{
			pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
			rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				Vector<Object> line = new Vector<Object>();
				
				line.add(rs1.getString(1));				//=================product name
				line.add(rs1.getBigDecimal(2));			//=================Bird qty
				line.add(rs1.getString(3));				//=================flock no
				line.add(rs1.getString(4));				//=================flock to no
				line.add(rs1.getString(5));				//=================product value
				line.add(rs1.getString(6));				//=================description
				line.add(rs1.getInt(7));					//=================Organization
				line.add(rs1.getInt(8));					//=================Locator
				line.add(rs1.getInt(9));					//=================Locator To
				line.add(rs1.getInt(10));				//=================MovementID				
				line.add(rs1.getInt(11));				//=================attribute instance
				line.add(rs1.getInt(12));				//=================attribute instance To
				line.add(rs1.getTimestamp(13));			//=================Date
				line.add(rs1.getString(14));				//=================gender
				line.add(rs1.getInt(15));				//=================week	
				line.add(rs1.getInt(16));				//=================product
				line.add(rs1.getBigDecimal(17));			//=================Egg qty
				mvProductionList.add(line);
			}
			
			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			if (rs1!= null)
			{
				rs1.close();
				rs1 = null;
			}
			if (pstmt1!= null)
			{
				pstmt1.close();
				pstmt1 = null;
			}
			
		}
		
		
		return mvProductionList;
		
	}
	
	
	/**
	 * 
	 * @param currentnext,processTarget
	 * @return an arraylist for processed data
	 * @throws Exception
	 */
	private ArrayList getInternalUsedata(int currentnext,int processTarget) throws Exception 
	{
		invdata.clear();
		StringBuffer sql = new StringBuffer("");
		int next_ID=currentnext+processTarget;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String flock = null;
		int M_ProductionPlan_ID = 0;		
		sql.append(
				"  select " +
				"  mi.m_inventory_id,mil.m_inventoryline_id, " +
				"  mil.m_product_id,CAST(split_part(att.description,'_',1)as varchar) as flock, " +
				"  mil.m_locator_id,mil.ad_org_id,att.description,prod.name, " +
				"  case when mil.inventorytype = 'C' then qtyinternaluse " +
				"  when mil.inventorytype = 'D' and qtybook > qtycount then qtybook-qtycount " +
				"  else 0 end as mortality, " +
				
				//=======================================gender========================================//
				"  case when CAST(substr(prod.value, 1, 1) AS INT) = 1 and " +
				"  CAST(substr(prod.value, 3, 1)  AS INT) = 1 then 'FLF'  when " +
				"  CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 2 " +
				"  then 'FLM'  when CAST(substr(prod.value, 1, 1) AS INT) = 1 and " +
				"  CAST(substr(prod.value, 3, 1) AS INT) = 3 then 'MLF'  when " +
				"  CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 4 " +
				"  then 'MLM'  when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 5 " + 
				"  then 'FLF'  when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' " + 
				"  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 0 then 'FLF' " + 
				"  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' " +
                "  when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' " +
				"  when CAST(substr(prod.value, 4, 3) AS INT) = 777 then 'production' end as gender," +
				//=======================================gender=========================================//
				"  prod.value " +
				" ,mi.movementdate" +
				" ,case when substr(prod.value, 4, 3) != '999' and substr(prod.value,4, 3) != '333' "  +
				" and substr(prod.value, 4, 3) != '444' and substr(prod.value, 4, 3) != '777'  then " +
				" ((CAST(substr(prod.value, 4, 3) AS INT)-1)/7)+1 end as week " +
				" from " +
				" m_inventory as mi" +
				" join m_inventoryline mil on (mi.m_inventory_id = mil.m_inventory_id) "+
				" join m_attributesetinstance att on (att.m_attributesetinstance_id=mil.m_attributesetinstance_id) "+
				" join m_product prod on (prod.m_product_id=mil.m_product_id) "+
				" join m_product_category pcat on (prod.m_product_category_id=pcat.m_product_category_id) "+
				" left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat.m_product_category_parent_id) "+
				" where " +
				" mi.m_inventory_id between "+currentnext+ " and " +next_ID +
				//" mi.m_inventory_id between "+1039977+ " and " +1049977 +
				//" CAST(split_part(att.description,'_',1)as varchar) = '1260' " +
				" and cast(mi.created as date ) < '2022-02-19' " +
				" and pcat_parent.name in ('Bird') " +
				" and mi.docstatus = 'CO' " +
				" order by mi.m_inventory_id,mil.m_inventoryline_id " +
				" "
				);
		log.fine("InternalUsedata=" + sql.toString());
		System.out.println("InternalUsedata=" + sql.toString());
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				
				line.add(rs.getInt(1));					//=================m_inventory_id
				line.add(rs.getInt(2));					//=================m_inventoryline_id
				line.add(rs.getInt(3));					//=================m_product_id
				line.add(rs.getString(4));				//=================flock
				line.add(rs.getInt(5));				    //=================m_locator_id
				line.add(rs.getInt(6));				    //=================ad_org_id
				line.add(rs.getString(7));				//=================description
				line.add(rs.getString(8));				//=================product name
				line.add(rs.getBigDecimal(9));			//=================mortality
				line.add(rs.getString(10));				//=================gender
				line.add(rs.getString(11));				//=================product_value
				line.add(rs.getTimestamp(12));		    //=================movementDate
				line.add(rs.getInt(13));				//=================week
				
				flock = rs.getString(4);
				M_ProductionPlan_ID = rs.getInt(2);
				
				invdata.add(line);
			}
			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			log.fine("Exception Found For Flock " + flock + " AND Inventory Line ID " + M_ProductionPlan_ID );
			String info = "Exception Found For Flock " + flock + " AND Inventory Line ID " + M_ProductionPlan_ID +
					"The reason May be:"+ e.toString();
			getException(info);
		}
		finally
		{
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
		}
		return invdata;
		
	}
	
	
	private ArrayList getProductiondataupdate() throws Exception 
	{
		data.clear();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt =  null;
		ResultSet rs =  null;
		String flock = null;
		int t_productiondata_id = 0;
		sql.append(" select flock,case "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT)%2 = 0 "
				+ " and CAST(substr(prod.value, 4, 3) AS INT) = 777 then 'MProduction'"
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT)%2 != 0 "
				+ " and CAST(substr(prod.value, 4, 3) AS INT) = 777 then 'FProduction' "
				+ " When CAST(substr(prod.value, 4, 3) AS INT) = 777  then 'production'"
				+ " When CAST(substr(prod.value, 4, 3) AS INT) = 777  then 'production'"
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 1 then 'FLF' "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 2 then 'FLM' "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 3 then 'MLF' "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 4 then 'MLM' "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 3 and (CAST(substr(prod.value, 3, 1) AS INT) = 0 or CAST(substr(prod.value, 3, 1) AS INT) = 8) then 'FLF' "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' "
				+ " when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' "
				+ " end as gender,"
				//+ " case when (pro_data.description  in ('DailyProductionEntry','EggProductionDataEntry','HenHoused') "
				//+ " or pro_data.description like 'SetterMovement%' or pro_data.description like 'HatcherMovement%')"
				//+ " then cast(day/7 as int) end as week,"
				+ " ceil(pro_data.day/7) as week, "
				+ " case when pro_data.description like 'Chick%' then (MaleAQty+MaleBPQty+MaleBQty+FemaleAQty+FemaleBPQty+FemaleBQty+AComQty+BPComQty+BComQty ) "
				+ " when pro_data.description like 'Meat%' then COALESCE(convertedbirdqty,0.0)"
				+ " else "
				+ " COALESCE(pro_data.qty,0.0) end as qty,"
				+ " COALESCE(mortalityqty,0.0) mortalityqty,"
				+ " COALESCE(saleqty,0.0) saleqty ,pro_data.m_locator_id,"
				+ " COALESCE((select sum(COALESCE(issue.qty,0.0))*(-1) from t_product_issue issue"
				//+ " left join m_product pro_issue on (pro_issue.m_product_id = issue.m_product_id)"
				//+ " left join m_product_category pcat1 on (pro_issue.m_product_category_id=pcat1.m_product_category_id) "
				//+ " left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat1.m_product_category_parent_id) "
				+ " where issue.t_productiondata_id = pro_data.t_productiondata_id"
				//by ayesha @05jun2024@only active feed issue data will be picked 
				+ " and issue.isactive ='Y' "
				+ " AND issue.M_Product_ID=ANY(array(select m_product_id from m_product  "
				+ "            				where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (   "
				+ "							SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Feed' and ad_client_id = "+AD_Client_ID
				+ "				 			UNION   "
				+ "				 			SELECT pc.m_product_category_id, pc.m_product_category_parent_id   "
				+ "				 			FROM included_m_product_category pcr, m_product_category pc  "
				+ "				 			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id)  "
				+ "				 		SELECT m_product_category_id   "
				+ "				  		FROM included_m_product_category))::numeric[]) "
				//end
				+ "),0) as feedCosumption,t_date,"
				+ " COALESCE(bodyweight,0.0) bodyweight,COALESCE(uniformity,0) uniformity,pro_data.t_productiondata_id"
				+ " ,pro_data.description,pro_data.AD_Org_ID,prod.value productValue,pro_data.m_product_id"
				+ " ,(coalesce(a_eggQty,0) +coalesce(b_eggQty,0)+coalesce(c_eggQty,0) +coalesce(brokenAndCrushedEggQty,0)+coalesce(crackedQty,0)) as totaleggqty,"
				+ " COALESCE(eggwght,0.0) eggwght,COALESCE(movementqty,0) movementqty,COALESCE(convertedbirdqty,0) convertedbirdqty"
				+ " ,COALESCE(a_eggQty,0.0) a_eggQty,COALESCE(b_eggQty,0.0) b_eggQty"
				+ " from t_productiondata pro_data"
				+ " join m_product prod on (prod.m_product_id = pro_data.m_product_id)"
				+ " where "
				+ " iscalculated = 'N'  and "
				+ " isprocessed = 'Y' "
				+ " and "
				+ " ceil(COALESCE(day,0)/7 ) > 0 "
				+ " and pro_data.description not like 'Hatcher%' "
				//+ " and pro_data.description  like 'Setter%' "
				//+ " and "
				//+ " flock = '2201' "
				//+ " and ceil(pro_data.day/7)  = 40 and pro_data.m_locator_id = 1001103"
				//+ " and ceil(pro_data.day/7) = 60"
				+ " Order by pro_data.t_productiondata_id"
				+ " ");
		log.fine("ProductionSQL=" + sql.toString());
		System.out.println("ProductionSQL=" + sql.toString());
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					flock = rs.getString(1);
					t_productiondata_id = rs.getInt(12);
					
					if(rs.getString(2) == null)
						continue;
					
					line.add(flock);
					line.add(rs.getString(2));
					line.add(rs.getInt(3)); /*week*/
					line.add(rs.getBigDecimal(4));
					line.add(rs.getBigDecimal(5));
					line.add(rs.getBigDecimal(6));
					line.add(rs.getInt(7)); /*locator*/
					line.add(rs.getBigDecimal(8));
					line.add(rs.getTimestamp(9));
					line.add(rs.getBigDecimal(10)); /*bodyweight*/
					line.add(rs.getBigDecimal(11)); /*Uniformity*/
					line.add(t_productiondata_id);
					line.add(rs.getString(13)); /*Description*/
					line.add(rs.getInt(14)); /*AD_Org_ID*/
					line.add(rs.getString(15)); /*Product Value*/
					line.add(rs.getInt(16)); /*m_product_id*/
					line.add(rs.getBigDecimal(17)); /*EggQty*/
					line.add(rs.getBigDecimal(18)); /*EggWght*/
					line.add(rs.getBigDecimal(19)); /*setter, hather Qty*/
					line.add(rs.getBigDecimal(20)); /*Converted, Bird qty*/
					line.add(rs.getBigDecimal(21)); /*Grade A*/
					line.add(rs.getBigDecimal(22)); /*Grade B*/
					data.add(line);
				}
				//rs.close();
				//pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			log.fine("Exception Found For Flock " + flock + " AND Production Data ID " + t_productiondata_id );
			String info = "Exception Found For Flock " + flock + " AND Production Data ID " + t_productiondata_id +
					"The reason May be:"+ e.toString();
			getException(info);
		}
		finally
		{
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
			
		}
		
		return data;
	}
	
	
	/**
	 * 
	 * @param currentnext,processTarget
	 * @return an arraylist for processed data
	 * @throws Exception
	 */
	private ArrayList getProductiondata(int currentnext,int processTarget) throws Exception 
	{
		data.clear();
		StringBuffer sql = new StringBuffer("");
		int nextProduction_ID=currentnext+processTarget;
		PreparedStatement pstmt =  null;
		ResultSet rs =  null;
		String flock = null;
		int M_ProductionPlan_ID = 0;
		sql.append(
					" Select " +
					" distinct tmp.m_production_ID,tmp.m_productionplan_ID," +
					//==========================m_locator_id,ad_org_id,week(for Bird Category)==================//
					" m_locator_id,ad_org_id," +
					" tmp.provalue,week,tmp.productId,product,grouping," +
					//==========================seperate product_id=============================================//
					" case when gender = 'FLF' then tmp.productId else 0 end as FLF_productId, " +
					" case when gender = 'FLM' then tmp.productId else 0 end as FLM_productId, " +
					" case when gender = 'MLF' then tmp.productId else 0 end as MLF_productId, " +
					" case when gender = 'MLM' then tmp.productId else 0 end as MLM_productId, " +
					" case when gender = 'production' then tmp.productId else 0 end as egg_productId, " +
					//==========================bird quantity===================================================//
					" case when gender = 'FLF'  then sum(COALESCE(bird_qty,0)) else 0 end as FLF_bird_qty, " +
					" case when gender = 'FLM'  then sum(COALESCE(bird_qty,0)) else 0 end as FLM_bird_qty, " +
					" case when gender = 'MLF'  then sum(COALESCE(bird_qty,0)) else 0 end as MLF_bird_qty, " +
					" case when gender = 'MLM'  then sum(COALESCE(bird_qty,0)) else 0 end as MLM_bird_qty, " +
					//==========================hatched egg qty=================================================//
					" case when grouping = 1 and CAST(substr(tmp.provalue, 3, 1) AS INT) = 5 and orgtype like '%Hatchery%' "+ 
					" then sum(COALESCE(hatched_egg,0)) "+ 
					" when grouping = 1 and CAST(substr(tmp.provalue, 3, 1) AS INT) = 5 and gender = 'production'"+ 
					" then sum(COALESCE(bird_qty,0))"+ 
					//==========================Not For GP======================================================//
					" when grouping != 1 and orgtype like '%Hatchery%' then sum(COALESCE(hatched_egg,0)) " +
					" when grouping != 1 and gender = 'production'  then sum(COALESCE(bird_qty,0)) else 0 end as egg_qty, " + 
					//==========================feed consumption================================================//
					" sum(case when cons_category like '%Feed%' and (gender = 'FLF' or (gender = 'production' and consname not like '%Male%')) then " +
					" feed_qty else 0 end ) as FLF_feed_consmtn, " +
					" sum(case when (cons_category " +
					" like '%Feed%' and gender = 'FLM') or (cons_category like '%Feed%' and  consname like '%Male%') then feed_qty else 0 end) as FLM_feed_consmtn, " +
					" sum(case when cons_category " +
					" like '%Feed%' and gender = 'MLF' then feed_qty else 0 end) as MLF_feed_consmtn, " +
					" sum(case when cons_category " +
					" like '%Feed%' and gender = 'MLM' then feed_qty else 0 end) as MLM_feed_consmtn, " +
					//===========================bom_qty,movementdate,flock,description1,category===============//
					" sum(bom_qty) as bom_qty,movementdate, " +
					" CAST(split_part(tmp1.description1,'_',1)as varchar) as flock,tmp1.description1," +
					" case when category is null then  cons_pcategory else category end as category " +
					//===========================body weight====================================================//
					" ,case when gender = 'production' then split_part(tmp1.description1,'_',10) " +
					" when gender = 'FLF' then bdywgt1 else '0' end as FLF_bdywgt, " +
					" case when gender = 'production' then split_part(tmp1.description1,'_',12) " +
					" when gender = 'FLM' then bdywgt1 else '0' end as FLM_bdywgt, " +
					" case when gender = 'MLF' then bdywgt1 else '0' end as MLF_bdywgt, " +
					" case when gender = 'MLM' then bdywgt1 else '0' end as MLM_bdywgt " +
					//===========================uniformity=====================================================//
					" ,case when gender = 'production' then split_part(tmp1.description1,'_',11) " +
					" when gender = 'FLF' then uniformity else '0' end as FLF_uniformity, " +
					" case when gender = 'production' then split_part(tmp1.description1,'_',13) " +
					" when gender = 'FLM' then uniformity else '0' end as FLM_uniformity, " +
					" case when gender = 'MLF' then uniformity else '0' end as MLF_uniformity, " +
					" case when gender = 'MLM' then uniformity else '0' end as MLM_uniformity " +
					//===========================tmp1.consID,org====================================================//
					" ,max(tmp.consID) as consID,max(tmp.consValue) as consValue,tmp.orgtype as orgtype " +
					" ,case when grouping = 2 and CAST(substr(max(EggconsValue), 3, 1) AS INT) = 5 then sum(chicks_qty) "+
					" when grouping != 2 then "+
					" sum(chicks_qty) else 0 end as chicks_qty, " + 
					//===========================GP=======================================//
					" case when grouping = 1 and CAST(substr(tmp.provalue, 3, 1) AS INT) = 6 and orgtype like '%Hatchery%' "+
					" then sum(COALESCE(hatched_egg,0)) "+
					" when grouping = 1 and CAST(substr(tmp.provalue, 3, 1) AS INT) = 6 and gender = 'production'"+
					" then sum(COALESCE(bird_qty,0)) else 0 end as m_eggqty,"+
					" case when grouping = 2 and CAST(substr(max(EggconsValue), 3, 1) AS INT) = 6 then sum(COALESCE(chicks_qty,0))"+
					" else 0 end as mchicks_qty,CAST(split_part(tmp1.description1,'_',4) as varchar) as eggwgt "+
					" from " +
					//===============================qry1=======================================================//
					" (select " +
					" p.m_production_ID,pp.m_productionplan_ID,pl.m_productionline_ID, " +
					" prod.m_product_id as productId,prod.value as provalue,prod.name as product, " +
					//===========================case for fixed gender==========================================//
					" case when CAST(substr(prod.value, 4, 3) AS INT) = 777 or orgtype.description like '%Hatchery%' then 'production'" +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 1 then 'FLF' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 2 then 'FLM' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 3 then 'MLF' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 4 then 'MLM' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 0 then 'FLF' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' " +
	                " when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' end as gender, " +
					
					//============================movementqty,bird_qty,consID,cons_category=====================//
					" CAST(substr(prod.value, 1, 1) AS INT) as grouping,pl.movementqty, " +
					" case when pl.movementqty>0 then pl.movementqty else 0 end as bird_qty, " +
					" case when pl.movementqty<=0 then pl.m_product_id end as consID, " +
					" case when pl.movementqty<=0 then (select name from m_product where m_product_id = pl.m_product_id) end as consname," +
					" case when pl.movementqty<=0 then pcat_parent.name end as cons_category, " +
					" pl.m_attributesetinstance_id, " +
					" CAST(split_part(att.description,'_',1) as varchar) as flock, " +
					//============================week==========================================================//
					" case when substr(prod.value, 4, 3) != '999' and substr(prod.value,4, 3) != '333' " +
					" and substr(prod.value, 4, 3) != '444' and substr(prod.value, 4, 3) != '777' " +
					" then ((CAST(substr(prod.value, 4, 3) AS INT)-1)/7)+1 end as week, " +
					" p.ad_org_id, pl.m_locator_id,p.movementdate , " +
					//=============================bom qty======================================================//
					" case when (case when pl.movementqty<=0 then pcat_parent.name end) like 'Bird' " +
					" then pl.movementqty else 0 end as bom_qty, " +
					//" case when pl.movementqty>0 then " +
					//" att.description else null end as description, " +
					" pcat_parent1.name as category " +
					//=============================feed qty======================================================//
					" ,case when (case when pl.movementqty<=0 then pcat_parent.name end) like '%Feed%' "+
					" then pl.movementqty else 0 end as feed_qty "+
					" ,case when (case when pl.movementqty<=0 then pcat_parent.name end) like 'Bird'" +
					" and pl.movementqty<=0 then prod1.value end as consValue "+
					" ,orgtype.description as orgtype,case when orgtype.description like '%Hatchery%' and   pl.movementqty<=0  then " +
					" pl.movementqty else 0 end as hatched_egg" +
					" ,case when orgtype.description like '%Hatchery%' and " +
					" pl.movementqty>=0  then  pl.movementqty else 0 end as chicks_qty " +
					" ,case when (case when pl.movementqty<=0 then "+ 
					" pcat_parent.name end) like 'Egg' and pl.movementqty<=0 then prod1.value end as EggconsValue " +
					" from  " +
					//=============================table join======================================================//
					" m_production p join m_productionplan pp on (p.m_production_id=pp.m_production_id) " +
					" join m_productionline pl on (pp.m_productionplan_id=pl.m_productionplan_id) " +
					" LEFT join m_attributesetinstance att on (att.m_attributesetinstance_id=pl.m_attributesetinstance_id) " +
					" join m_product prod on (prod.m_product_id=pp.m_product_id) " +
					" join m_product_category pcat on (prod.m_product_category_id=pcat.m_product_category_id) " +
					" left join m_product_category pcat_parent1 on (pcat_parent1.m_product_category_id=pcat.m_product_category_parent_id) " +
					" left join m_product prod1 on (prod1.m_product_id=pl.m_product_id) " +
					" left join m_product_category pcat1 on (prod1.m_product_category_id=pcat1.m_product_category_id) " +
					" left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat1.m_product_category_parent_id) " +
					" left join ad_org org on (org.ad_org_id = p.ad_org_id) " +
					" left join ad_orginfo orginfo on (orginfo.ad_org_id = org.ad_org_id) " +
					" left join ad_orgtype orgtype on (orgtype.ad_orgtype_id = orginfo.ad_orgtype_id) " +
					" where " +
					//" p.m_production_ID in (2238635,2239010,2239414,2239636,2240048,2240614,2240957,2240927) " +
					//" p.m_production_ID between "+1035000 +" and " +1045000 +
					" p.m_production_ID between "+currentnext +" and " +nextProduction_ID+
					//" and "+
					//" CAST(split_part(att.description,'_',1) as varchar) = '88' "+
					" and  p.processed = 'Y'  " +
					" and (pcat_parent1.name in ('Egg','Bird') or pcat.name like ('%Meat%'))" +
					" order by p.m_production_ID,pp.m_productionplan_ID,pl.m_productionline_ID)as tmp " +
					" left join " +
					//==============================qry2(return attribute set instance description,bdywgt,uniformity)======//
					" (select p.m_production_ID,pp.m_productionplan_ID,prod.m_product_id as productId, " +
					" prod.value as provalue, " +
					//===============================attribute set description=============================================//
					" case when ((pcat.name like ('%Meat%') or pcat1.name like ('Bird')) " + 
					" and pl.movementqty < 0)  then  att.description when (pcat_parent1.name in ('Egg','Bird') " +
					" and pl.movementqty > 0 ) then  att.description  else null end as description1, " +
					//================================bdywgt,uniformity===========================================================//
					" case when pcat_parent1.name in ('Egg','Bird') then " +
					" split_part(att.description,'_',8)  else '0' end as bdywgt1"+
					" ,case when pcat_parent1.name in ('Egg','Bird') then split_part(att.description,'_',9) else '0' end as uniformity " +
					" ,pcat.name as cons_pcategory" +
					" from " +
					//================================table join==========================================================//
					" m_production p join m_productionplan pp on (p.m_production_id=pp.m_production_id) " +
					" join m_productionline pl on (pp.m_productionplan_id=pl.m_productionplan_id) " +
					" LEFT join m_attributesetinstance att on (att.m_attributesetinstance_id=pl.m_attributesetinstance_id) " +
					" join m_product prod on (prod.m_product_id=pp.m_product_id) " +
					" join m_product_category pcat on (prod.m_product_category_id=pcat.m_product_category_id) " +
					" left join m_product_category pcat_parent1 on (pcat_parent1.m_product_category_id=pcat.m_product_category_parent_id) " +
					" left join m_product prod1 on (prod1.m_product_id=pl.m_product_id) " +
					" left join m_product_category pcat1 on (prod1.m_product_category_id=pcat1.m_product_category_id) " +
					" left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat1.m_product_category_id) " +
					" where " +
					//" p.m_production_ID in (2238635,2239010,2239414,2239636,2240048,2240614,2240957,2240927) " +
					" p.m_production_ID between "+currentnext +" and " +nextProduction_ID+
					//" p.m_production_ID between "+1035000 +" and " +1045000+
					//" and "+
					//" CAST(split_part(att.description,'_',1) as varchar) = '88' "+
					" and  ((pcat_parent1.name in ('Egg','Bird') and pl.movementqty > 0 ) " +
					" or ((pcat.name like ('%Meat%') or pcat1.name like ('Bird')) and pl.movementqty < 0)) " +
					" and  p.processed = 'Y' " +
					" order by p.m_production_ID,pp.m_productionplan_ID,pl.m_productionline_ID " +
					" ) as tmp1 " +
					" on (tmp.m_productionplan_ID =tmp1.m_productionplan_ID and tmp.productId = tmp1.productId) " +
					" group by tmp.m_production_ID,tmp.m_productionplan_ID,tmp.productId,gender,week ,m_locator_id,ad_org_id,product,movementdate,grouping " +
					" ,description1,category,tmp.provalue,bdywgt1,uniformity,cons_pcategory,orgtype " +
					//" having CAST(split_part(tmp1.description1,'_',1)as varchar) = '88' " +
					" order by tmp.m_production_ID, " +
					" tmp.m_productionplan_ID,week,flock " +
					" ");
		log.fine("ProductionSQL=" + sql.toString());
		System.out.println("ProductionSQL=" + sql.toString());
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs = pstmt.executeQuery();
				String subStr="X";
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1));  			//==== production_ID
					line.add(rs.getInt(2));  			//==== m_productionplan_ID
					/*Newly added code,29-04-21*/
					M_ProductionPlan_ID = rs.getInt(2); 
					flock = rs.getString(26);
					/*end*/
					line.add(rs.getInt(3));				//==== m_locator_id 	
					line.add(rs.getInt(4)); 			//==== ad_org_id 
					line.add(rs.getString(5)); 			//==== provalue
					line.add(rs.getInt(6)); 			//==== week
					line.add(rs.getInt(7)); 			//==== productId
					line.add(rs.getString(8)); 			//==== product
					line.add(rs.getInt(9)); 			//==== grouping
					line.add(rs.getInt(10));			//==== FLF_productId
					line.add(rs.getInt(11));			//==== FLM_productId
					line.add(rs.getInt(12)); 			//==== MLF_productId
					line.add(rs.getInt(13));			//==== MLM_productId
					line.add(rs.getInt(14));			//==== egg_productId
					
					line.add(rs.getBigDecimal(15));		//==== FLF_bird_qty
					line.add(rs.getBigDecimal(16));		//==== FLM_bird_qty
					line.add(rs.getBigDecimal(17));		//==== MLF_bird_qty
					line.add(rs.getBigDecimal(18));		//==== MLM_bird_qty
					line.add(rs.getBigDecimal(19));		//==== egg_qty
					
					
					line.add(rs.getBigDecimal(20));		//==== FLF_feed_consmtn
					line.add(rs.getBigDecimal(21));		//==== FLM_feed_consmtn
					line.add(rs.getBigDecimal(22));		//==== MLF_feed_consmtn
					line.add(rs.getBigDecimal(23));		//==== MLM_feed_consmtn
					
					line.add(rs.getBigDecimal(24));		//==== bom_qty
					line.add(rs.getTimestamp(25));		//==== movementDate
					line.add(rs.getString(26)); 		//==== flock
					line.add(rs.getString(27)); 		//==== description
					line.add(rs.getString(28)); 		//==== category
					
					
					
//					line.add(rs.getInt(7));				//==== FLF_productId
//					
//					
					line.add(rs.getString(29));		//==== FLF_bdywgt
					line.add(rs.getString(30));		//==== FLM_bdywgt
					line.add(rs.getString(31));		//==== MLF_bdywgt
					line.add(rs.getString(32));		    //==== MLM_bdywgt
//					
//					line.add(rs.getBigDecimal(23));		//==== bom_qty
//					
//					line.add(rs.getBigDecimal(25));		//==== FLF_mortality_qty
//					line.add(rs.getBigDecimal(26));		//==== FLM_mortality_qty
//					line.add(rs.getBigDecimal(27));		//==== MLF_mortality_qty
//					line.add(rs.getBigDecimal(28));		//==== MLM_mortality_qty
					line.add(rs.getString(33));		//==== FLF_Uniformity
					line.add(rs.getString(34));		//==== FLM_Uniformity
					line.add(rs.getString(35));		//==== MLF_Uniformity
					line.add(rs.getString(36));		//==== MLM_Uniformity
					
					line.add(rs.getInt(37)); 	    //==== ConsID
					line.add(rs.getString(38));		//==== Consvalue
					line.add(rs.getString(39));		//==== orgtype
					line.add(rs.getBigDecimal(40)); //==== chicks_qty
					line.add(rs.getBigDecimal(41)); //==== male egg qty
					line.add(rs.getBigDecimal(42)); //==== male chicks qty
					/*added by priynka ,29-04-21*/
					BigDecimal eggWght = Env.ZERO;
					try {
						eggWght = new BigDecimal(rs.getString(43));
					}
					catch(Exception e)
					{
						eggWght = Env.ZERO;
					}
					
					/*end*/
					line.add(eggWght); //==== egg weight
					
					data.add(line);
				}
				//rs.close();
				//pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			log.fine("Exception Found For Flock " + flock + " AND Production Plan ID " + M_ProductionPlan_ID );
			String info = "Exception Found For Flock " + flock + " AND Production Plan ID " + M_ProductionPlan_ID +
					"The reason May be:"+ e.toString();
			getException(info);
		}
		finally
		{
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
			
		}
		return data;
	}
	
	
	public String getException(String info)
	{
		String exception = info;
		if(exception != null)
			return exception;
		return "";
		
	}
	
	/**
	 * @
	 * This Process return M_movement_id from AD_Sequence Table
	 * We decide, make process 
	 * table at current Next Field
	 * @return Start M_Production_Id
	 * @throws Exception
	 */
	/****/
	private int getMovementNewRange( ) throws Exception 
	{
		int AD_Sequence_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql.append(
				"select AD_Sequence_ID from AD_Sequence where name='WeeklyDataNewMovementSeq'" +
				"");
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Sequence_ID=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_Sequence_ID;
	}
	
	
	private int GetMaxNewMovementID() throws Exception
	{
		int max_movement_seq = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("select max(M_movement_id) from M_movement");
		log.fine("SQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if(rs.next())
			{
				max_movement_seq = rs.getInt(1);
			}
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
		}
		catch (Exception e)
		{
			
		}
		
		return max_movement_seq;
		
	}
	
	/**
	 * 
	 * @param currentnext,processTarget
	 * @return an arraylist for processed data
	 * @throws Exception
	 */
	/**Newly added by priyanka,Nov4,2019**/
	private ArrayList getMovementNewdata(int currentnext,int processTarget) throws Exception 
	{
		mvNewProductionList.clear();
		StringBuffer sql = new StringBuffer("");
		int next_ID = currentnext+processTarget;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		
		sql.append(
				" select	m_movement.movementdate,m_movementline.m_attributesetinstance_id,"+
				" ad_org.ad_org_id,m_product.m_product_id,m_product.value as code, "+
				" (split_part(m_attributesetinstance.description,'_','1')) as flock,"+
				" m_product.name as product,m_locator.m_locator_id,"+
				" m_movementline.m_locatorto_id,sum(coalesce(case when  m_attributeinstance.m_attribute_id = 1000018 "+
				" and m_attributeinstance.value='A' then (m_movementline.movementqty) end , 0)) as A_movementqty, "+ 
				" sum(coalesce(case when  m_attributeinstance.m_attribute_id = 1000018 "+ 
				" and m_attributeinstance.value='B' then (m_movementline.movementqty) end , 0)) as B_movementqty "+
				" from m_movement"+
				" join m_movementline on m_movementline.m_movement_id = m_movement.m_movement_id "+ 
				" join m_product on m_movementline.m_product_id = m_product.m_product_id "+
				" join m_locator on m_movementline.m_locator_id = m_locator.m_locator_id "+
				" join ad_org on m_movement.ad_org_id = ad_org.ad_org_id "+
				" join m_attributesetinstance on m_movementline.m_attributesetinstanceto_id = m_attributesetinstance.m_attributesetinstance_id "+
				" join m_attributeinstance on m_attributeinstance.m_attributesetinstance_id=m_attributesetinstance.m_attributesetinstance_id "+
				" where "+
				//" m_movement.movementdate between '2019-02-24' and '2019-03-02' "+
				" m_movement.description like 'Egg Sorting%' and " +
				" m_movement.m_movement_id between "+currentnext+ " and " +next_ID +
				" and m_product.value like '___777' "+
				" and m_attributeinstance.m_attribute_id = 1000018 "+
				" and cast(m_movement.created as date) < '2022-02-19'" +
				//" and ((split_part(m_attributesetinstance.description,'_','1')) ='1801') "+
				" and (split_part(m_attributesetinstance.description,'_','3')) in('A', 'B') "+
				" group by flock,m_locator.m_locator_id,ad_org.ad_org_id,m_movement.movementdate,m_product.m_product_id,"+
				" m_product.value,m_product.name,m_locator.value,m_movementline.m_locatorto_id,"+
				" m_movementline.m_attributesetinstance_id"+
				" "
				);
		
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while(rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getTimestamp(1));
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				line.add(rs.getInt(4));
				line.add(rs.getString(5));
				line.add(rs.getString(6));
				line.add(rs.getString(7));
				line.add(rs.getInt(8));
				line.add(rs.getInt(9));
				line.add(rs.getBigDecimal(10));
				line.add(rs.getBigDecimal(11));
				mvNewProductionList.add(line);
				
			}
		
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
		
		}
		
		
		
		
		return mvNewProductionList;
	}

}	//	
