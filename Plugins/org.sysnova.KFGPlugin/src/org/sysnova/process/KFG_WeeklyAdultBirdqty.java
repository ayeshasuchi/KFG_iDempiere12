/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
 * Copyright (C) 2003-2008 e-Evolution,SC. All Rights Reserved.               *
 *****************************************************************************/
package org.eevolution.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_KFG_WeeklyData;

//##################### Start: T20 ##################
/*
 
import org.eevolution.model.MHRAttendance;
import org.python.core.exceptions; 
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_KFG_Warehouse;
import java.util.logging.Level;

import java.sql.Time;
import org.compiere.model.X_M_AttributeValue;
 * */

//##################### End: T20 ####################


/**
 *	Update weeklydata Data
 *	
 *  @author 
 *  @version $Id: UpdateWarehouseData.java,v 1.0 2005/10/05 04:58:38 ogomezi Exp $
 */
public class KFG_WeeklyAdultBirdqty extends SvrProcess
{
	
	protected void prepare ()
	{
	}	//	prepare


	protected String doIt () throws Exception
	{
		
	
		/**
		 * First pick up the distinct flock id
		 */
		int count = 0;
		int updated = 0;
		int numberOfFlock = 0;
		
		String sql = "SELECT Name FROM M_Attributevalue WHERE AD_Client_ID = 1000000 " +
					"AND M_Attribute_ID = 1000011 AND isActive = 'Y' Order By M_Attributevalue_ID";
	
							PreparedStatement pstmt = null;
							try
							{
								pstmt = DB.prepareStatement (sql, get_TrxName());
								ResultSet rs = pstmt.executeQuery ();
								while (rs.next ())
								{
									String flock = rs.getString("Name");
									if(flock.length() <=  0 )
										continue;
									/**
									 * Now pick up the complete line of this flock
									 * this query fetching bird quantity
									 */
				String InnerSql = "select	m.ad_org_id, " +  
						"m.m_locator_id, " +
						"m.movementdate, " +
						"n.m_product_id, " +
						"n.value, " +
						"n.murgi, " +
						
						"m.egg_value, " +
						"m.flock, " +
						"m.quantity " +
						
					"from  " +
					"(  " +
					"select  a.ad_org_id, "   +
						"a.m_production_id, "  +
						"b.m_productionplan_id, " +   
						"b.m_locator_id,  " +
						"a.movementdate,  " +
						"b.m_product_id,  " +
						"m_product.value as egg_value, " +  
						"m_product.name as egg_name, " +
						"b.productionqty as egg_qty, "  +
						"(split_part(m_attributesetinstance.description,'_','1')) as flock, " +

						"coalesce(split_part(b.description,'=','1'),'0') as murgi_value, " +
						"to_number('0' || split_part(b.description,'=','2'),'9999999') as quantity " +
						
								"from 	m_production a   " +
									"join m_productionplan b on a.m_production_id=b.m_production_id "   +
									"join m_productionline c on b.m_productionplan_id=c.m_productionplan_id "  +
									"join m_attributesetinstance on (c.m_attributesetinstance_id=m_attributesetinstance.m_attributesetinstance_id) "  + 
									"join m_product on b.m_product_id=m_product.m_product_id  " +
									"join m_locator on b.m_locator_id=m_locator.m_locator_id  " +
								"where 	b.productionqty > 0  " +
									"and a.ad_client_id = 1000000 "  +
									"and (split_part(m_attributesetinstance.description,'_','1')) ='"+flock +"' " + 
									"and m_product.value like '%777'  " +
									"AND a.created > (select COALESCE(max(created),(select min(created) from m_production)) from KFG_WeeklyData WHERE (value like '%999%') and flock = '"+flock+"') " +
									
					") as m left outer join   " +
					
					"( " +
					"select	m_product.m_product_id, " +   
						"m_product.value,  " +
						"m_product.name as murgi, "   +
						"m_product_bom_id,m_productbom_id " +
					"from 	m_product_bom  " +
						"join m_product on m_product_bom.m_product_id=m_product.m_product_id " +
					"where 	m_product_bom.ad_client_id=1000000  " +
						"and m_product_bom.bomtype='P' " +
						"and (m_product.value='215999' or m_product.value='225999' or m_product.value='235999' or m_product.value='245999' or " + 
						"m_product.value='255999' or m_product.value='111999' or m_product.value='113999' or m_product.value='141999' or  " +
						"m_product.value='143999' or m_product.value='325999' or m_product.value='265999')   " +
					") as n on  " +
					"m.m_product_id=n.m_productbom_id    order by m.movementdate ";

					

				
				
				//For a single flock, the week increment will be continuous.
				PreparedStatement InnerPstmt = null;
				try
				{
					InnerPstmt = DB.prepareStatement (InnerSql, get_TrxName());
					ResultSet InnerRs = InnerPstmt.executeQuery ();
					log.warning("Start of Flock = "+flock);
					int thisFlockRecord = 0;
					int weekForThisBird = 0;
					//int numberOfFlock = 0;
					while (InnerRs.next ())
					{
						BigDecimal quantity = Env.ZERO;
						if(InnerRs.getBigDecimal("quantity")!=null)
						{
							quantity = InnerRs.getBigDecimal("quantity");	
						}
						else
						{
							log.warning("Error in quantity");
							continue;
						}
						//ignore zero quantity
						
						if(quantity.compareTo(BigDecimal.ZERO) == 0)
						continue;
													
							
					    String Value = "";
						if(InnerRs.getString("Value") != null)
						{
							Value = InnerRs.getString("Value");
							if(Value.length() < 1)
								continue;
						}
						
											
						//int m_attributesetinstance_id = InnerRs.getInt("m_attributesetinstance_id");
						//if (m_attributesetinstance_id <= 0 )
							//continue;
						int ad_org_id = InnerRs.getInt("ad_org_id");
						int M_Product_ID = InnerRs.getInt("M_Product_ID");
						int m_locator_id = InnerRs.getInt("M_Locator_ID");
						Timestamp mvmtdate = InnerRs.getTimestamp("movementdate");
					

								if(!isInWarehouse(flock, Value)) //Data not in KFG_WeeklyDate table , KFG_WeeklyDate is empty
								{
									//at present we are considering only production and growing.
									//So other type of data will not be inserted
									if(isGrowing(flock, Value) || isProduction(flock, Value))
									{
										//insert a new record
										X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
										weeklydata.setAD_Org_ID(ad_org_id);
										weeklydata.setM_Product_ID(M_Product_ID);
										weeklydata.setM_Locator_ID(m_locator_id);
										weeklydata.setFlock(flock);
										weeklydata.setValue(Value);
										weeklydata.setStartDate(mvmtdate);
										weeklydata.setCloseDate(mvmtdate);
										weeklydata.setquantity(quantity);
										weeklydata.setDay(Env.ONE);
					
										//It is the first week
										if(isGrowing(flock, Value))
										{
											weeklydata.setWeek(Env.ONE);
											if ((Value.startsWith("215") || Value.startsWith("225") || Value.startsWith("235") || Value.startsWith("245") || Value.startsWith("255") || Value.startsWith("265")
													|| Value.startsWith("111") || Value.startsWith("113") || Value.startsWith("141") || Value.startsWith("143") 
													|| Value.startsWith("325") || Value.startsWith("335")
													) && (!Value.endsWith("999")))
											{
											weeklydata.setType(X_KFG_WeeklyData.TYPE_GF);
											}
											else if ((Value.startsWith("216") || Value.startsWith("226") || Value.startsWith("236")  || Value.startsWith("246") || Value.startsWith("256") || Value.startsWith("266")
													|| Value.startsWith("112") || Value.startsWith("114") ||  Value.startsWith("142") || Value.startsWith("144")
													|| Value.startsWith("326") || Value.startsWith("336")
													) && (!Value.endsWith("999")))
											{
											weeklydata.setType(X_KFG_WeeklyData.TYPE_GM);
											}
												
										}
										else if(isProduction(flock, Value))
										{
											//weekForThisBird += 1;
											//weeklydata.setWeek(new BigDecimal(weekForThisBird));
											weeklydata.setWeek(Env.ONE);
																						
											if((Value.startsWith("216") || Value.startsWith("226") || Value.startsWith("236") || Value.startsWith("246") || Value.startsWith("256") || Value.startsWith("266")
													|| Value.startsWith("112") || Value.startsWith("114") ||  Value.startsWith("142") || Value.startsWith("144")
													|| Value.startsWith("326") || Value.startsWith("336")
													) && (Value.endsWith("999")))
											{
											weeklydata.setType(X_KFG_WeeklyData.TYPE_PM);
											}
											else if ((Value.startsWith("215")  || Value.startsWith("225")  || Value.startsWith("235") || Value.startsWith("245") || Value.startsWith("255") || Value.startsWith("265") 											
													|| Value.startsWith("111") || Value.startsWith("113") || Value.startsWith("141") || Value.startsWith("143") 
													|| Value.startsWith("325") || Value.startsWith("335")
													) && (Value.endsWith("999")))
											{
											weeklydata.setType(X_KFG_WeeklyData.TYPE_PF);
											}
											
										}
										
										if(!weeklydata.save())  // if does not save then
										{
											log.warning("Error saving in the KFG_WeeklyData table");
										}
										else
										{
											
											count++;
											thisFlockRecord += 1;
										}
									}
									
								}  // end of initial insert into table when no data into table
								
								
								else //Data already is in KFG_WeeklyDate table 
								{
									
									int KFG_WeeklyData_ID = 0;
									String dataType ="";
									if(isProduction(flock, Value))
									{
										//it is production, so same product id
										//sql = "SELECT COALESCE(max(KFG_WeeklyData_ID),0) FROM KFG_WeeklyData WHERE flock = '"+flock+"' AND Value = '"+Value+"'";
										/*sql = "SELECT 	COALESCE(max(KFG_WeeklyData_ID),0),COALESCE(max(week),0) FROM KFG_WeeklyData WHERE flock = '"+flock+"' " +
										  "AND substring(value from 1 for 3) = '"+Value+"' " +
										  "and value like '%999%' ";*/
										
										sql = "SELECT 	COALESCE(max(KFG_WeeklyData_ID),0),COALESCE(max(week),0) FROM KFG_WeeklyData WHERE flock = '"+flock+"' " +
										  "AND value = '"+Value+"' " +
										  "and value like '%999%' ";
										
										
										//X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
										KFG_WeeklyData_ID = DB.getSQLValue(get_TrxName(), sql);
										
										if((Value.startsWith("216") || Value.startsWith("226") || Value.startsWith("236") || Value.startsWith("246") || Value.startsWith("256") || Value.startsWith("266")
												|| Value.startsWith("112") || Value.startsWith("114") || Value.startsWith("142") || Value.startsWith("144")
												|| Value.startsWith("326") || Value.startsWith("336")
												) && (Value.endsWith("999")))
										{
											dataType = (X_KFG_WeeklyData.TYPE_PM);
										}
										else if((Value.startsWith("215") || Value.startsWith("225") || Value.startsWith("235") || Value.startsWith("245") || Value.startsWith("255") || Value.startsWith("265")
												|| Value.startsWith("111") || Value.startsWith("113") || Value.startsWith("141") || Value.startsWith("143") 
												|| Value.startsWith("325") || Value.startsWith("335")
												) && (Value.endsWith("999")))
										{
											dataType = (X_KFG_WeeklyData.TYPE_PF);
										}
										
									}
									else if(isGrowing(flock, Value))
									{
										//it is a growing bird. Product ID Different, but should be kept 7 days data in a row
										String birdGroup = Value.substring(0,3);
										try
										{
											//sql = "SELECT COALESCE(max(KFG_WeeklyData_ID),0) FROM KFG_WeeklyData WHERE flock = '"+flock+"' AND substring(value from 1 for 3) = '"+birdGroup+"'";
											
											sql = "SELECT 	COALESCE(max(KFG_WeeklyData_ID),0),COALESCE(max(week),0) FROM KFG_WeeklyData WHERE flock = '"+flock+"' " +
											  "AND substring(value from 1 for 3) = '"+birdGroup+"' " +
											  "and value not like '%999%' ";
											
											KFG_WeeklyData_ID = DB.getSQLValue(get_TrxName(), sql);
										}
										catch(Exception ex)
										{
											log.warning(ex.getMessage());
										}
										
										if ((Value.startsWith("215") || Value.startsWith("225") || Value.startsWith("235") || Value.startsWith("245") || Value.startsWith("255") || Value.startsWith("265")
												|| Value.startsWith("111") || Value.startsWith("113") || Value.startsWith("141") || Value.startsWith("143") 
												|| Value.startsWith("325") || Value.startsWith("335")
												) && (!Value.endsWith("999")))
										{
											dataType = X_KFG_WeeklyData.TYPE_GF;
										}
										else if ((Value.startsWith("216") || Value.startsWith("226") || Value.startsWith("236") || Value.startsWith("246") || Value.startsWith("256") || Value.startsWith("266")
												|| Value.startsWith("112") || Value.startsWith("114") || Value.startsWith("142") || Value.startsWith("144") 
												|| Value.startsWith("326") || Value.startsWith("336")
												) && (!Value.endsWith("999")))
										{
											dataType = X_KFG_WeeklyData.TYPE_GM;
										}
										
									}
										
									if(KFG_WeeklyData_ID > 0)
									{
										X_KFG_WeeklyData warehouse = new X_KFG_WeeklyData(getCtx(),KFG_WeeklyData_ID,get_TrxName());
										
										Timestamp startdate = warehouse.getStartDate();
										//To skip already updated data
										Timestamp closedate = warehouse.getCloseDate();
										//String value = warehouse.getValue();
																				
										//if((mvmtdate.before(closedate) || mvmtdate.equals(closedate)) & (value.equals(value)))
										//continue;
										
										int interval = getInterval(mvmtdate, startdate);
										
										if(interval < 7 && interval >= 0)
										{
											try
											{
/*											//It is the data for same week, so update the average. No need to enter new row
												BigDecimal newDay = warehouse.getDay().add(Env.ONE); //increment Day
												//BigDecimal newWeight = (warehouse.getquantity().multiply(warehouse.getDay()).add(quantity)).divide(newDay,4,BigDecimal.ROUND_HALF_DOWN); //calculate average
												//BigDecimal newWeight = (warehouse.getquantity().add(quantity)); //calculate week sum
												BigDecimal newWeight = quantity; //calculate week sum
												warehouse.setquantity(newWeight);
												warehouse.setDay(newDay);
												//Close Date:: Data is updated upto this date
												warehouse.setCloseDate(mvmtdate);
												if(!warehouse.save())
												{
													log.warning("Could not update KFG_WeeklyData data");
												}
												else
												{
													updated++;
												}*/
											}
											catch(Exception ex)
											{
												log.warning(ex.getMessage());
											}
											
										}//update of existing row
										//now if it is greater than 7, then create a new row for this 
										else if(interval >= 7)
										{
											try
											{
												//It is the data for another week, so create a new row
												X_KFG_WeeklyData warehouseNewWeek = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
												
												BigDecimal newDay = Env.ONE; //increment Day
												BigDecimal newWeight = quantity; //no need to average. it is the first entry for this week
												warehouseNewWeek.setAD_Org_ID(ad_org_id);
												warehouseNewWeek.setM_Product_ID(M_Product_ID);
												warehouseNewWeek.setM_Locator_ID(m_locator_id);
												warehouseNewWeek.setValue(Value);
												warehouseNewWeek.setStartDate(mvmtdate);
												warehouseNewWeek.setCloseDate(mvmtdate);
												warehouseNewWeek.setquantity(newWeight);
												
												//BigDecimal newWeek = warehouse.getWeek().add(Env.ONE); //increment Week
												BigDecimal newWeek = warehouse.getWeek().add(Env.ONE); //increment Week
												weekForThisBird = newWeek.intValue(); 
												warehouseNewWeek.setWeek(newWeek);
												warehouseNewWeek.setDay(newDay);
												warehouseNewWeek.setFlock(flock);
												warehouseNewWeek.setType(dataType);
												if(!warehouseNewWeek.save())
												{
													log.warning("Error creating new week in the X_KFG_WeeklyData table");
												}
												else
												{
													count++;
													thisFlockRecord += 1;
												}
											}
											catch(Exception ex)
											{
												log.warning(ex.getMessage());
											}
																			
										}//create a new row for existing product 
									}//KFG_Warehouse_ID > 0
									
								} //it is already in warehouse

								// end of testing code 
			
							} //end of inner while loop block
					
					
					InnerRs.close ();
					InnerPstmt.close ();
					InnerPstmt = null;
					
					numberOfFlock += 1;
					log.warning("End of Flock = "+flock+". Number of flock processed = "+numberOfFlock);
					log.warning(""+thisFlockRecord+" record(s) are inserted for Flock = "+flock);
					
				}	// end of inner try block
				
				catch(Exception e)
				{
					System.out.println("Record didn't save cause : " +e.getMessage());
				}  // end of inner catch block
				
			} // end of outer while loop block
		} // end of outer try block 
		
		catch(Exception e)
		{
			System.out.println("");
		} // end of outer catch block
		return "OK. Created = "+count+". Updated = "+updated;
	} // end of doIT() block
	
	
	// this is function declaration which is outside doIT() and function function defination inside inner while loop
	boolean isInWarehouse(String flock, String Value)
	{
		if(Value.endsWith("777"))
		{
			//it is production, so same product id
			String sql = "SELECT count(*) FROM KFG_WeeklyData WHERE flock = '"+flock+"' AND Value = '"+Value+"' ";
			int count = DB.getSQLValue(get_TrxName(), sql);
			if(count > 0)
				return true;
			else
				return false;
		}
		if(Value.startsWith("111") || Value.startsWith("112") ||Value.startsWith("113") || Value.startsWith("114")
				|| Value.startsWith("141")  || Value.startsWith("142")  ||Value.startsWith("143")  || Value.startsWith("144")
				|| Value.startsWith("215")  || Value.startsWith("216")  || Value.startsWith("225") || Value.startsWith("226")
				|| Value.startsWith("235")  || Value.startsWith("236")  || Value.startsWith("245") || Value.startsWith("246")
				|| Value.startsWith("255")  || Value.startsWith("256")  || Value.startsWith("265") || Value.startsWith("266")
				|| Value.startsWith("325")  || Value.startsWith("335")  || Value.startsWith("326")  || Value.startsWith("336") 
				)
		{
			int age = Integer.parseInt(Value.substring(3,6));
			if((age >= 0 && age <= 175) )
			{
				//it is a growing bird. Product ID Different, but should be kept 7 days data in a row
				String birdGroup = Value.substring(0,3);
				String sql = "SELECT count(*) FROM KFG_WeeklyData WHERE flock = '"+flock+"' AND substring(value from 1 for 3) = '"+birdGroup+"'";
				int count = DB.getSQLValue(get_TrxName(), sql);
				if(count > 0)
					return true;
				else
					return false;
			}
			else if ((Value.endsWith("999")))
				{
				String birdGroup1 = Value.substring(3,6);
				String birdGroup2 = Value.substring(0,3);
				String sql = "SELECT count(*) FROM KFG_WeeklyData WHERE (value like '%999%') and flock = '"+flock+"' AND substring(value from 4 for 6) = '"+birdGroup1+"' and substring(value from 1 for 3) = '"+birdGroup2+"' ";
				int count = DB.getSQLValue(get_TrxName(), sql);
				if(count > 0)
				return true;
				else
				return false;
				}
			
		}
		return false;
	}
	
