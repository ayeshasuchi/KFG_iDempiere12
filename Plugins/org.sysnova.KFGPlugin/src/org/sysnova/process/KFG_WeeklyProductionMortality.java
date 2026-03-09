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
//import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Vector;
//import java.util.logging.Level;

//import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.eevolution.model.X_KFG_WeeklyMortality;



/**
 *	Update weeklyMortality Data
 *	
 * @author Shyamal@Sysnova  06-08-11
 *  @version $Id: UpdateWarehouseData.java,v 1.0 2005/10/05 04:58:38 ogomezi Exp $
 */
public class KFG_WeeklyProductionMortality extends SvrProcess
{
	//private String p_flock = "";
	protected void prepare ()
	{
		/* ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("flock")) 
				p_flock = (String)para[i].getParameter();			
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		} */
	}	//	prepare


	@SuppressWarnings("unchecked")
	protected String doIt () throws Exception
	{   
		int count=0;
        HashMap<String,ArrayList> map = new HashMap<String,ArrayList>();
        
      String sql= "select distinct invent.ad_org_id ,invent.productId,invent.m_locator_id,invent.value,"+
	         " invent.flock,invent.movementdate,coalesce(invent.movementqty,0) as movementqty,coalesce(invent.week,0) as week,invent.day,invent.type "+

          " from "+
           " ( "+

             " (select distinct org.ad_org_id ,prod.m_product_id as productId,loc.m_locator_id,prod.value, "+
	         " (split_part(att.description,'_','1')) as flock,inv.movementdate,(invl.qtyinternaluse) as movementqty, "+

	         " ((cast(split_part((cast(((inv.movementdate::date) -( select min(mortality.startdate::date)from kfg_weeklymortality mortality where split_part(att.description,'_',1)=mortality.flock)) as varchar)),' ',1) as int))/7+1) as week,"+
	         // " ((CAST(substr(prod.value, 4, 6) AS INT)-1)/7)+1 as week, "+
               "  CAST(substr(prod.value, 4, 6) AS INT) as day, "+

				" case when (CAST(substr(prod.value, 3, 1)as varchar))='1' "+
				" or (CAST(substr(prod.value, 3, 1)as varchar))='3' "+
				" or (CAST(substr(prod.value, 3, 1)as varchar))='5' then 'PF' "+
				" when (CAST(substr(prod.value, 3, 1)as varchar))='2' "+
				" or (CAST(substr(prod.value,3, 1)as varchar))='4' "+
				" or (CAST(substr(prod.value, 3, 1)as varchar))='6' then 'PM' "+
				" when (CAST(substr(prod.value, 3, 1)as varchar))='0' then 'PX' end as type "+
				
			" from m_inventoryline invl "+
				" join m_inventory inv on (invl.m_inventory_id=inv.m_inventory_id) "+
				" left outer join c_charge cg on (invl.c_charge_id=cg.c_charge_id) "+
				" left outer join m_product prod on invl.m_product_id=prod.m_product_id "+
				" join m_product_category pcat on(prod.m_product_category_id=pcat.m_product_category_id) "+
				" join m_locator loc on invl.m_locator_id=loc.m_locator_id "+
				" join m_attributesetinstance att on invl.m_attributesetinstance_id=att.m_attributesetinstance_id "+
                " join ad_orginfo org on (inv.ad_org_id=org.ad_org_id) "+ 
									
			" where (inv.ad_client_id=1000000) "+
			    " and (inv.docstatus='CO') "+
			    " and (invl.qtyinternaluse) > 0"+
			     
			    //" and (split_part(att.description,'_','1')) ='29' " +
			    //"'"+p_flock+"' "+
	            " and prod.value not like '%A%' "+
			    " and pcat.name like '%Production%' "+
			    " and inv.created > (select COALESCE(max(created),(select min(created) from m_inventory)) from KFG_WeeklyMortality where (type='PF' or type='PM' or type='PX')) "+
		     " order by (split_part(att.description,'_','1')),prod.value "+
    " ) "+ 

    " union all "+

           " ( "+
            " select distinct org.ad_org_id ,prod.m_product_id as productId,loc.m_locator_id,prod.value, "+
	        " (split_part(att.description,'_','1')) as flock,uh.movementdate,(uh.mortalityqty) as movementqty, "+

		    " ((cast(split_part((cast(((uh.movementdate::date) -( select min(mortality.startdate::date)from kfg_weeklymortality mortality where split_part(att.description,'_',1)=mortality.flock)) as varchar)),' ',1) as int))/7+1) as week,"+
	        //" ((CAST(substr(prod.value, 4, 6) AS INT)-1)/7)+1 as week, "+
            " CAST(substr(prod.value, 4, 6) AS INT) as day, "+

			" case when (CAST(substr(prod.value, 3, 1)as varchar))='1' "+
			" or (CAST(substr(prod.value, 3, 1)as varchar))='3' "+
			" or (CAST(substr(prod.value, 3, 1)as varchar))='5' then 'PF' "+
			" when (CAST(substr(prod.value, 3, 1)as varchar))='2' "+
			" or (CAST(substr(prod.value,3, 1)as varchar))='4' "+
			" or (CAST(substr(prod.value, 3, 1)as varchar))='6' then 'PM' "+
			" when (CAST(substr(prod.value, 3, 1)as varchar))='0' then 'PX' end as type "+
				
			" from  m_chickprod_unhatched uh "+
				
			" left outer join m_product prod on uh.m_product_id=prod.m_product_id "+
			" join m_product_category pcat on(prod.m_product_category_id=pcat.m_product_category_id) "+
			" join m_locator loc on uh.m_locator_id=loc.m_locator_id "+
			" join m_attributesetinstance att on uh.m_attributesetinstance_id=att.m_attributesetinstance_id "+
                           
			" join ad_orginfo org on (uh.ad_org_id=org.ad_org_id) "+ 
									
			" where (uh.ad_client_id=1000000) "+
			    
			 " and (uh.mortalityqty)>0 "+
			     
			//" and (split_part(att.description,'_','1')) ='29' " +
			//"'"+p_flock+"' "+
	         " and prod.value not like '%A%' "+
			 " and pcat.name like '%Production%' "+
			 " and uh.created > (select COALESCE(max(created),(select min(created) from m_chickprod_unhatched)) from KFG_WeeklyMortality where (type='PF' or type='PM' or type='PX')) "+
		     " order by (split_part(att.description,'_','1')),prod.value "+

  " ) )as invent "+

" order by invent.flock,invent.value";
		
		//PreparedStatement pstmt = null;
		try
		{
			//pstmt = DB.prepareStatement (sql, get_TrxName());
			//ResultSet rs = pstmt.executeQuery();
			java.sql.Connection conn = null;
			java.sql.Statement st = null;	
			conn = DB.getConnectionRW(true);
			st = conn.createStatement();
			
			ResultSet rs = st.executeQuery(sql);
			
			ArrayList al=new ArrayList(); 
			while (rs.next ())
			{
				String flock=rs.getString("flock");
				Integer orgid=rs.getInt("ad_org_id");
				Integer product=rs.getInt("productId");
	        	BigDecimal quantity=rs.getBigDecimal("movementqty");
	        	Timestamp pdate=rs.getTimestamp("movementdate");
	        	String value=rs.getString("value");
	        	BigDecimal week=rs.getBigDecimal("week");
	        	BigDecimal day=rs.getBigDecimal("day");
	        	String type=rs.getString("type");
	        	Integer locator=rs.getInt("m_locator_id");
	 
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
	        	 al.add(v);
	           map.put(flock, al);
	         
			}
			System.out.println("map::"+map);
			
			 Iterator iter = map.entrySet().iterator();
             
		       	while (iter.hasNext()) 
		        {
		          Map.Entry entry = (Map.Entry)iter.next();
		          String flockid = (String)entry.getKey();
		          ArrayList list =(ArrayList)entry.getValue();
		          if(list!=null && list.size()>0)
		          {
		        	    ArrayList list1=new ArrayList();
		        		ArrayList list2=new ArrayList();
		        		ArrayList list3=new ArrayList();
		        	  
		        	  for(int i=0;i<list.size();i++) 
		        	  {
		        		  //if(i%7==0)
		        		  //{
		        		Vector v=(Vector)list.get(i); 
		        		  
		        		//String flock1=(String)v.get(0);
		        		//Integer orgid1=(Integer)v.get(1);
		        		//Integer product1=(Integer)v.get(2);
		        		//BigDecimal quantity1=(BigDecimal)v.get(3);
		        		//Timestamp pdate1=(Timestamp)v.get(4);
		        		//String value1=(String)v.get(5);
		        		//BigDecimal week1=(BigDecimal)v.get(6);
		        		//BigDecimal day1=(BigDecimal)v.get(7);
		        		String type1=(String)v.get(8);
		        		//Integer locator1=(Integer)v.get(9);
		        	
		        		 
			    	       if(type1.equals("PF"))	
			    	       {
			    	    	   list1.add(v);
			    	    	   System.out.print(list1);
			    	       }
			    	    	   
			    	       else if(type1.equals("PM"))
			    	       {
			    	    	  
			    	    	   list2.add(v);
			    	    	   System.out.print(list2);
			    	       }
			    	       else if(type1.equals("PX"))
			    	       {
			    	    	   list3.add(v);
			    	    	   System.out.print(list3);
			    	       }
		        	  }  
		    	      
		        	//this for loop is  for female bird list    
		    	       for(int j=0;j<list1.size();j++){
		    	    		   ///if(j%7==0){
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
		    	    	     	    	   
		    	    	   
		        		X_KFG_WeeklyMortality weeklymortality = new X_KFG_WeeklyMortality(getCtx(),0,get_TrxName());
 
                      weeklymortality.setFlock(flock);
						weeklymortality.setAD_Org_ID(orgid);
						weeklymortality.setM_Product_ID(product);
						weeklymortality.setquantity(quantity);
						weeklymortality.setStartDate(pdate);
						weeklymortality.setValue(value);
						weeklymortality.setWeek(week);
						weeklymortality.setDay(day);
						weeklymortality.setType(type);
						weeklymortality.setM_Locator_ID(locator);
					    count++;
		        		  
							if(!weeklymortality.save())  // if does not save then
							{
								log.warning("Error saving in the KFG_weeklymortality table");
							}
							else
							{
								
							//Integer in= count++;
								//thisFlockRecord += 1;
							 }
		    	            ///}
		    	    		   continue;
		    	    	   }  //End of female bird's for loop and insertion in the table  
		    	   
		    	       
		    	//this for loop is  for male bird list
		    	       
		    	    	   for(int k=0;k<list2.size();k++){
		    	    		///   if(k%7==0){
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
		    	    	     	    	   
		    	    	   
		        		X_KFG_WeeklyMortality weeklymortality = new X_KFG_WeeklyMortality(getCtx(),0,get_TrxName());
 
                      weeklymortality.setFlock(flock);
						weeklymortality.setAD_Org_ID(orgid);
						weeklymortality.setM_Product_ID(product);
						weeklymortality.setquantity(quantity);
						weeklymortality.setStartDate(pdate);
						weeklymortality.setValue(value);
						weeklymortality.setWeek(week);
						weeklymortality.setDay(day);
						weeklymortality.setType(type);
						weeklymortality.setM_Locator_ID(locator);
					    count++;
		        		  
							if(!weeklymortality.save())  // if does not save then
							{
								log.warning("Error saving in the KFG_weeklymortality table");
							}
							else
							{
								
							//Integer in= count++;
								//thisFlockRecord += 1;
							 }
		    	           /// }
		    	    	   }
		    	    //End of male bird's for loop and insertion in the table  
		    	    	
		    	    	   
		    	    //this for loop is  for type is blank bird list
			    	       
		    	    	   for(int l=0;l<list3.size();l++){
		    	    		 ///  if(l%7==0){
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
		    	    	     	    	   
		    	    	   
		        		X_KFG_WeeklyMortality weeklymortality = new X_KFG_WeeklyMortality(getCtx(),0,get_TrxName());
 
                      weeklymortality.setFlock(flock);
						weeklymortality.setAD_Org_ID(orgid);
						weeklymortality.setM_Product_ID(product);
						weeklymortality.setquantity(quantity);
						weeklymortality.setStartDate(pdate);
						weeklymortality.setValue(value);
						weeklymortality.setWeek(week);
						weeklymortality.setDay(day);
						weeklymortality.setType(type);
						weeklymortality.setM_Locator_ID(locator);
					    count++;
		        		  
							if(!weeklymortality.save())  // if does not save then
							{
								log.warning("Error saving in the KFG_weeklymortality table");
							}
							else
							{
								
							//Integer in= count++;
								//thisFlockRecord += 1;
							 }
		    	            ///}
		    	    	   }
		    	    //End of blank type for loop and insertion in the table  
		          }
		          else
		          {
		        	  System.out.println("List is not valid");
		          }
		        }
			
		        rs.close ();
		        conn.close ();
			   // pstmt.close ();
	  }
		catch(Exception e)
		{
			System.out.println("Record didn't save cause : " +e.getMessage());
		} 
		
		return "Ok Created="+count;
	
    }
}