/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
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

import java.math.*;
import java.sql.*;
import java.util.*;
import java.util.logging.*;

//import net.sf.jasperreports.engine.JasperCompileManager;
//import net.sf.jasperreports.engine.JasperFillManager;
//import net.sf.jasperreports.engine.JasperPrint;
//import net.sf.jasperreports.engine.JasperReport;
//import net.sf.jasperreports.engine.design.JasperDesign;
//import net.sf.jasperreports.engine.xml.JRXmlLoader;

import org.compiere.model.*;
import org.compiere.print.*;
import org.compiere.process.*;
import org.compiere.util.*;

/**
 *  Flock  Report 
 *
 *  @author Muntasim 
 *  @version $Id: FlockReport1.java,v 1.0 2009/01/21 
 */
public class FlockReport1 extends SvrProcess
{
	/**	Period Parameter				*/

	/**	Org Parameter					*/
	private int					p_wareHouse_ID = 0;
	private int					p_AD_Org_ID = 0;
	private Timestamp			p_From = null;
	/**	Start Time						*/
	private long 				m_start = System.currentTimeMillis();
	int AD_Client_ID=0;

	/**	Report Definition				*/
	ArrayList productList =new ArrayList();
	
	HashSet productIDList =new HashSet();
	HashSet attibuteSetInstanceIDList =new HashSet();
	HashSet locatorIDList =new HashSet();
	