	boolean isGrowing(String flock, String Value)
	{
		if(Value.endsWith("777"))
		{
			return false;
		}
		else if((Value.startsWith("111")   || Value.startsWith("112")  || Value.startsWith("113") || Value.startsWith("114")
				|| Value.startsWith("141") || Value.startsWith("142")  || Value.startsWith("143") || Value.startsWith("144")
				|| Value.startsWith("215") || Value.startsWith("216")  || Value.startsWith("225") || Value.startsWith("226")
				|| Value.startsWith("235") || Value.startsWith("236")  || Value.startsWith("245") || Value.startsWith("246")
				|| Value.startsWith("255") || Value.startsWith("256")  || Value.startsWith("265") || Value.startsWith("266")
				|| Value.startsWith("325") || Value.startsWith("335")  || Value.startsWith("326") || Value.startsWith("336")
				) & (!Value.endsWith("999")))
		{
			int age = Integer.parseInt(Value.substring(3,6));
			//if( Value.endsWith("999") || (age >= 0 && age <= 175) )
			if((age >= 0 && age <= 175))
			{
				return true;
			}
		}
		return false;
	}
	
	boolean isProduction(String flock, String Value)
	{
		if(Value.endsWith("999"))
		{
			return true;
		}
		return false;
	}
	
	int getInterval(Timestamp mvmtdate, Timestamp startdate)
	{
		long d1 = startdate.getTime();
		long d2 = mvmtdate.getTime();
		
		int interval = (int)((d2-d1)/(1000*60*60*24));
		
		return interval;
	}
	
	
	
	
	
	
	
	
	
} // end of class block
	
				
						
						
							

	
	