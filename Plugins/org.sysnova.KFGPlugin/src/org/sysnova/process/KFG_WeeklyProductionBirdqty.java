package org.eevolution.process;
import java.math.BigDecimal;
//import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import org.compiere.util.Env;
import org.eevolution.model.X_KFG_WeeklyData;


/**
 * @author Shyamal@Sysnova  06-08-11
 */
public class KFG_WeeklyProductionBirdqty extends SvrProcess
{  
	//private String p_flock = "";

	protected void prepare ()
	{
		
	/*	ProcessInfoParameter[] para = getParameter();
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
        
      String sql= "select f.ad_org_id,f.movementdate,f.flock,f.productId,f.value,coalesce(f.movementqty,0) as movementqty,coalesce(f.movementqty,0) as movementqty1,f.eggqty,coalesce(f.week,0) as week,f.m_locator_id,f.day,f.type "+
                      " from "+                    
                     
                     " ( "+
                     "( (select org.ad_org_id,p.movementdate,CAST(split_part(att.description,'_',1)as varchar) as flock,"+   
                     " prod.m_product_id as productId,prod.value,pl.movementqty, 0 as eggqty,"+
                     
                     "((cast(split_part((cast(((p.movementdate::date) -( select min(data.startdate::date)from kfg_weeklydata data where split_part(att.description,'_',1)=data.flock)) as varchar)),' ',1) as int))/7+1) as week,"+ 
                     
                     //" ((CAST(substr(prod.value, 4, 6) AS INT)-1)/7)+1 as week,"+ 
                     
                     " CAST(substr(prod.value, 4, 6) AS INT) as day, "+
                    " loc.m_locator_id,"+ 
                    
                    " case when (CAST(substr(prod.value, 3, 1)as varchar))='1' or (CAST(substr(prod.value, 3, 1)as varchar))='3'"+ 
    	             " or (CAST(substr(prod.value, 3, 1)as varchar))='5' or (CAST(substr(prod.value, 1, 3)as varchar))='115' or (CAST(substr(prod.value, 1, 3)as varchar))='116' then 'PF' "+
    	             " when (CAST(substr(prod.value, 3, 1)as varchar))='2' or (CAST(substr(prod.value, 3, 1)as varchar))='4'"+ 
    	             " or (CAST(substr(prod.value, 3, 1)as varchar))='6' then 'PM' "+
    	            " when (CAST(substr(prod.value, 3, 1)as varchar))='0' then 'PX' end as type"+
    	                   		        
                    " from  m_production p"+
                     " join m_productionplan pp on(p.m_production_id=pp.m_production_id)"+
                        
                     " join m_productionline pl on(pp.m_productionplan_id=pl.m_productionplan_id)"+
       		         " join m_product prod on(prod.m_product_id=pl.m_product_id)"+
       		         " join m_product_category pcat on(prod.m_product_category_id=pcat.m_product_category_id)"+
       		         " join m_attributesetinstance att on(att.m_attributesetinstance_id=pl.m_attributesetinstance_id)"+
       		         " join ad_orginfo org on(org.ad_org_id=pl.ad_org_id)"+
       		         " join m_locator loc on(pl.m_locator_id=loc.m_locator_id)"+
       		        
       		         " where (pl.ad_client_id=1000000)"+ 
       		         " and att.m_attributesetinstance_id<>0"+
       			     " and pl.movementqty>0"+
       			     " and (pcat.name like '%Production%')"+
       			     " and prod.value not like '%A'"+ 
      			     //" and split_part(att.description,'_',1)= '529' " +
      			     //'"+p_flock+"' "+
       			     //" and (split_part(att.description,'_',1)='662' or split_part(att.description,'_',1)='529' or split_part(att.description,'_',1)='34')"+
       			       			    
       			     " and pl.created >(select COALESCE(max(created),(select min(created) from m_production)) from KFG_WeeklyData where (type='PF' or type='PM' or type='PX')) "+
       			     " order by split_part(att.description,'_',1),prod.value,p.movementdate"+
    " )"+
    
    
    
   " union all"+
    
    
    " (select org.ad_org_id,inv.movementdate,CAST(split_part(att.description,'_',1)as varchar) as flock,"+   
                     " prod.m_product_id as productId,prod.value,invl.qtybook as movementqty,"+
                     " 0 as egg,"+
                     


                     
" ((cast(split_part((cast(((inv.movementdate::date) -( select min(data.startdate::date)from kfg_weeklydata data where split_part(att.description,'_',1)=data.flock)) as varchar)),' ',1) as int))/7+1) as week,"+ 
	

	                " CAST(substr(prod.value, 4, 6) AS INT) as day,"+ 
                    " loc.m_locator_id,"+
                    
                    " case when (CAST(substr(prod.value, 3, 1)as varchar))='1' or (CAST(substr(prod.value, 3, 1)as varchar))='3'"+ 
    	            " or (CAST(substr(prod.value, 3, 1)as varchar))='5' or (CAST(substr(prod.value, 1, 3)as varchar))='115' or (CAST(substr(prod.value, 1, 3)as varchar))='116' then 'PF'"+
    	            " when (CAST(substr(prod.value, 3, 1)as varchar))='2' or (CAST(substr(prod.value, 3, 1)as varchar))='4'"+ 
    	            " or (CAST(substr(prod.value, 3, 1)as varchar))='6' then 'PM'  end as type"+
    	             
    	                   		        
          " from  m_inventoryline invl"+
		         " join m_inventory inv on (invl.m_inventory_id=inv.m_inventory_id)"+
				 " left outer join c_charge cg on (invl.c_charge_id=cg.c_charge_id)"+
				 " left outer join m_product prod on invl.m_product_id=prod.m_product_id"+
				 " join m_product_category pcat on(prod.m_product_category_id=pcat.m_product_category_id)"+
				 " join m_locator loc on invl.m_locator_id=loc.m_locator_id "+
				 " join m_attributesetinstance att on invl.m_attributesetinstance_id=att.m_attributesetinstance_id"+
                 " join ad_orginfo org on (inv.ad_org_id=org.ad_org_id) "+
									
			 " where 	(inv.ad_client_id=1000000)"+
			     " and (inv.docstatus='CO') "+
			     " and ((invl.qtyinternaluse) > 0)"+
			     //" and split_part(att.description,'_',1)='529' " +
			     //"'"+p_flock+"' "+
			    // " and (split_part(att.description,'_',1)='662'  or split_part(att.description,'_',1)='529' or split_part(att.description,'_',1)='34')"+
	        	 " and (prod.value not like '%A%') "+
			     " and (pcat.name like '%Production%')"+ 
			     " and (substr(prod.value,3,1)!='5')"+
			     " and substr(prod.value,1,3)!='116'"+
			     " and substr(prod.value,1,3)!='111'	"+
			     " and substr(prod.value,1,3)!='113'"+		     
			     
       			       			    
       			" and invl.created >(select COALESCE(max(created),(select min(created) from m_production)) from KFG_WeeklyData where (type='PF' or type='PM' or type='PX'))"+ 
       			
			" order by split_part(att.description,'_',1),prod.value,inv.movementdate"+
    " ))"+
    
    

    " union all"+

   " ("+
              " select org.ad_org_id,p.movementdate,CAST(split_part(att.description,'_',1)as varchar) as flock,"+   
                    " prod.m_product_id as productId, prod.value ,"+
                     " coalesce(cast(split_part(pp.description,'=',2) as INT),0)  as movementqty,pl.movementqty as eggqty,"+
                    
                     "((cast(split_part((cast(((p.movementdate::date) -( select min(data.startdate::date)from kfg_weeklydata data where split_part(att.description,'_',1)=data.flock)) as varchar)),' ',1) as int))/7+1) as week,"+
                     //" ((CAST(substr(prod.value, 4, 6) AS INT)-1)/7)+1 as week,"+ 
                     
                     " CAST(substr(prod.value, 4, 6) AS INT) as day, "+
                    " loc.m_locator_id,"+ 
                    
	   " case when (CAST(substr(prod.value, 3, 1)as varchar))='1' or (CAST(substr(prod.value, 3, 1)as varchar))='3'"+ 
        " or (CAST(substr(prod.value, 3, 1)as varchar))='5' or (CAST(substr(prod.value, 1, 3)as varchar))='115' or (CAST(substr(prod.value, 1, 3)as varchar))='116' then 'PF' "+
        " when (CAST(substr(prod.value, 3, 1)as varchar))='2' or (CAST(substr(prod.value, 3, 1)as varchar))='4'"+ 
        " or (CAST(substr(prod.value, 3, 1)as varchar))='6' then 'PM' "+
         " when (CAST(substr(prod.value, 3, 1)as varchar))='0' then 'PX' end as type"+
    	                   		        
                    " from  m_production p"+
                     " join m_productionplan pp on(p.m_production_id=pp.m_production_id)"+
                        
                     " join m_productionline pl on(pp.m_productionplan_id=pl.m_productionplan_id)"+
       		         " join m_product prod on(prod.m_product_id=pl.m_product_id)"+
       		         " join m_product_category pcat on(prod.m_product_category_id=pcat.m_product_category_id)"+
       		         " join m_attributesetinstance att on(att.m_attributesetinstance_id=pl.m_attributesetinstance_id)"+
       		         " join ad_orginfo org on(org.ad_org_id=pl.ad_org_id)"+
       		         " join m_locator loc on(pl.m_locator_id=loc.m_locator_id)"+
       		        
       		        " where (pl.ad_client_id=1000000)"+ 
       		         " and att.m_attributesetinstance_id<>0"+
       			     " and pl.movementqty>0"+
       			     " and pcat.name like '%Egg%'"+ 
       			     " and prod.value not like '%A'"+ 
       			     " and split_part(pp.description,'=',2)!='' "+
       			     //" and split_part(att.description,'_',1)='529' " +
       			     //"'"+p_flock+"' "+ 
       			     //" and (split_part(att.description,'_',1)='662' or split_part(att.description,'_',1)='529' or split_part(att.description,'_',1)='34')"+
       			       			    
       			     " and pl.created >(select COALESCE(max(created),(select min(created) from m_production)) from KFG_WeeklyData where (type='PF' or type='PM' or type='PX'))"+ 
       			     " order by split_part(att.description,'_',1),p.movementdate"+
		
   " ) ) as f   order by flock,movementdate,week";
		
        System.out.println("SQL="+sql);
        //System.out.println("Flock="+p_flock);
		//PreparedStatement pstmt = null;
		try
		{
			java.sql.Connection conn = null;
			java.sql.Statement st = null;	
			conn = DB.getConnectionRW(true);
			st = conn.createStatement();
			
			ResultSet rs = st.executeQuery(sql);
			
			//pstmt = DB.prepareStatement (sql, get_TrxName());
			//ResultSet rs = pstmt.executeQuery();
			ArrayList al=new ArrayList(); 
			while (rs.next ())
			{
				String flock=rs.getString("flock");
				Integer orgid=rs.getInt("ad_org_id");
				Integer product=rs.getInt("productId");
	        	BigDecimal quantity=rs.getBigDecimal("movementqty");
	        	BigDecimal quantity1=rs.getBigDecimal("movementqty1");
	        	Timestamp pdate=rs.getTimestamp("movementdate");
	        	String value=rs.getString("value");
	        	BigDecimal week=rs.getBigDecimal("week");
	        	BigDecimal day=rs.getBigDecimal("day");
	        	String type=rs.getString("type");
	        	Integer locator=rs.getInt("m_locator_id");
	        	BigDecimal eggqty=rs.getBigDecimal("eggqty");
	        	
	        	  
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
	        	 v.add(eggqty);
	        	 v.add(quantity1);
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
		        		ArrayList list4=new ArrayList();
		        	  for(int i=0;i<list.size();i++) 
		        	  {
		        		 
		        		Vector v=(Vector)list.get(i); 
		        		  
		        		String type1=(String)v.get(8);
		        		String value1=(String)v.get(5);
		        		String value2=value1.substring(0,3);
		        			 
			    	      
			    	       if((type1.equals("PF")) && (value2.equals("115")))
			    	       {
			    	    	   list1.add(v);
			    	    	   System.out.print(list1);
			    	       }
			    	       else if((type1.equals("PF")) && (value2.equals("116")))	
			    	       {
			    	    	   list3.add(v);
			    	    	   System.out.print(list3);
			    	       }
			    	       else if(type1.equals("PF") || type1.equals("PX"))	
			    	       {
			    	    	   list1.add(v);
			    	    	   System.out.print(list1);
			    	       }
			    	    	
			    	       
			    	       else if(type1.equals("PM") && (value2.equals("112")))
			    	       {
			    	    	  
			    	    	   list2.add(v);
			    	    	   System.out.print(list2);
			    	       }
			    	       
			    	       else if(type1.equals("PM") && (value2.equals("114")))
			    	       {
			    	    	  
			    	    	   list4.add(v);
			    	    	   System.out.print(list4);
			    	       } 
			    	       
			    	       else if(type1.equals("PM"))
			    	       {
			    	    	  
			    	    	   list2.add(v);
			    	    	   System.out.print(list2);
			    	       }
			    	     }  
		    	       	//this for loop is  for female bird list 
		        	  
		        	  //  int counter=0;
		        	    int eggqty1=0;
		        	    int birdqty1=0;
		        	    BigDecimal eggqty2=new BigDecimal(eggqty1);
		        	    BigDecimal birdqty2=new BigDecimal(birdqty1);
		        	    
		    	       for(int j=0;j<list1.size();j++){
		    	    		   
		    	    			   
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
		        		BigDecimal eggqty=(BigDecimal)v1.get(10);
		        		BigDecimal quantity1=(BigDecimal)v1.get(11);
		        		
		        		eggqty2=eggqty2.add(eggqty);
		        		birdqty2=birdqty2.add(quantity1);
		        		System.out.print(eggqty2);
		        		
		        		//if(j%7==0){
		        			if((j+1)==list1.size())
		        			{
		        				
		        				X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
		        				   
		                        weeklydata.setFlock(flock);
								weeklydata.setAD_Org_ID(orgid);
								weeklydata.setM_Product_ID(product);
								weeklydata.setquantity(quantity);
								weeklydata.setM_AttributeSetInstance_ID(birdqty2);
								weeklydata.setStartDate(pdate);
								weeklydata.setValue(value);
								weeklydata.setWeek(week);
		                        weeklydata.setDay(day);
								weeklydata.setType(type);
								weeklydata.setM_Locator_ID(locator);
								weeklydata.setEggQty(eggqty2);
								
							    count++;
							   
				        		  
									if(!weeklydata.save())  // if does not save then
									{
										log.warning("Error saving in the KFG_WeeklyData table");
									}
									else
									{
						
									 }
				        		
				        		eggqty2=Env.ZERO;
								birdqty2=Env.ZERO;
				        		}	
									 
				        		
		        			else
		        			{
		        			       for(int x=j+1;x<j+2;x++){
				    	    		 Vector v11=(Vector)list1.get(x);  
						    	     BigDecimal week1=(BigDecimal)v11.get(6);
						        		
				        		 if(!week.equals(week1))
				        		 {
				        		
				        		X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
		   
		                        weeklydata.setFlock(flock);
								weeklydata.setAD_Org_ID(orgid);
								weeklydata.setM_Product_ID(product);
								weeklydata.setquantity(quantity);
								weeklydata.setM_AttributeSetInstance_ID(birdqty2);
								weeklydata.setStartDate(pdate);
								weeklydata.setValue(value);
								weeklydata.setWeek(week);
		                        weeklydata.setDay(day);
								weeklydata.setType(type);
								weeklydata.setM_Locator_ID(locator);
								weeklydata.setEggQty(eggqty2);
								
							    count++;
							   
				        		  
									if(!weeklydata.save())  // if does not save then
									{
										log.warning("Error saving in the KFG_WeeklyData table");
									}
									else
									{
						
									 }
				        		
				        		eggqty2=Env.ZERO;
								birdqty2=Env.ZERO;
				        		}	
							  } 
				        	 } 
		        			}
		        			
		        	 //End of female bird's for loop and insertion in the table  
		    	   
		    	       
		    	       for(int j=0;j<list3.size();j++){
	    	    		   
    	    			   
			    	    	Vector v1=(Vector)list3.get(j);  
			    	    	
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
			        		BigDecimal eggqty=(BigDecimal)v1.get(10);
			        		BigDecimal quantity1=(BigDecimal)v1.get(11);
			        		
			        		eggqty2=eggqty2.add(eggqty);
			        		birdqty2=birdqty2.add(quantity1);
			        		System.out.print(eggqty2);
			        		
			        		//if(j%7==0){
			        			if((j+1)==list3.size())
			        			{
			        				
			        				X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
			        				   
			                        weeklydata.setFlock(flock);
									weeklydata.setAD_Org_ID(orgid);
									weeklydata.setM_Product_ID(product);
									weeklydata.setquantity(quantity);
									weeklydata.setM_AttributeSetInstance_ID(birdqty2);
									weeklydata.setStartDate(pdate);
									weeklydata.setValue(value);
									weeklydata.setWeek(week);
			                        weeklydata.setDay(day);
									weeklydata.setType(type);
									weeklydata.setM_Locator_ID(locator);
									weeklydata.setEggQty(eggqty2);
									
								    count++;
								   
					        		  
										if(!weeklydata.save())  // if does not save then
										{
											log.warning("Error saving in the KFG_WeeklyData table");
										}
										else
										{
							
										 }
					        		
					        		eggqty2=Env.ZERO;
									birdqty2=Env.ZERO;
					        		}	
										 
					        		
			        			else
			        			{
			        			       for(int x=j+1;x<j+2;x++){
					    	    		 Vector v11=(Vector)list3.get(x);  
							    	     BigDecimal week1=(BigDecimal)v11.get(6);
							        		
					        		 if(!week.equals(week1))
					        		 {
					        		
					        		X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
			   
			                        weeklydata.setFlock(flock);
									weeklydata.setAD_Org_ID(orgid);
									weeklydata.setM_Product_ID(product);
									weeklydata.setquantity(quantity);
									weeklydata.setM_AttributeSetInstance_ID(birdqty2);
									weeklydata.setStartDate(pdate);
									weeklydata.setValue(value);
									weeklydata.setWeek(week);
			                        weeklydata.setDay(day);
									weeklydata.setType(type);
									weeklydata.setM_Locator_ID(locator);
									weeklydata.setEggQty(eggqty2);
									
								    count++;
								   
					        		  
										if(!weeklydata.save())  // if does not save then
										{
											log.warning("Error saving in the KFG_WeeklyData table");
										}
										else
										{
							
										 }
					        		
					        		eggqty2=Env.ZERO;
									birdqty2=Env.ZERO;
					        		}	
								  } 
					        	 } 
			        			}
			        			
			        	 //End of female bird's for loop and insertion in the table  
		    	       
		    	       
		    	       
		    	       
		    	       
		    	//this for loop is  for male bird list
		    	       
		    	    	   for(int k=0;k<list2.size();k++){
		    	    		  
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
		        		BigDecimal eggqty=(BigDecimal)v2.get(10);
		        		BigDecimal quantity1=(BigDecimal)v2.get(11);    	    	   
		        		
		        				        		
		        		/*if(k%7==0){
		        			
		        		X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
   
                        weeklydata.setFlock(flock);
						weeklydata.setAD_Org_ID(orgid);
						weeklydata.setM_Product_ID(product);
						weeklydata.setquantity(quantity);
						weeklydata.setM_AttributeSetInstance_ID(quantity1);
						weeklydata.setStartDate(pdate);
						weeklydata.setValue(value);
						weeklydata.setWeek(week);
						weeklydata.setDay(day);
						weeklydata.setType(type);
						weeklydata.setM_Locator_ID(locator);
						weeklydata.setEggQty(eggqty);
					    count++;
		        		  
							if(!weeklydata.save())  // if does not save then
							{
								log.warning("Error saving in the KFG_WeeklyData table");
							}
							else
							{
							
							 }*/
		        		if((k+1)==list2.size())
	        			{
	        				
	        				X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
	        				   
	        				weeklydata.setFlock(flock);
							weeklydata.setAD_Org_ID(orgid);
							weeklydata.setM_Product_ID(product);
							weeklydata.setquantity(quantity);
							weeklydata.setM_AttributeSetInstance_ID(quantity1);
							weeklydata.setStartDate(pdate);
							weeklydata.setValue(value);
							weeklydata.setWeek(week);
							weeklydata.setDay(day);
							weeklydata.setType(type);
							weeklydata.setM_Locator_ID(locator);
							weeklydata.setEggQty(eggqty);
						    count++;
						   
			        		  
								if(!weeklydata.save())  // if does not save then
								{
									log.warning("Error saving in the KFG_WeeklyData table");
								}
								else
								{
					
								 }
							
	        			}
		        		else
	        			{
	        			       for(int x=k+1;x<k+2;x++){
			    	    		 Vector v11=(Vector)list2.get(x);  
					    	     BigDecimal week1=(BigDecimal)v11.get(6);
					        		
			        		 if(!week.equals(week1))
			        		 {
			        		
			        		X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
	   
	                        weeklydata.setFlock(flock);
							weeklydata.setAD_Org_ID(orgid);
							weeklydata.setM_Product_ID(product);
							weeklydata.setquantity(quantity);
							weeklydata.setM_AttributeSetInstance_ID(birdqty2);
							weeklydata.setStartDate(pdate);
							weeklydata.setValue(value);
							weeklydata.setWeek(week);
	                        weeklydata.setDay(day);
							weeklydata.setType(type);
							weeklydata.setM_Locator_ID(locator);
							weeklydata.setEggQty(eggqty);
							
						    count++;
						   
			        		  
								if(!weeklydata.save())  // if does not save then
								{
									log.warning("Error saving in the KFG_WeeklyData table");
								}
								else
								{
					
								 }
			        		 }
		    	    	   }
	        			}
		    	    
		          }
		    	    	   