	String trxName="flockReportTrx";
	
	
	protected String doIt() throws Exception 
	{
		int AD_PInstance_ID=getAD_PInstance_ID();
		

		insertPInstancePara();
		
		
		int T_ReportMaster_ID=0;
		int T_ReportDetail_ID=0;
		String sql="";
		//System.out.println("FlockReport1::getAD_PInstance_ID()::"+getAD_PInstance_ID());
		
		productList=getProductList(p_wareHouse_ID);
		
		Timestamp now = new Timestamp(System.currentTimeMillis());
		//System.out.println("FlockReport1::doIt::"+now);
		
		HashMap transactionInfo_hm=getTransactionInfo(productList);
		HashMap productionInfo_hm=getProductionInfo(productList);
		HashMap T_ReportMaster_ID_hm=getProductionInfo(productList);
		//
		System.out.println("FlockReport1::transactionInfo_hm::"+transactionInfo_hm);
		System.out.println("\n\n\n\nFlockReport1::productionInfo_hm::"+productionInfo_hm);
		
		
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			int productId=0;
			String productName="";
			String attributesetInstanceFrom="";
			String availableQty="";
			String locatorName="";
			String flockId="";
			String age="";
			String lightHrs="";
			String waterCons="";
			String maxTemp="";
			String minTemp="";
			String attributesetInstanceFromId="";
			String locatorId="";
			String soldQty="0";
			String mortalityQty="0";
			String movementPlusQty="0";
			String movementMinusQty="0";
			String movementQty="0/0";
			//System.out.println("productLine::"+productLine);
			String key="";
			for(int k=0;k<productLine.size();k++)
			{
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				//System.out.println(pp);
				productId=pp.getKey();
				productName=pp.getName();
				
				MProduct product = new MProduct(Env.getCtx(),productId,trxName);
				String productValue=product.getValue();
				String subStr2="";
				try
				{
						subStr2=productValue.substring(3, 6);
						age=subStr2;
				}
				catch (Exception e)
				{
				     System.out.println("e"+e.getMessage());
				} 

				attributesetInstanceFrom=(String)productLine.get(2);
				availableQty=(String)productLine.get(3);
				locatorName=(String)productLine.get(5);
				
				attributesetInstanceFromId=(String)productLine.get(4);
				locatorId=(String)productLine.get(6);

				try
				{
					flockId=(String)productLine.get(6);
				}
				catch(Exception e)
				{
					flockId="Not Found";
				}

				try
				{
					lightHrs=(String)productLine.get(7);
				}
				catch(Exception e)
				{
					lightHrs="Not Found";
				}
				try
				{
					waterCons=(String)productLine.get(8);
				}
				catch(Exception e)
				{
					waterCons="Not Found";
				}
				try
				{
					maxTemp=(String)productLine.get(9);
				}
				catch(Exception e)
				{
					maxTemp="Not Found";
				}
				try
				{
					minTemp=(String)productLine.get(10);
				}
				catch(Exception e)
				{
					minTemp="Not Found";
				}
			}
			
			key=productId+"-"+attributesetInstanceFromId+"-"+locatorId;
			if(transactionInfo_hm.containsKey(key))
			{
				
				//System.out.println("CONTAINS::"+key);
				HashMap sumHm=(HashMap)transactionInfo_hm.get(key);
				if(sumHm.containsKey("C-"))
				{
					soldQty=(String)sumHm.get("C-");
				}
				if(sumHm.containsKey("I-"))
				{
					mortalityQty=(String)sumHm.get("I-");
				}
				if(sumHm.containsKey("M+"))
				{
					movementPlusQty=(String)sumHm.get("M+");
				}
				if(sumHm.containsKey("M-"))
				{
					movementMinusQty=(String)sumHm.get("M-");
				}
				movementQty=movementPlusQty+"/"+movementMinusQty;
			}
			
			sql = "INSERT INTO T_ReportMaster (AD_PInstance_ID,T_ReportMaster_ID" +
					",Col_0,Col_1,Col_2 " +
					",Col_3,Col_4,Col_5" +
					",Col_6,Col_7,Col_8" +
					",Col_9,Col_10,Col_11" +
					") " +
					"values " +
					"(" +
					""+AD_PInstance_ID+","+T_ReportMaster_ID+"," +
					"'"+locatorName+"'," +
					"'"+productName+"'," +
					"'"+flockId+"'," +
					"'"+age+"'," +
					"'"+availableQty+"'," +
					"'"+mortalityQty+"','"+soldQty+"','"+movementQty+"','" +
					""+lightHrs+"','"+waterCons+"'," +
					"'"+maxTemp+"','"+minTemp+"'" +
					");";
			System.out.println("insertSql::"+sql);
			DB.executeUpdate(sql, null);
			
			Vector v=new Vector();
			v.add(0,""+T_ReportMaster_ID);
			v.add(1,""+availableQty);
			T_ReportMaster_ID_hm.put(key, v);
			T_ReportMaster_ID++;
		}	
		
		
		//insert into details table
		Set entries = T_ReportMaster_ID_hm.entrySet();
		System.out.println("entries:::=================================================="+entries);
	    Iterator it = entries.iterator();
	    Vector v=new Vector();
	    while (it.hasNext()) 
	    {
	      Map.Entry entry = (Map.Entry) it.next();
	      String key=(String)entry.getKey() ;
	      v=(Vector)entry.getValue();
	      System.out.println("v::"+v);
	      String T_ReportMaster_ID_str=(String)v.get(0) ;
	      String availableQty_str=(String)v.get(1) ;
	      if(productionInfo_hm.containsKey(key))
	      {
	    	  ArrayList rowList=(ArrayList)productionInfo_hm.get(key);
	    	  BigDecimal availableQty=new BigDecimal(availableQty_str);
    		  
	    	  for (int j = 0; j < rowList.size(); j++)
			  {
	    		  String movementqty_rowList="",m_product_id_rowList="",product_value_rowList="",product_category_rowList="",product_name_rowList="";
	    		  Vector cols=(Vector)rowList.get(j);
				  m_product_id_rowList=(String)cols.get(0);
				  product_name_rowList=(String)cols.get(1);
				  product_value_rowList=(String)cols.get(2);
				  movementqty_rowList=(String)cols.get(3);
				  product_category_rowList=(String)cols.get(4);
				  
				  BigDecimal movementqty=new BigDecimal(movementqty_rowList);
				  
				  BigDecimal actual_movementqty=movementqty.multiply(availableQty);
				  
				  T_ReportMaster_ID=Integer.parseInt(T_ReportMaster_ID_str);
				  
					sql = "INSERT INTO T_ReportDetail (AD_PInstance_ID,T_ReportMaster_ID,T_ReportDetail_ID" +
					",Col_0,Col_1,Col_2 " +
					",Col_3,Col_4" +
					") " +
					"values " +
					"(" +
					""+AD_PInstance_ID+","+T_ReportMaster_ID+","+T_ReportDetail_ID+"," +
					"'"+m_product_id_rowList+"'," +
					"'"+product_name_rowList+"'," +
					"'"+product_value_rowList+"'," +
					"'"+actual_movementqty+"'," +
					"'"+product_category_rowList+"'" +
					");";
					T_ReportDetail_ID++;
			        System.out.println("insertSql::"+sql);
					DB.executeUpdate(sql, null);
			 }//end for	
	      }// end if productionInfo_hm.containsKey(key)
	      else
	      {
	    	  System.out.println("productionInfo_hm.containsKey(key) xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
	      }
	    }//T_ReportMaster_ID_hm while loop
		return null;
	}
	
