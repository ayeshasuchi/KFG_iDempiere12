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
public class FlockReport3 extends SvrProcess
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
	HashMap locatorIdName=new HashMap();
	
	String trxName="summaryflockReportTrx";
	
	
	protected String doIt() throws Exception 
	{
		int AD_PInstance_ID=getAD_PInstance_ID();

		HashMap planList1=new HashMap();
		HashMap planList2=new HashMap();

		String datedFlockIDs_str=getDatedFlockIDs();
		if(!datedFlockIDs_str.equals(""))
		{	
			planList1=getProductionPlanList();
			if(planList1 !=null && planList1.size()>0)
			{
				planList2=getConsumedProductList();
			}
		}
//		HashMap planList1=getProductionPlanList();
//		HashMap planList2=getConsumedProductList();
		

		HashMap hmList1=new HashMap();
		HashMap hmList2=new HashMap();

		
		ArrayList al=new ArrayList();
		Set entries = planList1.entrySet();
	    Iterator it = entries.iterator();
	    while (it.hasNext()) 
	    {
	      Map.Entry entry = (Map.Entry) it.next();
	      //System.out.println(entry.getKey() + "-->" + entry.getValue());
	      System.out.println("entry.getKey()::"+entry.getKey());
	      hmList2=new HashMap();
	      String key=(String)entry.getKey();
	      Vector v=new Vector();
	      v=(Vector)entry.getValue();
	      al=(ArrayList)v.get(0);
	      for(int i=0;i<al.size();i++)
	      {	
	      	String productionPlanId=(String)al.get(i);
	      	if(planList2.containsKey(productionPlanId))
	      	{
	      		ArrayList al2=(ArrayList)planList2.get(productionPlanId);
	      		for(int j=0;j<al2.size();j++)
	  	        {
	      			Vector productLine=(Vector)al2.get(j);
					System.out.println("productionPlanId::"+productionPlanId+"---productLine::"+productLine);
	      			String  product_id="";
	      			String productName="";
	      			String locatorName="";
	      			String locatorId="";
	      			String product_category="";
	      			String productValue="";
	      			String consumedQty="";
					//String key="";
					for(int k=0;k<productLine.size();k++)
					{
						product_id=(String)productLine.get(0);
						productName=(String)productLine.get(1);
						productValue=(String)productLine.get(2);
						product_category=(String)productLine.get(3);
						consumedQty=(String)productLine.get(4);
						locatorId=(String)productLine.get(5);
						//locatorName=(String)productLine.get(6);
					}//productLine vector for loop end
					//set the hm1
					BigDecimal prodctQty_total=Env.ZERO;
					BigDecimal prodctQty=Env.ZERO;
					if(hmList1.containsKey(key))
					{
						//System.out.println("hmList1.containsKey:"+key);
						hmList2=(HashMap)hmList1.get(key);
					}
					else
					{
						//System.out.println("hmList1 NOT containsKey:"+key);
					}

					Vector v1=new Vector();
					if(hmList2.containsKey(product_id))
					{
						//System.out.println("hmList2.containsKey:"+product_id);
						v1=(Vector)hmList2.get(product_id);
						String prodctQtyTotal_str=(String)v1.get(3);
						//String prodctQtyTotal_str=(String)hmList2.get(product_id);
						
						System.out.println("prodctQtyTotal_str:"+prodctQtyTotal_str+"consumedQty:"+consumedQty);
						
						prodctQty=new BigDecimal(consumedQty);
						prodctQty_total=new BigDecimal(prodctQtyTotal_str);
						prodctQty_total=prodctQty_total.add(prodctQty);
						//System.out.println("prodctQty_total"+prodctQty_total+"prodctQty:"+prodctQty);
					}
					else
					{
						//System.out.println("hmList2 NOT   :"+product_id);
						prodctQty=new BigDecimal(consumedQty);
						prodctQty_total=prodctQty;
						//System.out.println("prodctQty_total"+prodctQty_total);
					}
					if(hmList2.containsKey(product_id))
					{
						hmList2.remove(product_id);
					}
					
					v1.add(0,productValue);
					v1.add(1,productName);
					v1.add(2,product_category);
					v1.add(3,""+prodctQty_total);
					System.out.println("v1:"+v1);
					//hmList2.put(product_id, ""+prodctQty_total);
					
					hmList2.put(product_id, v1);
					if(hmList1.containsKey(key))
					{
						hmList1.remove(key);
					}
					hmList1.put(key, hmList2);
	  	        }//al2.size() arraylist for loop end
	      	}//planList2.containsKey(productionPlanId) if loop end
	      }//al.size() arraylist for loop end
	    }//it.hasNext() while loop end

	    System.out.println("hmList1::"+hmList1);
	    insertPInstancePara();
	    
		int T_ReportMaster_ID=0;
		int T_ReportDetail_ID=0;

	    Set entries1 = hmList1.entrySet();
	    Iterator it1 = entries1.iterator();
	    while (it1.hasNext()) 
	    {
	      Map.Entry entry1 = (Map.Entry) it1.next();
	      //System.out.println(entry.getKey() + "-->" + entry.getValue());
	      System.out.println("entry.getKey()::"+entry1.getKey());
	      String key1=(String)entry1.getKey();
	      StringTokenizer st = new StringTokenizer(key1,"-");
			int count=0;
			String locatorId1="";
			String locatorName1="";
			String prodId="";
			String flockId="";
			while(st.hasMoreTokens()) 
			{
			    if(count==0)
			    {
			    	locatorId1 = st.nextToken();
			    	locatorName1=(String)locatorIdName.get(locatorId1);
			    }
			    if(count==1)
			    {
			    	prodId = st.nextToken();
			    }
			    if(count==2)
			    {
			    	flockId = st.nextToken();
			    }
			    count++;
			} 
			
		  System.out.println("locatorId1::"+locatorId1+"prodId:"+prodId+"flockId:"+flockId+"Name::"+locatorIdName.get(locatorId1));
		    String sql="";
			sql = "INSERT INTO T_ReportMaster (AD_PInstance_ID,T_ReportMaster_ID" +
			",Col_0,Col_1,Col_2 " +
			") " +
			"values " +
			"(" +
			""+AD_PInstance_ID+","+T_ReportMaster_ID+"," +
			"'"+locatorName1+"'," +
			"'"+prodId+"'," +
			"'"+flockId+"'" +
			");";
	System.out.println("insertSql::"+sql);
	DB.executeUpdate(sql, null);

		hmList2=(HashMap)entry1.getValue();
	      
	        String  product_id="";
			String productName="";
			String locatorName="";
			String locatorId="";
			String product_category="";
			String productValue="";
			String consumedQty="";
			
	      	Set entries2 = hmList2.entrySet();
		    Iterator it2 = entries2.iterator();
		    while (it2.hasNext()) 
		    {
		      Map.Entry entry2 = (Map.Entry) it2.next();
		      Vector v1=(Vector)entry2.getValue();
		      
		      productValue=(String)v1.get(0);
			  productName=(String)v1.get(1);
			  product_category=(String)v1.get(2);
			  consumedQty=(String)v1.get(3);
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
				"'"+consumedQty+"'," +
				"'"+product_category+"'" +
				");";
				T_ReportDetail_ID++;
		        System.out.println("insertSql::"+sql);
				DB.executeUpdate(sql, null);

		    }
		  T_ReportMaster_ID++;
	    }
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
	
	
	public String getDatedFlockIDs()
	{
		String datedFlockID_str="";
		StringBuffer sql = new StringBuffer("");
		
		sql = new StringBuffer("");
		sql.append(
		//get the flock id for that day
		" select  "+
		" distinct(split_part(attibIns.description,'_',1))  "+
		" from   " +
		" m_production mp"+
        " join m_productionplan pp on(mp.m_production_id = pp.m_production_id)"+
        " join m_productionline pl on(pp.m_productionplan_id = pl.m_productionplan_id)"+
        " join m_locator loc on(pl.m_locator_id=loc.m_locator_id)"+
        " join m_product pr on(pl.m_product_id=pr.m_product_id)"+
        " join m_product_category pc on(pr.m_product_category_id =pc.m_product_category_id)"+
        " join m_attributesetinstance attibIns"+  
		" where     "+
               " mp.MovementDate between "+DB.TO_DATE(p_From)+" AND "+DB.TO_DATE(p_From)+" "+
		" AND loc.M_Warehouse_ID="+p_wareHouse_ID+"   "+
		" AND pl.AD_Client_ID="+AD_Client_ID+"   "+
               " AND pr.m_product_category_id = ANY((select array(WITH RECURSIVE"+
        " included_m_product_category(m_product_category_id, m_product_category_parent_id) AS"+
        " ("+
                       " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category"+
        " WHERE ad_client_id = mp.ad_client_id and name = 'Bird'"+
                       " UNION"+
                       " SELECT pc.m_product_category_id, pc.m_product_category_parent_id"+
                       " FROM included_m_product_category pcr, m_product_category pc"+
                       " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id)"+
                       " SELECT m_product_category_id"+
                       " FROM included_m_product_category))::numeric[])"+
		"");
		
		System.out.println("getDatedFlockIDs sql::"+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				String datedFlockID=rs.getString(1);
				datedFlockID_str=datedFlockID_str+"'"+datedFlockID+"',";
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		if(!datedFlockID_str.equals(""))
		{
			datedFlockID_str=datedFlockID_str.substring(0, datedFlockID_str.length()-1);
		}
		
		return datedFlockID_str;
	}
	
	public HashMap getProductionPlanList()
	{
		
		String getDatedFlockID_str=getDatedFlockIDs();
		
		ArrayList data=new ArrayList();
		HashMap hm=new HashMap();
		StringBuffer sql = new StringBuffer("");
		//get production plan id ,location, male/female,flock id
		sql = new StringBuffer("");
		/*
		sql.append(
				" select "+  
				" distinct(pl.m_productionplan_id),loc.m_locator_id,loc.value,substr(pr.value, 0,4),split_part(attibIns.description,'_',1) as flockId  "+
				" from   m_productionline pl,m_product pr,m_product_category pc,m_productionplan pp,m_production mp,m_attributesetinstance attibIns ,m_locator loc  "+ 
				" where     "+
				" pl.m_product_id=pr.m_product_id and  "+   
				" pr.m_product_category_id =pc.m_product_category_id and  "+ 
				" pl.m_productionplan_id =  pp.m_productionplan_id  and   "+
				" mp.m_production_id =  pp.m_production_id   and   "+
				" loc.m_locator_id=pl.m_locator_id and   "+
				" attibIns.m_attributesetinstance_id=pl.m_attributesetinstance_id  "+ 
//				" AND loc.M_Warehouse_ID=1000058   "+
//				" AND pl.AD_Client_ID=1000000   "+
				" AND loc.M_Warehouse_ID="+p_wareHouse_ID+"   "+
				" AND pl.AD_Client_ID="+AD_Client_ID+"   "+
				//" AND split_part(attibIns.description,'_',1) in ('538','530')  "+
				//" AND split_part(attibIns.description,'_',1) in ('538','530')  "+
				" AND split_part(attibIns.description,'_',1) in ('530')  "+
				" AND (select name from m_product_category where m_product_category_id=pc.m_product_category_parent_id )='Bird'  "+
				" order by loc.value,substr(pr.value, 0,4),split_part(attibIns.description,'_',1)  "+
		"");
		*/
			sql.append(
				" select "+  
				" distinct(pl.m_productionplan_id),loc.m_locator_id,loc.value,substr(pr.value, 0,4),split_part(attibIns.description,'_',1) as flockId  "+
				" from   " +
				" m_production mp"+
		        " join m_productionplan pp on(mp.m_production_id = pp.m_production_id)"+
		        " join m_productionline pl on(pp.m_productionplan_id = pl.m_productionplan_id)"+
		        " join m_locator loc on(pl.m_locator_id=loc.m_locator_id)"+
		        " join m_product pr on(pl.m_product_id=pr.m_product_id)"+
		        " join m_product_category pc on(pr.m_product_category_id =pc.m_product_category_id)"+
		        " join m_attributesetinstance attibIns"+  
				" where     "+
				" loc.M_Warehouse_ID="+p_wareHouse_ID+"   "+
				" AND pl.AD_Client_ID="+AD_Client_ID+"   "+
				" AND TRUNC(MovementDate)<="+DB.TO_DATE(p_From)+
				"");
			if(!getDatedFlockID_str.equals(""))
			{	
			sql.append(
				" AND split_part(attibIns.description,'_',1) in ("+getDatedFlockID_str+")  "+
				    "");
			}
			sql.append(				
				" AND (select name from m_product_category where m_product_category_id=pc.m_product_category_parent_id )='Bird'  "+
				" order by loc.value,substr(pr.value, 0,4),split_part(attibIns.description,'_',1)  "+
					"");

				
		System.out.println("getProductionPlanList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector line = new Vector();
					ArrayList al=new ArrayList();
					
					String productionPlanId=rs.getString(1);
					String locatorId=rs.getString(2);
					String locatorName=rs.getString(3);
					String productSubStr=rs.getString(4);
					String flockId=rs.getString(5);
					
					String keyString=locatorId+"-"+productSubStr+"-"+flockId;
					if(hm.containsKey(keyString))
					{
						line = (Vector)hm.get(keyString);
						al=(ArrayList)line.get(0);
						al.add(""+productionPlanId);
						line.remove(0);
						line.add(0,al);
					}
					else
					{
						line = new Vector();
						al=new ArrayList();
						al.add(""+productionPlanId);
						line.add(0,al);
						KeyNamePair pp = new KeyNamePair(rs.getInt(2), rs.getString(3));//--locator id,name
						locatorIdName.put(""+rs.getInt(2), rs.getString(3));
						line.add(1,pp);                                               
					}
					hm.put(keyString, line);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("hm::"+hm);
		//System.out.println("data::"+data);
		return hm;
	}

	
	
	
	public HashMap getConsumedProductList()
	{
		ArrayList data=new ArrayList();
		HashMap hm=new HashMap();
		StringBuffer sql = new StringBuffer("");
		//get production plan id ,location, male/female,flock id
		sql = new StringBuffer("");
		sql.append(
				" select  "+  
				" distinct(pl.m_productionplan_id),pr.m_product_id,pr.name,pr.value,pc.name as category,pl.movementqty,loc.m_locator_id,loc.value  "+
				" from     "+
				" m_production mp"+
		        " join m_productionplan pp on(mp.m_production_id = pp.m_production_id)"+
		        " join m_productionline pl on(pp.m_productionplan_id = pl.m_productionplan_id)"+
		        " join m_locator loc on(pl.m_locator_id=loc.m_locator_id)"+
		        " join m_product pr on(pl.m_product_id=pr.m_product_id)"+
		        " join m_product_category pc on(pr.m_product_category_id =pc.m_product_category_id)"+
		        " join m_attributesetinstance attibIns"+  
				" where     "+
				" loc.M_Warehouse_ID="+p_wareHouse_ID+"   "+
				" AND pl.AD_Client_ID="+AD_Client_ID+"   "+
				" AND TRUNC(MovementDate)<="+DB.TO_DATE(p_From)+
				" AND (pc.name like 'Breeder Feed' or pc.name like 'Vaccine' or pc.name like 'Medicine' or pc.name like 'Chemical')  "+
				" order by loc.value  "+
		"");

		System.out.println("getConsumedProductList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					String productionPlanId=rs.getString(1);
					String productId=rs.getString(2);
					String productName=rs.getString(3);
					String productValue=rs.getString(4);
					String productCategory=rs.getString(5);
					String productQty=rs.getString(6);
					String locatorId=rs.getString(7);
					String locatorName=rs.getString(8);

					Vector line = new Vector();
					ArrayList al=new ArrayList();

					if(hm.containsKey(productionPlanId))
					{
						al = (ArrayList)hm.get(productionPlanId);
						line = new Vector();
						line.add(0,productId);
						line.add(1,productName);
						line.add(2,productValue);
						line.add(3,productCategory);
						line.add(4,productQty);
						line.add(5,locatorId);
						line.add(6,locatorName);
						al.add(line);
					}
					else
					{
						al=new ArrayList();
						line = new Vector();
						line.add(0,productId);
						line.add(1,productName);
						line.add(2,productValue);
						line.add(3,productCategory);
						line.add(4,productQty);
						line.add(5,locatorId);
						line.add(6,locatorName);
						al.add(line);
					}
					hm.put(productionPlanId, al);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("hm::"+hm);
		//System.out.println("data::"+data);
		return hm;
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
				//" FROM M_Storage s"+      //Ayesha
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
			//System.out.println("m_inventoryline_id_str::"+m_inventoryline_id_str);
			sql = ""+
			"select m_inventoryline_id,c_charge_id from m_inventoryline where m_inventoryline_id "+ 
			" in ("+m_inventoryline_id_str+") " +
			"and  c_charge_id=1000000" +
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
}	//	FinReport