		    	    	   ////////
		    	    	   
		    	    	   for(int k=0;k<list4.size();k++){
			    	    		  
				    	    	Vector v2=(Vector)list4.get(k);  
				    	    	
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
				        		BigDecimal eggqty=(BigDecimal)v2.get(10);
				        		BigDecimal quantity1=(BigDecimal)v2.get(11);    	    	   
				        		
				        		
				        		
				        		if((k+1)==list4.size())
			        			{
			        				
			        				X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
			        				   
			        				weeklydata.setFlock(flock);
									weeklydata.setAD_Org_ID(orgid);
									weeklydata.setM_Product_ID(product);
									weeklydata.setquantity(quantity);
									weeklydata.setM_AttributeSetInstance_ID(quantity1);
									weeklydata.setStartDate(pdate);
									weeklydata.setValue(value);
									weeklydata.setWeek(week);
									weeklydata.setDay(day);
									weeklydata.setType(type);
									weeklydata.setM_Locator_ID(locator);
									weeklydata.setEggQty(eggqty);
								    count++;
								   
					        		  
										if(!weeklydata.save())  // if does not save then
										{
											log.warning("Error saving in the KFG_WeeklyData table");
										}
										else
										{
							
										 }
									
			        			}
				        		else
			        			{
			        			       for(int x=k+1;x<k+2;x++){
					    	    		 Vector v11=(Vector)list4.get(x);  
							    	     BigDecimal week1=(BigDecimal)v11.get(6);
							        		
					        		 if(!week.equals(week1))
					        		 {
					        		
					        		X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
			   
			                        weeklydata.setFlock(flock);
									weeklydata.setAD_Org_ID(orgid);
									weeklydata.setM_Product_ID(product);
									weeklydata.setquantity(quantity);
									weeklydata.setM_AttributeSetInstance_ID(birdqty2);
									weeklydata.setStartDate(pdate);
									weeklydata.setValue(value);
									weeklydata.setWeek(week);
			                        weeklydata.setDay(day);
									weeklydata.setType(type);
									weeklydata.setM_Locator_ID(locator);
									weeklydata.setEggQty(eggqty);
									
								    count++;
								   
					        		  
										if(!weeklydata.save())  // if does not save then
										{
											log.warning("Error saving in the KFG_WeeklyData table");
										}
										else
										{
							
										 }
					        		 }
				    	    	   }
			        			}
				    	    
				          }
		    	    	// end for loop for kkk
		          }
		          else
		          {
		        	  System.out.println("List is not valid");
		          }
		        }
			
		        rs.close ();
		        conn.close();
		        // pstmt.close ();
	  }
		catch(SQLException e)
		{
			System.out.println("Error From Try Block : " +e.getMessage());
		} 
		
		return "Ok Created="+count;
	
    }
}