	protected void prepare() 
	{
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp now = new Timestamp(System.currentTimeMillis());
		//System.out.println("FlockReport1::prepare::"+now);
//		Parameter
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() != null)
			{
				if (name.equals("M_Warehouse_ID"))
				{
					p_wareHouse_ID = para[i].getParameterAsInt();
				}	
				if (name.equals("DateFrom"))
				{
					p_From = (Timestamp)para[i].getParameter();
				}	
				//System.out.println("FlockReport1::name::"+name+"----param::"+para[i].getParameter());
			}
		}
		getProcessInfo().setTitle("");
		
	}
	
	public ArrayList getProductList(int M_Warehouse_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				" s.QtyOnHand AS QtyAvailable,"+ //5   
				//-- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				//--  Locator Name
				" ,l.value "+// 9
				//" FROM M_Storage s"+    //Ayesha
				" FROM M_StorageOnHand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " 
				//"  s.AD_Org_ID="+AD_Org_ID+" " 
				//+" AND s.M_Locator_ID="+M_Locator_ID
				+" l.M_Warehouse_ID="+M_Warehouse_ID
				+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				//get filter by product category Bird
				 " and p.M_Product_ID in"+ 
				"("+
				" select m_product_id from m_product p,m_product_category pc"+ 
				" where "+
				" p.m_product_category_id =pc.m_product_category_id and"+ 
				" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Bird' and ad_client_id="+AD_Client_ID+" )"+
				" )" +
				// quantity can not be zero
				
				//////////////////////change 7 march
				" AND  (s.QtyOnHand)!=0 " +
				"");

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					int productId=rs.getInt(1);
					String productName=rs.getString(2);
					String attributesetInstanceFrom=rs.getString(8);
					String quantity=rs.getString(5);
					String attributesetInstanceFromId=rs.getString(6);
					String locatorName=rs.getString(9);
					String locatorId=rs.getString(4);
					
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(8));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(6));      //=================line4[attrib set from id]
					line.add(rs.getString(9));      //=================line5 locator name
					line.add(rs.getString(4));      //=================line6 locator id
					data.add(line);
					
					//
					productIDList.add(""+productId);
					attibuteSetInstanceIDList.add(""+attributesetInstanceFromId);
					locatorIDList.add(""+locatorId);
					
					String nextToken="";
					String flockId="";
					String lightHrs="";
					String waterCons="";
					String maxTemp="";
					String minTemp="";
					if(attributesetInstanceFrom !=null && !attributesetInstanceFrom.equals("---"))
					{	
						StringTokenizer st = new StringTokenizer(attributesetInstanceFrom,"_");
						int count=0;
						while(st.hasMoreTokens()) 
						{
							nextToken = st.nextToken();
							if(count==0)
							{
								flockId=nextToken;
								line.add(nextToken);
							}
							if(count==1)
							{
								lightHrs=nextToken;
								line.add(nextToken);
							}
							if(count==2)
							{
								waterCons=nextToken;
								line.add(nextToken);
							}
							if(count==3)
							{
								maxTemp=nextToken;
								line.add(nextToken);
							}
							if(count==4)
							{
								minTemp=nextToken;
								line.add(nextToken);
							}
							count++;
							//System.out.println(nextToken);
						}
					}	
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//System.out.println("data::"+data);
		return data;
	}
	
	/**
	 * 	getWareHouseInfo
	 *	@return Get Name & organization Name of  WareHouse
	 */
	private Vector getWareHouseInfo(String M_Warehouse_ID)
	{
		Vector line=new  Vector();
		String sql = ""+
			" SELECT " +
			" M_Warehouse.Value, "+
			" ad_org.name "+
			" ,ad_org.ad_org_id "+
			" FROM  M_Warehouse ,ad_org "+
			" where M_Warehouse.ad_org_id=ad_org.ad_org_id "+
			" AND M_Warehouse_ID="+M_Warehouse_ID
			;
			System.out.println("sql"+sql);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					line.add(rs.getString(1));             
					line.add(rs.getString(2));
					p_AD_Org_ID=rs.getInt(3);
				}
			rs.close();
			pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		return line;
	}	//	getWareHouses
	
	
	/**
	 * 	getTransactionInfo
	 *	@return Get Name & organization Name of  WareHouse
	 */
	private HashMap getTransactionInfo(ArrayList productList)
	{
		HashMap hm=new HashMap();
		int productId=0;
		String attributesetInstanceFromId="";
		String locatorId="";
		HashSet hs=new HashSet();
		ArrayList rowList=new ArrayList();
		String sql="";
		//get all rows from transaction table
		sql = ""+
		" select "+ 
		" movementtype,movementqty,m_inventoryline_id,m_product_id,m_attributesetinstance_id,m_locator_id "+
		" from m_transaction t"+ 
		" where "+
		" AD_Client_ID='"+AD_Client_ID+"' "+
		" AND AD_Org_ID='"+p_AD_Org_ID+"'  "+
		" AND MovementType in ('C-','I-','M-','M+') "+
		//get filter by product category Bird
		 " and t.M_Product_ID in"+ 
		"("+
		" select m_product_id from m_product p,m_product_category pc"+ 
		" where "+
		" p.m_product_category_id =pc.m_product_category_id and"+ 
		" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Bird' and ad_client_id=1000000 )"+
		" )" 
		+ " AND TRUNC(MovementDate)>="+DB.TO_DATE(p_From)+""+
		" AND TRUNC(MovementDate)<="+DB.TO_DATE(p_From)+""
		;
		System.out.println("sql"+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				String movementtype="",movementqty="",m_inventoryline_id=""
					,m_product_id="",m_attributesetinstance_id="",m_locator_id="";
				movementtype=rs.getString(1);
				movementqty=rs.getString(2);
				m_inventoryline_id=rs.getString(3);
				m_product_id=rs.getString(4);
				m_attributesetinstance_id=rs.getString(5);
				m_locator_id=rs.getString(6);
				
				Vector col =new  Vector();
				col.add(movementtype);   //  movementtype       
				col.add(movementqty);   //,movementqty,
				col.add(m_inventoryline_id);   //m_inventoryline_id,
				
				col.add(m_product_id);	//m_product_id,
				col.add(m_attributesetinstance_id);	//m_attributesetinstance_id,
				col.add(rs.getString(6));	//m_locator_id
				if(m_inventoryline_id !=null && m_inventoryline_id.equals("null"))
				{	
					hs.add(m_inventoryline_id);
				}
				rowList.add(col);
			}
		rs.close();
		pstmt.close();
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("-------------ex---------------"+e.getStackTrace());
		}

		//get allowable 'I-' where chage id =10000;
		String m_inventoryline_id_str="";
		Iterator itr = hs.iterator();
		while(itr.hasNext())
		{
			m_inventoryline_id_str=m_inventoryline_id_str+itr.next()+",";
		}
		HashSet hsNew=new HashSet();
		if(!m_inventoryline_id_str.equals(""))
		{
			m_inventoryline_id_str=m_inventoryline_id_str.substring(0, m_inventoryline_id_str.length()-1);
			//System.out.println("m_inventoryline_id_str::"+m_inventoryline_id_str);
			sql = ""+
			"select m_inventoryline_id,c_charge_id from m_inventoryline where m_inventoryline_id "+ 
			" in ("+m_inventoryline_id_str+") " +
			"and  c_charge_id=1000000" +
			"";
			//System.out.println("sql"+sql);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					hsNew.add(rs.getString(1));
				}
			rs.close();
			pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}	

		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			//System.out.println("productLine::"+productLine);
			ArrayList transactionList=new ArrayList();
			for(int k=0;k<productLine.size();k++)
			{
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				productId=pp.getKey();
				attributesetInstanceFromId=(String)productLine.get(4);
				locatorId=(String)productLine.get(6);
			}//productLine for loop end
			String key=productId+"-"+attributesetInstanceFromId+"-"+locatorId;
			HashMap sumHm=new HashMap();
			for (int j = 0; j < rowList.size(); j++)
			{
				String movementtype_rowList="",movementqty_rowList="0",m_inventoryline_id_rowList=""
					,m_product_id_rowList="",m_attributesetinstance_id_rowList="",m_locator_id_rowList="";
				
				Vector cols=(Vector)rowList.get(j);
				m_inventoryline_id_rowList=(String)cols.get(2);
				m_product_id_rowList=(String)cols.get(3);
				m_attributesetinstance_id_rowList=(String)cols.get(4);
				m_locator_id_rowList=(String)cols.get(5);
				
				String key_RowList=m_product_id_rowList+"-"+m_attributesetinstance_id_rowList+"-"+m_locator_id_rowList;

				//System.out.println("(key_RowList)::"+key_RowList);
				if(key.equals(key_RowList))
				{	
					//System.out.println("key.equals(key_RowList)::"+key.equals(key_RowList));
					movementtype_rowList=(String)cols.get(0);
					if(hm.containsKey(key))
					{
						//System.out.println("hm contains key");
						sumHm=(HashMap)hm.get(key);
					}
					else
					{
						//System.out.println("hm not contains key");
						sumHm=new HashMap();
					}

					int movementQty=0,movementQty_hm=0,totalMovementQty=0;
					movementqty_rowList=(String)cols.get(1);
					movementQty=Integer.parseInt(movementqty_rowList);
					
//					if(movementtype_rowList !=null && movementtype_rowList.equals("I-") && hsNew.contains(m_inventoryline_id_rowList))
//					{
//						continue;
//					}
					
					if(sumHm.containsKey(movementtype_rowList))
					{
						//System.out.println("sumHm contains movementtype_rowList ");
						String movementQty_str=(String)sumHm.get(movementtype_rowList);
						movementQty_hm=Integer.parseInt(movementQty_str);
						totalMovementQty=movementQty+movementQty_hm;
						sumHm.put(movementtype_rowList, ""+totalMovementQty);
					}
					else
					{
						//System.out.println("sumHm not contains movementtype_rowList ");
						sumHm.put(movementtype_rowList, movementqty_rowList);
					}
				}
				else
				{
					//System.out.println("NNNNN---key.equals(key_RowList)::"+key.equals(key_RowList));
				}
				hm.put(key, sumHm);
			}//rowList.size() for loop end
				//hm.put(key, sumHm);
		}//productList for loop end
		return hm;
	}	//	getWareHouses
	
	public void insertPInstancePara()
	{
		int AD_PInstance_ID=getAD_PInstance_ID();
		String sql="";
		Vector v=getWareHouseInfo(""+p_wareHouse_ID);
		String wareHouseName="",orgName="";
		//System.out.println("v::"+v);
		if(v !=null && v.size()>0)
		{
			wareHouseName=(String)v.get(0);
			orgName=(String)v.get(1);
		}
		MPInstancePara mPInstancePara=null;
		if(wareHouseName !=null && !wareHouseName.equals(""))
		{
			String parameterName="",stringParameter="";
			int seqNo=0;
			try
			{
				sql="select max(seqno) from AD_PInstance_Para where ad_pinstance_id="+getAD_PInstance_ID();
				//System.out.println("sql"+sql);
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					seqNo=rs.getInt(1);
					seqNo=seqNo+1;
				}
				rs.close();
				pstmt.close();
				}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
			parameterName="wareHouseName";
			stringParameter=wareHouseName;
			
			mPInstancePara=new MPInstancePara(Env.getCtx(),AD_PInstance_ID,seqNo);
			mPInstancePara.setParameter(parameterName, stringParameter);
			mPInstancePara.save();
		}
		
		if(orgName !=null && !orgName.equals(""))
		{
			String parameterName="",stringParameter="";
			int seqNo=0;
			try
			{
				sql="select max(seqno) from AD_PInstance_Para where ad_pinstance_id="+getAD_PInstance_ID();
				//System.out.println("sql"+sql);
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					seqNo=rs.getInt(1);
					seqNo=seqNo+1;
				}
				rs.close();
				pstmt.close();
				}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
			parameterName="orgName";
			stringParameter=orgName;
			mPInstancePara=new MPInstancePara(Env.getCtx(),AD_PInstance_ID,seqNo);
			mPInstancePara.setParameter(parameterName, stringParameter);
			mPInstancePara.save();
		}
	}


	
	/**
	 * 	getTransactionInfo
	 *	@return Get Name & organization Name of  WareHouse
	 */
	private HashMap getProductionInfo(ArrayList productList)
	{
		HashMap hm=new HashMap();
		int productId=0;
		String attributesetInstanceFromId="";
		String locatorId="";
		ArrayList rowList=new ArrayList();
		
		
		String sql="";
		
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			//System.out.println("productLine::"+productLine);
			for(int k=0;k<productLine.size();k++)
			{
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				productId=pp.getKey();
				attributesetInstanceFromId=(String)productLine.get(4);
				locatorId=(String)productLine.get(6);
			}//productLine for loop end
			String key=productId+"-"+attributesetInstanceFromId+"-"+locatorId;

				//get rows from m_productionline table
				sql = ""+
				
				" select pl.m_product_id ,pr.name,pr.value,round(pl.movementqty/productionqty,6),pc.name"+ 
				" from "+
				" m_productionline pl,m_product pr,m_product_category pc,m_productionplan pp"+
				" where "+
				" pl.m_product_id=pr.m_product_id and  "+
				" pr.m_product_category_id =pc.m_product_category_id and" +
				" pl.m_productionplan_id =  pp.m_productionplan_id and " +
				" pl.m_productionplan_id in "+
				" ( "+
				" select prodLine.m_productionplan_id "+ 
				" from "+
				" m_productionline prodLine ,m_productionplan  prodPlan,m_production prod "+ 
				" where  " +
				" prodLine.m_productionplan_id=prodPlan.m_productionplan_id   and" +
				" prod.m_production_id =  prodPlan.m_production_id and" +
				" prodLine.m_product_id ="+productId+"" +
				" and m_attributesetinstance_id = "+attributesetInstanceFromId+" " +
				" and prodLine.m_locator_id ="+locatorId+" " +
				" AND TRUNC(MovementDate)>="+DB.TO_DATE(p_From)+""+
				" AND TRUNC(MovementDate)<="+DB.TO_DATE(p_From)+
//				" AND TRUNC(MovementDate)>=TO_DATE('2009-01-27','YYYY-MM-DD') "+
//				" AND TRUNC(MovementDate)<=TO_DATE('2009-01-27','YYYY-MM-DD')"+
				" ) "+
				" and pl.M_Product_ID in "+
				"  ( "+
				"   select m_product_id from m_product p,m_product_category pc where p.m_product_category_id =pc.m_product_category_id and pc.m_product_category_id in (select m_product_category_id from m_product_category where name like 'Breeder Feed' or name like'Vaccine' or name like 'Medicine' or name like 'Chemical' " +
				//"   and ad_client_id=1000000 " +
				"   and ad_client_id="+AD_Client_ID+" " +
				
				"   ORDER BY p.m_product_category_id "+
				"  )"+
				" )"
		
				;
				System.out.println("sql"+sql+"\n\n");
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();

					while (rs.next())
					{
						String movementqty="",m_product_id="",product_value="",product_category="",product_name="";
						m_product_id=rs.getString(1);
						product_name=rs.getString(2);
						product_value=rs.getString(3);
						movementqty=rs.getString(4);
						product_category=rs.getString(5);

						Vector col =new  Vector();
						col.add(m_product_id);	//m_product_id,
						col.add(product_name);   //productname
						col.add(product_value);   //productValue
						col.add(movementqty);   //  movementQty
						col.add(product_category);	//product_category
						
						System.out.println("key::"+key+"--col---::"+col);
						if(!hm.containsKey(key))
						{
							rowList.add(col);
						}
					}
				rs.close();
				pstmt.close();
				}
				catch (Exception e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
					System.out.println("-------------ex---------------"+e.getStackTrace());
				}
				hm.put(key, rowList);
		}	
		return hm;
	}	//	getProductionInfo
}	//	FinReport
