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
package org.compiere.report;

import java.sql.*;
import java.util.*;
import java.util.logging.*;

import org.compiere.model.*;
import org.compiere.process.*;
import org.compiere.util.*;

/**
 *  Flock  Report 
 *
 *  @author Muntasim 
 *  @version $Id: FlockReport1.java,v 1.0 2009/01/21 
 */
public class FlockReport2 extends SvrProcess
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
		
		//productList=getProductList(p_wareHouse_ID);
		
		Timestamp now = new Timestamp(System.currentTimeMillis());
		//System.out.println("FlockReport1::doIt::"+now);
		
		HashMap transactionInfo_hm=getTransactionInfo(productList);
		//HashMap productionInfo_hm=getProductionInfo();
		HashMap productionInfo_hm=getProductionInfo(""+p_wareHouse_ID);
		
		//HashMap T_ReportMaster_ID_hm=getProductionInfo(productList);
		HashMap T_ReportMaster_ID_hm=new HashMap();
		//
		System.out.println("FlockReport2::transactionInfo_hm::"+transactionInfo_hm);
		System.out.println("\n\n\n\nFlockReport2::productionInfo_hm::"+productionInfo_hm);

		String  product_id="";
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
		String parent_product_category="";
		String product_category="";
		String productValue="";

		
	       ArrayList al1=new ArrayList();
	       Vector productLine=new Vector();
		Set entries = productionInfo_hm.entrySet();
	    Iterator it = entries.iterator();
	    while (it.hasNext()) 
	    {
	      Map.Entry entry = (Map.Entry) it.next();
	      System.out.println(entry.getKey() + "-->" + entry.getValue());
	      Vector v=new Vector();
	      v=(Vector)entry.getValue();

	        al1=(ArrayList)v.get(0);
	      	for(int i=0;i<al1.size();i++)
	      	{	
		      	productLine=(Vector)al1.get(i);
				//System.out.println("productLine::"+productLine);
				String key="";
				for(int k=0;k<productLine.size();k++)
				{
					product_id=(String)productLine.get(1);
					productName=(String)productLine.get(2);
					productValue=(String)productLine.get(3);
					parent_product_category=(String)productLine.get(5);
					product_category=(String)productLine.get(4);
						
					attributesetInstanceFrom=(String)productLine.get(9);
					availableQty=(String)productLine.get(0);
					locatorName=(String)productLine.get(7);
					
					attributesetInstanceFromId=(String)productLine.get(8);
					locatorId=(String)productLine.get(6);
				}//productLine vector for loop end
				
				key=product_id+"-"+attributesetInstanceFromId+"-"+locatorId;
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
				}//transactionInfo_hm if end
				
				String subStr2="";
				try
				{
						subStr2=productValue.substring(3, 6);
						age=subStr2;
				}
				catch (Exception e)
				{
				     System.out.println("e:::"+e.getMessage());
				}

				String nextToken="";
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
						}
						if(count==1)
						{
							lightHrs=nextToken;
						}
						if(count==2)
						{
							waterCons=nextToken;
						}
						if(count==3)
						{
							maxTemp=nextToken;
						}
						if(count==4)
						{
							minTemp=nextToken;
						}
					}//while(st.hasMoreTokens())  end	
				}//if(attributesetInstanceFrom !=null  end

				System.out.println("\n\n\n\nFlockReport2:availableQty::"+availableQty);
				int avlQty=0;
				try
				{
					avlQty=Integer.parseInt(availableQty);
				}
				catch(Exception e)
				{
					System.out.print(">>>>>>>>>>>>"+e.getMessage());
					avlQty=0;
				}
				System.out.println("availableQty::"+availableQty);
				if(avlQty >0)
				{	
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
						//"'"+productName+"'," +
						"'"+productValue+"\n["+productName+"]'," +
						"'"+flockId+"'," +
						"'"+age+"'," +
						"'"+availableQty+"'," +
						"'"+mortalityQty+"','"+soldQty+"','"+movementQty+"','" +
						""+lightHrs+"','"+waterCons+"'," +
						"'"+maxTemp+"','"+minTemp+"'" +
						");";
				System.out.println("insertSql::"+sql);
				DB.executeUpdate(sql, null);
				//T_ReportMaster_ID++;
				}
	      	}//al1.size() for v(0) end
			
				ArrayList al2=(ArrayList)v.get(1);
		      	for(int j=0;j<al2.size();j++)
		      	{	
			      	productLine=(Vector)al2.get(j);
					//System.out.println("productLine::"+productLine);
					for(int k=0;k<productLine.size();k++)
					{
						product_id=(String)productLine.get(1);
						productName=(String)productLine.get(2);
						productValue=(String)productLine.get(3);
						parent_product_category=(String)productLine.get(5);
						product_category=(String)productLine.get(4);
							
						attributesetInstanceFrom=(String)productLine.get(8);
						availableQty=(String)productLine.get(0);
						locatorName=(String)productLine.get(7);
						
						attributesetInstanceFromId=(String)productLine.get(9);
						locatorId=(String)productLine.get(6);
					}//productLine vector for loop end
					
					//insert into details table
					sql = "INSERT INTO T_ReportDetail (AD_PInstance_ID,T_ReportMaster_ID,T_ReportDetail_ID" +
					",Col_0,Col_1,Col_2 " +
					",Col_3,Col_4" +
					") " +
					"values " +
					"(" +
					""+AD_PInstance_ID+","+T_ReportMaster_ID+","+T_ReportDetail_ID+"," +
					"'"+product_id+"'," +
					"'"+productName+"'," +
					"'"+productValue+"'," +
					"'"+availableQty+"'," +
					"'"+product_category+"'" +
					");";
					T_ReportDetail_ID++;
			        System.out.println("insertSql::"+sql);
					DB.executeUpdate(sql, null);
		      	}//al2.size() for v(1) end
		      	T_ReportMaster_ID++;
	      	//////////}//avl qty >0 if loop end
	      
	    }//while loop end
		return null;
	}
	
	protected void prepare() 
	{
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp now = new Timestamp(System.currentTimeMillis());
		//System.out.println("FlockReport2::prepare::"+now);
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
				System.out.println("FlockReport2::name::"+name+"----param::"+para[i].getParameter());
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
		//" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Bird' and ad_client_id=1000000 )"+
		" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Bird' and ad_client_id="+AD_Client_ID+")"+
		" )" 
		+ " AND TRUNC(MovementDate)>="+DB.TO_DATE(p_From)+""+
		" AND TRUNC(MovementDate)<="+DB.TO_DATE(p_From)+""
		;
		System.out.println("getTransactionInfo sql"+sql);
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
				//if(m_inventoryline_id !=null && m_inventoryline_id.equals("null"))
				if(m_inventoryline_id !=null && !m_inventoryline_id.equals("null"))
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
			System.out.println("m_inventoryline_id_str::"+m_inventoryline_id_str);
			sql = ""+
			"select m_inventoryline_id,c_charge_id from m_inventoryline where m_inventoryline_id "+ 
			" in ("+m_inventoryline_id_str+") " +
			//"and  c_charge_id=1000000" +
			//Charge id for mortality =1000092
			"and  c_charge_id=1000092" +
			
			"";
			System.out.println("sql"+sql);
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
			System.out.println("productLine::"+productLine);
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

				System.out.println("(key_RowList)::"+key_RowList);
				if(key.equals(key_RowList))
				{	
					System.out.println("key.equals(key_RowList)::"+key.equals(key_RowList));
					movementtype_rowList=(String)cols.get(0);
					if(hm.containsKey(key))
					{
						System.out.println("hm contains key");
						sumHm=(HashMap)hm.get(key);
					}
					else
					{
						System.out.println("hm not contains key");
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
						System.out.println("sumHm contains movementtype_rowList ");
						String movementQty_str=(String)sumHm.get(movementtype_rowList);
						movementQty_hm=Integer.parseInt(movementQty_str);
						totalMovementQty=movementQty+movementQty_hm;
						sumHm.put(movementtype_rowList, ""+totalMovementQty);
					}
					else
					{
						System.out.println("sumHm not contains movementtype_rowList ");
						sumHm.put(movementtype_rowList, movementqty_rowList);
					}
				}
				else
				{
					System.out.println("NNNNN---key.equals(key_RowList)::"+key.equals(key_RowList));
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
	private HashMap getProductionInfo(String M_Warehouse_ID)
	{
		HashMap hm=new HashMap();
		int productId=0;
		String attributesetInstanceFromId="";
		String locatorId="";
		ArrayList rowList=new ArrayList();
		
		String sql="";
		
			String key=productId+"-"+attributesetInstanceFromId+"-"+locatorId;

				//get rows from m_productionline table
//				sql = ""+
//				
//				" select pl.m_product_id ,pr.name,pr.value,round(pl.movementqty/productionqty,6),pc.name"+ 
//				" from "+
//				" m_productionline pl,m_product pr,m_product_category pc,m_productionplan pp"+
//				" where "+
//				" pl.m_product_id=pr.m_product_id and  "+
//				" pr.m_product_category_id =pc.m_product_category_id and" +
//				" pl.m_productionplan_id =  pp.m_productionplan_id and " +
//				" pl.m_productionplan_id in "+
//				" ( "+
//				" select prodLine.m_productionplan_id "+ 
//				" from "+
//				" m_productionline prodLine ,m_productionplan  prodPlan,m_production prod "+ 
//				" where  " +
//				" prodLine.m_productionplan_id=prodPlan.m_productionplan_id   and" +
//				" prod.m_production_id =  prodPlan.m_production_id and" +
//				" prodLine.m_product_id ="+productId+"" +
//				" and m_attributesetinstance_id = "+attributesetInstanceFromId+" " +
//				" and prodLine.m_locator_id ="+locatorId+" " +
//				" AND TRUNC(MovementDate)>="+DB.TO_DATE(p_From)+""+
//				" AND TRUNC(MovementDate)<="+DB.TO_DATE(p_From)+
//				" ) "+
//				" and pl.M_Product_ID in "+
//				"  ( "+
//				"   select m_product_id from m_product p,m_product_category pc where p.m_product_category_id =pc.m_product_category_id and pc.m_product_category_id in (select m_product_category_id from m_product_category where name like 'Breeder Feed' or name like'Vaccine' or name like 'Medicine' or name like 'Chemical' " +
//				//"   and ad_client_id=1000000 " +
//				"   and ad_client_id="+AD_Client_ID+" " +
//				
//				"   ORDER BY p.m_product_category_id "+
//				"  )"+
//				" )"
				
			    HashMap prodPlanMap=new HashMap();
			    ArrayList al1=new ArrayList();
			    ArrayList al2=new ArrayList();
			    
				sql=""+
				" select "+ 
				//" pl.m_productionplan_id,round(pl.movementqty/productionqty,6),pl.m_product_id ,pr.name,pr.value,pc.name as category,"+
				" pl.m_productionplan_id,pl.movementqty,pl.m_product_id ,pr.name,pr.value,pc.name as category,"+
				" (select name from m_product_category where m_product_category_id=pc.m_product_category_parent_id ) as parent_category,"+
				" loc.m_locator_id,loc.value,"+
				" pl.m_attributesetinstance_id,"+
				" split_part(attibIns.description,'_',1) as flockId,attibIns.description,"+
				" to_char(mp.MovementDate,'YYYY-MM-DD') as movDate"+
				" from  "+
				" m_productionline pl,m_product pr,m_product_category pc,m_productionplan pp,m_production mp,m_attributesetinstance attibIns"+ 
				" ,m_locator loc"+
				" where  "+
				" pl.m_product_id=pr.m_product_id"+ 
				" and   pr.m_product_category_id =pc.m_product_category_id"+ 
				" and pl.m_productionplan_id =  pp.m_productionplan_id "+
				" and mp.m_production_id =  pp.m_production_id  "+
				" and loc.m_locator_id=pl.m_locator_id"+
				" and attibIns.m_attributesetinstance_id=pl.m_attributesetinstance_id"+
				" AND TRUNC(MovementDate)>="+DB.TO_DATE(p_From)+
				" AND TRUNC(MovementDate)<="+DB.TO_DATE(p_From)+
				" AND loc.M_Warehouse_ID="+M_Warehouse_ID +
				" AND pl.AD_Client_ID="+AD_Client_ID
				+" order by loc.value"
				;

				System.out.println("production sql ::\n"+sql+"\n\n");
				try
				{
					Vector v=new Vector();
					v.add(0,al1);
					v.add(1,al2);
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();

					while (rs.next())
					{
						String prod_plan_id="",movementqty="",m_product_id="",product_name="",product_value="",product_category="",
						parent_product_category="",m_loc_id="",locator_name="",attibset_ins_id="",flock_id="",description=""
						;
						prod_plan_id=rs.getString(1);
						movementqty=rs.getString(2);
						m_product_id=rs.getString(3);
						product_name=rs.getString(4);
						product_value=rs.getString(5);
						product_category=rs.getString(6);
						parent_product_category=rs.getString(7);
						m_loc_id=rs.getString(8);
						locator_name=rs.getString(9);
						attibset_ins_id=rs.getString(10);
						flock_id=rs.getString(11);
						description=rs.getString(12);

						Vector prodLine=new Vector();
						prodLine.add(0, movementqty);
						prodLine.add(1, m_product_id);
						prodLine.add(2, product_name);
						prodLine.add(3, product_value);
						prodLine.add(4, product_category);
						prodLine.add(5, parent_product_category);
						prodLine.add(6, m_loc_id);
						prodLine.add(7, locator_name);
						prodLine.add(8, attibset_ins_id);
						prodLine.add(9, flock_id);
						prodLine.add(10, description);

						
						System.out.println("---product_value::"+product_value+"---------");
						
						if(prodPlanMap.containsKey(prod_plan_id))
						{
							System.out.println("--prodPlanMap.containsKey(prod_plan_id)---------");
							v=(Vector)prodPlanMap.get(prod_plan_id);
						}
						else
						{
							System.out.println("--prodPlanMap.containsKey(prod_plan_id)-----NOOOOT----");
							v=new Vector();
							al1=new ArrayList();
							al2=new ArrayList();
							v.add(0,al1);
							v.add(1,al2);
						}

						if(parent_product_category !=null && parent_product_category.equals("Bird"))
						{
							System.out.println("-----------------1-----Bird------------");
							if(v !=null && v.get(0) !=null)
							{	
								System.out.println("-----------------1-----v.get(0)------------");
								al1=(ArrayList)v.get(0);
							}
							else
							{
								al1=new ArrayList();
							}
							System.out.println("-----------------1---------1--------");
							al1.add(prodLine);
							System.out.println("-----------------1---------2--------");
							v.set(0,al1);
							System.out.println("-----------------1---------3--------");
						}
						else
						{
							System.out.println("-----------2-----------------------");
							if(v !=null && v.get(1) !=null)
							{
								System.out.println("--------2---------2-----v.get(1)------------");
								al2=(ArrayList)v.get(1);
							}
							else
							{
								al2=new ArrayList();
							}
							System.out.println("-----------------2-------1----------");
							al2.add(prodLine);
							System.out.println("-----------------2------2-----------");
							v.set(1,al2);
							System.out.println("-----------------2------3-----------");
						}
						
						System.out.println("-----------------3-----------------");
						if(prodPlanMap.containsKey(prod_plan_id))
						{
							prodPlanMap.remove(prod_plan_id);
						}
						
						System.out.println("\n\n\n\n\n\n\n\n\n\n***********************************-----------------prod_plan_id:::"+prod_plan_id+"-----------------::::\nV0::"+v.get(0)+"\nV1::"+v.get(1));
						prodPlanMap.put(prod_plan_id, v);
						System.out.println("\n\n\n\n\n############\n"+prodPlanMap+"\n#######\n\n\n\n\n");
					}
				rs.close();
				pstmt.close();
				}
				catch (Exception e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
					System.out.println("-------------ex---------------"+e.getStackTrace());
				}
				
				System.out.println("-------------prodPlanMap---------------"+prodPlanMap);
		return prodPlanMap;
	}	//	getProductionInfo
}	//	FinReport
