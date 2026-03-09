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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
//import java.util.Properties;
import java.util.Vector;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_KFG_WeeklyFeed;



/**
 *	Update weeklyMortality Data
 *	
 * @author Shyamal@Sysnova  02-11-11
 *  @version $Id: UpdateWarehouseData.java,v 1.0 2005/10/05 04:58:38 ogomezi Exp $
 */
public class KFG_WeeklyFeed extends SvrProcess
{
	private TreeMap<String,ArrayList> map = new TreeMap<String,ArrayList>();
	private int count=0;    
	 

	protected void prepare ()
	{
	}	//	prepare


@SuppressWarnings("unchecked")
protected String doIt () throws Exception	
{
		/**
         * Retrieve distinct flock which exist in ProductionLine 
         */
		String sql = " select distinct split_part(att.description,'_',1) as flock "+
                     " from  m_production p"+
						     " join m_productionplan pp on(p.m_production_id=pp.m_production_id)"+
						     " join m_productionline pl on(pp.m_productionplan_id=pl.m_productionplan_id)"+
						     " join m_attributesetinstance att on(att.m_attributesetinstance_id=pl.m_attributesetinstance_id)"+
						
					 " where (p.movementdate>(case when (select max(closedate) from kfg_weeklyfeed where processed='Y' and type in('GF','GM','GX')) is null then to_timestamp('01 Jan 2009', 'DD Mon YYYY')"+ 
						                           " else  (select max(closedate) from kfg_weeklyfeed where processed='Y' and type in('GF','GM','GX')) end))"+
						     " and split_part(att.description,'_',1)!=''"+
						    // " and split_part(att.description,'_',1) in('34','662')"+
					 " order by split_part(att.description,'_',1)";
		
		try
		{
			java.sql.Connection conn = null;
			java.sql.Statement st = null;	
			conn = DB.getConnectionRW(true);
			st = conn.createStatement();
			ResultSet rs = st.executeQuery(sql);
			while (rs.next ())
			{
				String flock1 = rs.getString("flock");
	
				/**
				 * Now pick up the complete line of this flock
				 * this query fetching bird quantity
				 */
			
				
            String sql1= " select 	distinct produce.ad_org_id,produce.m_locator_id,produce.m_product_id as productId,"+
			 " produce.value,produce.flock,produce.movementdate,(consume.quantity) as movementqty,"+
		     " produce.week,produce.day,produce.type"+                           
			
		   " from"+
		     " ( "+
	     	" select  distinct a.ad_org_id,a.m_production_id,b.m_productionplan_id,b.m_locator_id, "+
			" a.movementdate,b.m_product_id,m_product.value,(split_part(m_attributesetinstance.description,'_','1')) as flock,"+

             " ((CAST(substr(m_product.value, 4, 6) AS INT)-1)/7)+1 as week,"+ 
             " CAST(substr(m_product.value, 4, 6) AS INT) as day,"+

		    " case when (CAST(substr(m_product.value, 3, 1)as varchar))='1'"+
		    " or (CAST(substr(m_product.value, 3, 1)as varchar))='3'"+
		    " or (CAST(substr(m_product.value, 3, 1)as varchar))='5' then 'GF'"+
		    " when (CAST(substr(m_product.value, 3, 1)as varchar))='2'"+
		    " or (CAST(substr(m_product.value,3, 1)as varchar))='4'"+
		    " or (CAST(substr(m_product.value, 3, 1)as varchar))='6' then 'GM' " +
		    " when (CAST(substr(m_product.value, 3, 1)as varchar))='0' then 'GX' end as type "+
 
		    " from 	m_production a  "+
			" join m_productionplan b on a.m_production_id=b.m_production_id "+
			" join m_productionline c on b.m_productionplan_id=c.m_productionplan_id "+
			" join m_attributesetinstance on (c.m_attributesetinstance_id=m_attributesetinstance.m_attributesetinstance_id)"+ 
			" join m_product on b.m_product_id=m_product.m_product_id"+ 
			" join m_product_category pcat on(m_product.m_product_category_id=pcat.m_product_category_id)"+
			" join ad_orginfo org on c.ad_org_id=org.ad_org_id"+
		" where 	(c.movementqty > 0) "+
			" and (a.ad_client_id = 1000000) "+
			" and (split_part(m_attributesetinstance.description,'_',1)='"+flock1+"')" +
		    " and (a.movementdate>(case when (select max(closedate) from kfg_weeklyfeed where  flock='"+flock1+"' and type in('GF','GM','GX')) is null then to_timestamp('01 Jan 2009', 'DD Mon YYYY')"+ 
                 " else  (select max(closedate) from kfg_weeklyfeed where flock='"+flock1+"' and type in('GF','GM','GX') ) end))"+
			" and m_product.value not like '%999%'"+
			" and m_product.value not like '%777%'"+
			" and m_product.value not like '%A%'"+
			" and m_product.value not like '%B%'"+
			" and pcat.name like '%Growing'"+
			 
		" ) AS produce  join"+ 

		" ( " +
		" select	distinct a.m_production_id,b.m_productionplan_id,c.m_product_id,m_product.name AS consume_product,"+
			" c.movementqty AS quantity"+
			
		" from 	m_production a  "+
			" join m_productionplan b on a.m_production_id=b.m_production_id "+
			" join m_productionline c on b.m_productionplan_id=c.m_productionplan_id"+ 
			" join m_product on c.m_product_id=m_product.m_product_id"+
			" join m_product_category on m_product.m_product_category_id=m_product_category.m_product_category_id"+ 
			" where (c.movementqty < 0) "+
			" and (a.ad_client_id = 1000000)"+ 	
			" and (m_product_category.m_product_category_id=1000002 or m_product_category.m_product_category_id=1000003 or m_product_category.m_product_category_id=1000099)"+ 
			" and m_product.value not like '%999%'"+
			" and m_product.value not like '%777%'"+
		" ) AS consume on "+
		" produce.m_production_id=consume.m_production_id "+
		" and produce.m_productionplan_id=consume.m_productionplan_id"+ 
		" where consume.consume_product is not null "+
		" order by produce.flock,produce.value,produce.movementdate" ;
		
		try
		{
			st = conn.createStatement();
			ResultSet rs1 = st.executeQuery(sql1);
			ArrayList al=new ArrayList(); 
			while (rs1.next ())
			{
				String flock=rs1.getString("flock");
				Integer orgid=rs1.getInt("ad_org_id");
				Integer product=rs1.getInt("productId");
	        	BigDecimal quantity=rs1.getBigDecimal("movementqty");
	        	Timestamp pdate=rs1.getTimestamp("movementdate");
	        	String value=rs1.getString("value");
	        	BigDecimal week=rs1.getBigDecimal("week");
	        	BigDecimal day=rs1.getBigDecimal("day");
	        	String type=rs1.getString("type");
	        	Integer locator=rs1.getInt("m_locator_id");
	        	Timestamp closedate=rs1.getTimestamp("movementdate");
	        	
	        	 if(map.containsKey(flock))
	        	   {
	        		 al=map.get(flock);
	        	   }
	        	 else
	        	   {
	        		 al=new ArrayList(); 
	        	     //System.out.println(flock);
	        	   }
	        	 Vector v=new Vector();
	        	 v.add(flock);
	        	 v.add(orgid);
	        	 v.add(product);
	        	 v.add(quantity);
	        	 v.add(pdate);
	        	 v.add(value);
	        	 v.add(week);
	        	 v.add(day);
	        	 v.add(type);
	        	 v.add(locator);
	        	 v.add(closedate);
	        	 al.add(v);
	           map.put(flock, al);
	         
			}
			System.out.println("map::"+map);
			//sys
			 Iterator iter = map.entrySet().iterator();
             
		       	while (iter.hasNext()) 
		        {
		          Map.Entry entry = (Map.Entry)iter.next();
		        //  String flockid = (String)entry.getKey();
		          ArrayList list =(ArrayList)entry.getValue();
		          if(list!=null && list.size()>0)
		          {
		        		
		        		ArrayList list1=new ArrayList();
		        		ArrayList list2=new ArrayList();
		        		ArrayList list3=new ArrayList();
		        		ArrayList list4=new ArrayList();
		        		ArrayList list5=new ArrayList();
		        	  
		        	  for(int i=0;i<list.size();i++) 
		        	  {
		        		 
		        		Vector v=(Vector)list.get(i); 
		        		  
		        		String type1=(String)v.get(8);
		        		String value1=(String)v.get(5);
		        		String value2=value1.substring(0,3);       		
		        		//Integer locator1=(Integer)v.get(9);
		        	
		        		 
			    	      // if(type1.equals("GF"))
		        		 if((type1.equals("GF")) && (value2.equals("111")))
			    	       {
			    	    	   list1.add(v);
			    	    	   System.out.print(list1);
			    	       }
			    	    	   
		        		 else if((type1.equals("GF")) && (value2.equals("113")))	
			    	       {
			    	    	   list4.add(v);
			    	    	   System.out.print(list4);
			    	       }
		        		 else if(type1.equals("GF"))	
			    	       {
			    	    	   list1.add(v);
			    	    	   System.out.print(list1);
			    	       }
		        		 
		        		 else if(type1.equals("GM") && (value2.equals("112")))
			    	       {
			    	    	  
			    	    	   list2.add(v);
			    	    	   System.out.print(list2);
			    	       } 
		        		 else if(type1.equals("GM") && (value2.equals("114")))
			    	       {
			    	    	  
			    	    	   list5.add(v);
			    	    	   System.out.print(list5);
			    	       }
		        		 
		        		 else if(type1.equals("GM"))
			    	       {
			    	    	  
			    	    	   list2.add(v);
			    	    	   System.out.print(list2);
			    	       }
			    	       else if(type1.equals("GX"))
			    	       {
			    	    	   list3.add(v);
			    	    	   System.out.print(list3);
			    	       }
		        	  }  
		    	      
		        	  int countProcessed=0;
		        	//this for loop is  for female bird list    
		    	       for(int j=0;j<list1.size();j++){
		    	    		  // if(j%7==0){
		    	    	Vector v1=(Vector)list1.get(j);  
		    	    	
		    	    	String flock=(String)v1.get(0);
		        		Integer orgid=(Integer)v1.get(1);
		        		Integer product=(Integer)v1.get(2);
		        		BigDecimal quantity=(BigDecimal)v1.get(3);
		        		Timestamp pdate=(Timestamp)v1.get(4);
		        		String value=(String)v1.get(5);
		        		BigDecimal week=(BigDecimal)v1.get(6);
		        		BigDecimal day=(BigDecimal)v1.get(7);
		        		String type=(String)v1.get(8);
		        		Integer locator=(Integer)v1.get(9);
		        		Timestamp closedate=(Timestamp)v1.get(10);
		        		//BigDecimal d = new BigDecimal(10);
		        		
		        		countProcessed++;
		        		int i = day.intValue();
		        		String value3=value.substring(0,3); 
		    		//if((i-1)%7==0){
		        		
		         String sql2="select max(week) from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		         System.out.print(sql2);
		         int week1 = DB.getSQLValue(get_TrxName(), sql2);
		         BigDecimal week2=new BigDecimal(week1);
		           if(!week2.equals(week))
				    {
		        	   saveInKFG_Weeklyfeed(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate);
		        	//continue;
		        	   countProcessed=1;
			        	count++;
				    }
		    	// }
		      
		        else
		          {
		        	String processed="N";
		        	if(countProcessed==7)
		             {
		        		 processed="Y";
		             }
		        	String sqlqty="select quantity from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and week="+week+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		        	PreparedStatement pstmt2 = null;
		        	BigDecimal updateQty=Env.ZERO;
		        	try
		    		{
		    			pstmt2 = DB.prepareStatement (sqlqty, get_TrxName());
		    			ResultSet rs2 = pstmt2.executeQuery();
		    			while (rs2.next ())
		    			{
		    				updateQty=rs2.getBigDecimal("quantity");
		    			
		    			}
		    		}
		    			catch (Exception e) {
							// TODO: handle exception
						}
		    		
		        	
		        	//int updateQuantity = DB.getSQLValue(get_TrxName(), sqlqty);
		        	//BigDecimal updateQty=new BigDecimal(updateQuantity);
		        	BigDecimal newQty=updateQty.add(quantity);
		        	UpdateCloseDate_Weeklyfeed(flock,orgid,week,type,closedate,value3,newQty,processed);
		            //continue;		   
		    	   }
		    	 }  
		    	       
		    	       for(int j=0;j<list4.size();j++){
		    	    		  // if(j%7==0){
		    	    	Vector v1=(Vector)list4.get(j);  
		    	    	
		    	    	String flock=(String)v1.get(0);
		        		Integer orgid=(Integer)v1.get(1);
		        		Integer product=(Integer)v1.get(2);
		        		BigDecimal quantity=(BigDecimal)v1.get(3);
		        		Timestamp pdate=(Timestamp)v1.get(4);
		        		String value=(String)v1.get(5);
		        		BigDecimal week=(BigDecimal)v1.get(6);
		        		BigDecimal day=(BigDecimal)v1.get(7);
		        		String type=(String)v1.get(8);
		        		Integer locator=(Integer)v1.get(9);
		        		Timestamp closedate=(Timestamp)v1.get(10);
		    		
		        		countProcessed++;
		        		int i = day.intValue();
		        		String value3=value.substring(0,3);
		        		//if((i-1)%7==0){
		        		
		         String sql2="select max(week) from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		         System.out.print(sql2);
		         int week1 = DB.getSQLValue(get_TrxName(), sql2);
		         BigDecimal week2=new BigDecimal(week1);
		           if(!week2.equals(week))
				    {
		        	   saveInKFG_Weeklyfeed(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate);
		        	//continue;
		        	   countProcessed=1;
			        	count++;
				    }
		          // }
		             else
		          {
		            	 
		            	 String processed="N";
				        	if(countProcessed==7)
				             {
				        		 processed="Y";
				             }
		            	 String sqlqty="select quantity from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and week="+week+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
				        	PreparedStatement pstmt2 = null;
				        	BigDecimal updateQty=Env.ZERO;
				        	try
				    		{
				    			pstmt2 = DB.prepareStatement (sqlqty, get_TrxName());
				    			ResultSet rs2 = pstmt2.executeQuery();
				    			while (rs2.next ())
				    			{
				    				updateQty=rs2.getBigDecimal("quantity");
				    			
				    			}
				    		}
				    			catch (Exception e) {
									// TODO: handle exception
								}
				    		
				        	
				        	//int updateQuantity = DB.getSQLValue(get_TrxName(), sqlqty);
				        	//BigDecimal updateQty=new BigDecimal(updateQuantity);
				        	BigDecimal newQty=updateQty.add(quantity);
				        	UpdateCloseDate_Weeklyfeed(flock,orgid,week,type,closedate,value3,newQty,processed);//continue;		   
		    	   }
		    	 }//End of female bird's for loop and insertion in the table  
		    	       
		    	   
		    	       
		    	//this for loop is  for male bird list
		    	       
		    	    	   for(int k=0;k<list2.size();k++){
		    	    		  // if(k%7==0){
		    	    		   
		    	    	Vector v2=(Vector)list2.get(k);  
		    	    	
		    	    	String flock=(String)v2.get(0);
		        		Integer orgid=(Integer)v2.get(1);
		        		Integer product=(Integer)v2.get(2);
		        		BigDecimal quantity=(BigDecimal)v2.get(3);
		        		Timestamp pdate=(Timestamp)v2.get(4);
		        		String value=(String)v2.get(5);
		        		BigDecimal week=(BigDecimal)v2.get(6);
		        		BigDecimal day=(BigDecimal)v2.get(7);
		        		String type=(String)v2.get(8);
		        		Integer locator=(Integer)v2.get(9);
		        		Timestamp closedate=(Timestamp)v2.get(10);
		    	    	     	    	   

		        		countProcessed++;
		        		int i = day.intValue();
		        		String value3=value.substring(0,3);
		        		//if((i-1)%7==0){
		        	 String sql2="select max(week) from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		 		     System.out.print(sql2);
		 		     int week1 = DB.getSQLValue(get_TrxName(), sql2);
		 		     BigDecimal week2=new BigDecimal(week1);
		 		        if(!week2.equals(week))
		 		        {
		 		        	saveInKFG_Weeklyfeed(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate);
		 		        	 countProcessed=1;
					        	count++;
		 		        }
		        		//}
		 		        else
		 		         {
		 		        	String processed="N";
				        	if(countProcessed==7)
				             {
				        		 processed="Y";
				             }
		 		        	String sqlqty="select quantity from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and week="+week+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
				        	PreparedStatement pstmt2 = null;
				        	BigDecimal updateQty=Env.ZERO;
				        	try
				    		{
				    			pstmt2 = DB.prepareStatement (sqlqty, get_TrxName());
				    			ResultSet rs2 = pstmt2.executeQuery();
				    			while (rs2.next ())
				    			{
				    				updateQty=rs2.getBigDecimal("quantity");
				    			
				    			}
				    		}
				    			catch (Exception e) {
									// TODO: handle exception
								}
				    		
				        	
				        	//int updateQuantity = DB.getSQLValue(get_TrxName(), sqlqty);
				        	//BigDecimal updateQty=new BigDecimal(updateQuantity);
				        	BigDecimal newQty=updateQty.add(quantity);
				        	UpdateCloseDate_Weeklyfeed(flock,orgid,week,type,closedate,value3,newQty,processed);//continue;		
		 			     }
		 		        
		        	
		    	    }
		    	    	
		    	     	   for(int k=0;k<list5.size();k++){
			    	    		  // if(k%7==0){
			    	    	Vector v2=(Vector)list5.get(k);  
			    	    	
			    	    	String flock=(String)v2.get(0);
			        		Integer orgid=(Integer)v2.get(1);
			        		Integer product=(Integer)v2.get(2);
			        		BigDecimal quantity=(BigDecimal)v2.get(3);
			        		Timestamp pdate=(Timestamp)v2.get(4);
			        		String value=(String)v2.get(5);
			        		BigDecimal week=(BigDecimal)v2.get(6);
			        		BigDecimal day=(BigDecimal)v2.get(7);
			        		String type=(String)v2.get(8);
			        		Integer locator=(Integer)v2.get(9);
			        		Timestamp closedate=(Timestamp)v2.get(10);
			    	    	     	    	   
			        		countProcessed++;
			        		int i = day.intValue();
			        		String value3=value.substring(0,3);
			        		//if((i-1)%7==0){
			        	 String sql2="select max(week) from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
			 		     System.out.print(sql2);
			 		     int week1 = DB.getSQLValue(get_TrxName(), sql2);
			 		     BigDecimal week2=new BigDecimal(week1);
			 		        if(!week2.equals(week))
			 		        {
			 		        	saveInKFG_Weeklyfeed(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate);
			 		        	 countProcessed=1;
						        	count++;
			 		        }
			        		//}
			 		        else
			 		         {
			 		        	String processed="N";
					        	if(countProcessed==7)
					             {
					        		 processed="Y";
					             }
			 		        	String sqlqty="select quantity from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and week="+week+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
					        	PreparedStatement pstmt2 = null;
					        	BigDecimal updateQty=Env.ZERO;
					        	try
					    		{
					    			pstmt2 = DB.prepareStatement (sqlqty, get_TrxName());
					    			ResultSet rs2 = pstmt2.executeQuery();
					    			while (rs2.next ())
					    			{
					    				updateQty=rs2.getBigDecimal("quantity");
					    			
					    			}
					    		}
					    			catch (Exception e) {
										// TODO: handle exception
									}
					    		
					        	
					        	//int updateQuantity = DB.getSQLValue(get_TrxName(), sqlqty);
					        	//BigDecimal updateQty=new BigDecimal(updateQuantity);
					        	BigDecimal newQty=updateQty.add(quantity);
					        	UpdateCloseDate_Weeklyfeed(flock,orgid,week,type,closedate,value3,newQty,processed);//continue;
			 			     }
			 		        
			        	
			    	    }
		    	    	   //End of male bird's for loop and insertion in the table  
		    	    	
		    	    	   
		    	    //this for loop is  for type is blank bird list
			    	       
		    	    	   for(int l=0;l<list3.size();l++){
		    	    		  // if(l%7==0){
		    	    	Vector v3=(Vector)list3.get(l);  
		    	    	
		    	    	String flock=(String)v3.get(0);
		        		Integer orgid=(Integer)v3.get(1);
		        		Integer product=(Integer)v3.get(2);
		        		BigDecimal quantity=(BigDecimal)v3.get(3);
		        		Timestamp pdate=(Timestamp)v3.get(4);
		        		String value=(String)v3.get(5);
		        		BigDecimal week=(BigDecimal)v3.get(6);
		        		BigDecimal day=(BigDecimal)v3.get(7);
		        		String type=(String)v3.get(8);
		        		Integer locator=(Integer)v3.get(9);
		        		Timestamp closedate=(Timestamp)v3.get(10);
		    	    	 
		        		countProcessed++;
		        		int i = day.intValue();
		        		String value3=value.substring(0,3);
		        		//if((i-1)%7==0){
		        		 String sql2="select max(week) from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		 		         System.out.print(sql2);
		 		         int week1 = DB.getSQLValue(get_TrxName(), sql2);
		 		         BigDecimal week2=new BigDecimal(week1);
		 		        if(!week2.equals(week))
		 				{
		 		        	saveInKFG_Weeklyfeed(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate);
		 		        	 countProcessed=1;
					        	count++;
		 				} 
		        		//}
		        	
		 		        else
		 		        {
		 		        	String processed="N";
				        	if(countProcessed==7)
				             {
				        		 processed="Y";
				             }
		 		        	String sqlqty="select quantity from kfg_weeklyfeed where flock ='"+flock+"' and ad_org_id ="+orgid+" and week="+week+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
				        	PreparedStatement pstmt2 = null;
				        	BigDecimal updateQty=Env.ZERO;
				        	try
				    		{
				    			pstmt2 = DB.prepareStatement (sqlqty, get_TrxName());
				    			ResultSet rs2 = pstmt2.executeQuery();
				    			while (rs2.next ())
				    			{
				    				updateQty=rs2.getBigDecimal("quantity");
				    			
				    			}
				    		}
				    			catch (Exception e) {
									// TODO: handle exception
								}
				    		
				        	
				        	//int updateQuantity = DB.getSQLValue(get_TrxName(), sqlqty);
				        	//BigDecimal updateQty=new BigDecimal(updateQuantity);
				        	BigDecimal newQty=updateQty.add(quantity);
				        	UpdateCloseDate_Weeklyfeed(flock,orgid,week,type,closedate,value3,newQty,processed);
		 		        	//continue;
		 		        }
		    	    		   //}
		    	    	   }
		    	    //End of blank type for loop and insertion in the table  
		          }
		          else
		          {
		        	  System.out.println("List is not valid");
		          }
		         
		        }
			//}
			    map.clear();
		       // rs1.close ();
		       // conn.close();
				//pstmt1.close ();
		        
	         
			}
		
		catch (Exception e) {
			// TODO: handle exception
		}
			}
			 rs.close ();
			 conn.close();
			 st.close();
			//	pstmt.close (); 
			}
		catch(Exception e)
		{
			System.out.println("Record didn't save cause : " +e.getMessage());
		} 
		//if(count>0)
		
		return "Ok Created="+count;
		
    }
	
	
	
	private void saveInKFG_Weeklyfeed(String flock, Integer AD_Org_ID,
			Integer M_Product_ID, BigDecimal quantity, Timestamp StartDate, String value,
			BigDecimal week,BigDecimal day,String type,Integer locator,Timestamp closedate) {
		  
		X_KFG_WeeklyFeed weeklyfeed = new X_KFG_WeeklyFeed(getCtx(),0,get_TrxName());
		   
		//X_KFG_WeeklyFeed weeklyfeed  = new X_KFG_WeeklyFeed(m_ctx,0,get_TrxName());
		
		weeklyfeed.setFlock(flock);
		weeklyfeed.setAD_Org_ID(AD_Org_ID);
		weeklyfeed.setM_Product_ID(M_Product_ID);
		weeklyfeed.setquantity(quantity);
		weeklyfeed.setStartDate(StartDate);
		weeklyfeed.setValue(value);
		weeklyfeed.setWeek(week);
		weeklyfeed.setDay(day);
		weeklyfeed.setType(type);
		weeklyfeed.setM_Locator_ID(locator); 
		weeklyfeed.setCloseDate(closedate); 
	    
	    if(!weeklyfeed.save())  // if does not save then
		{
			log.warning("Error saving in the kfg_data table");
		}
	  }
	
	
	
	private void UpdateCloseDate_Weeklyfeed(String flock,Integer ad_org_id ,BigDecimal week,String type,Timestamp closedate,String value3,BigDecimal newQty,String processed) {
		  
		int KFG_Weeklyfeed_id=0;
		
		   
		//X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(m_ctx,0,get_TrxName());
		
		String sql="select KFG_Weeklyfeed_id from kfg_weeklyfeed where flock='"+flock+"' and ad_org_id="+ad_org_id+" and week="+week+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		KFG_Weeklyfeed_id=DB.getSQLValue(get_TrxName(), sql); 
		X_KFG_WeeklyFeed weeklyfeed=new X_KFG_WeeklyFeed(getCtx(),KFG_Weeklyfeed_id,get_TrxName());
		
		//X_KFG_WeeklyFeed weeklyfeed=new X_KFG_WeeklyFeed(m_ctx,KFG_Weeklyfeed_id,get_TrxName());
		weeklyfeed.setCloseDate(closedate);
		weeklyfeed.setquantity(newQty);
		weeklyfeed.setProcessed(processed);
		
	    if(!weeklyfeed.save())  // if does not save then
		{
			log.warning("Error saving in the kfg_data table");
		}
	  }
	
}