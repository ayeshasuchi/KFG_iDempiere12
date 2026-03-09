package org.eevolution.process;
import java.math.BigDecimal;
//import java.sql.PreparedStatement;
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
import org.eevolution.model.X_KFG_WeeklyData;

/**
 * @author Shyamal@Sysnova  02-11-11
 */
public class KFG_WeeklyGrowingBirdqty extends SvrProcess
{  
	
	
	protected void prepare ()
	{
		/*ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("m_ctx")) 
				m_ctx = (Properties)para[i].getParameter();			
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}*/
	}	//	prepare

	
	@SuppressWarnings("unchecked")
	protected String doIt () throws Exception
	
	{   
		

		int count=0;
        TreeMap<String,ArrayList> map = new TreeMap<String,ArrayList>();

		String sql = " select distinct split_part(att.description,'_',1) as flock "+
                     " from  m_production p"+
						     " join m_productionplan pp on(p.m_production_id=pp.m_production_id)"+
						     " join m_productionline pl on(pp.m_productionplan_id=pl.m_productionplan_id)"+
						     " join m_attributesetinstance att on(att.m_attributesetinstance_id=pl.m_attributesetinstance_id)"+
						
					 " where (p.movementdate>(case when (select max(closedate) from kfg_weeklydata where processed='Y' and type in('GF','GM','GX')) is null then to_timestamp('01 Jan 2009', 'DD Mon YYYY')"+ 
						                           " else  (select max(closedate) from kfg_weeklydata where processed='Y' and type in('GF','GM','GX')) end))"+
						     " aAkhanagarAnd split_part(att.description,'_',1)!=''"+
						    // " and split_part(att.description,'_',1) in('34','663')"+
					 " order by split_part(att.description,'_',1)";
		
		//PreparedStatement pstmt = null;
		try
		{
			java.sql.Connection conn = null;
			java.sql.Statement st = null;
			conn = DB.getConnectionRW(true);
			st = conn.createStatement();
			ResultSet rs = st.executeQuery(sql);
			
			//pstmt = DB.prepareStatement (sql, get_TrxName());
			//System.out.print(sql);
			//ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				String flock1 = rs.getString("flock");
				//if(flock.length() <=  0 )
					//continue;
				/**
				 * Now pick up the complete line of this flock
				 * this query fetching bird quantity
				 */
				
		
            String sql1= "select org.ad_org_id,p.movementdate,CAST(split_part(att.description,'_',1)as varchar) as flock,"+   
                    " prod.m_product_id as productId,prod.value,pl.movementqty, "+ 
                    " ((CAST(substr(prod.value, 4, 6) AS INT)-1)/7)+1 as week, "+
                    " CAST(substr(prod.value, 4, 6) AS INT) as day, "+
                    " loc.m_locator_id, "+                   
                    "((case when(split_part(att.description,'_',8))='' then '0' else split_part(att.description,'_',8) end)::text::float::numeric) as bdywgt,"+
                    " case when (CAST(substr(prod.value, 3, 1)as varchar))='1' or (CAST(substr(prod.value, 3, 1)as varchar))='3' "+
    	            " or (CAST(substr(prod.value, 3, 1)as varchar))='5' then 'GF' "+
    	            " when (CAST(substr(prod.value, 3, 1)as varchar))='2' or (CAST(substr(prod.value, 3, 1)as varchar))='4' "+
    	            " or (CAST(substr(prod.value, 3, 1)as varchar))='6' then 'GM' " +
    	            "when (CAST(substr(prod.value, 3, 1)as varchar))='0' then 'GX' end as type "+
    	             
       		        
                    " from  m_production p"+
                    " join m_productionplan pp on(p.m_production_id=pp.m_production_id)"+
                        
                    " join m_productionline pl on(pp.m_productionplan_id=pl.m_productionplan_id)"+ 
       		        " join m_product prod on(prod.m_product_id=pl.m_product_id)"+ 
       		        " join m_product_category pcat on(prod.m_product_category_id=pcat.m_product_category_id)"+
       		        " join m_attributesetinstance att on(att.m_attributesetinstance_id=pl.m_attributesetinstance_id)"+ 
       		        " join ad_orginfo org on(org.ad_org_id=pl.ad_org_id)"+
       		        " join m_locator loc on(pl.m_locator_id=loc.m_locator_id)"+
       		        
       		        " where (pl.ad_client_id=1000000) "+ 
       		        " and att.m_attributesetinstance_id<>0"+  
       			    " and pl.movementqty>0"+ 
       			    " and pcat.name like '%Growing'"+
       			    " and prod.value not like '%777%'"+ 
       			    " and prod.value not like '%999%'"+ 
       			    " and prod.value not like '%A'"+ 
       			    " and (split_part(att.description,'_',1)='"+flock1+"')" +
       			    " and (p.movementdate>(case when (select max(closedate) from kfg_weeklydata where  flock='"+flock1+"' and type in('GF','GM','GX')) is null then to_timestamp('01 Jan 2009', 'DD Mon YYYY')"+ 
                          " else  (select max(closedate) from kfg_weeklydata where flock='"+flock1+"' and type in('GF','GM','GX')) end))"+
       			    " order by split_part(att.description,'_',1),prod.value,p.movementdate";
		
		//PreparedStatement pstmt1 = null;
		try
		{
            st = conn.createStatement();
			ResultSet rs1 = st.executeQuery(sql1);
			
			//pstmt1 = DB.prepareStatement (sql1, get_TrxName());
			//ResultSet rs1 = pstmt1.executeQuery();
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
	        	BigDecimal bdywgt=rs1.getBigDecimal("bdywgt");
	        	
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
	        	 v.add(bdywgt);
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
		        		ArrayList list5=new ArrayList();
		        	  
		        	  for(int i=0;i<list.size();i++) 
		        	  {
		        		  //if(i%7==0)
		        		  //{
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
		        		BigDecimal bdywgt = (BigDecimal)v1.get(11);
		        		countProcessed++;
		        		
		        		int i = day.intValue();
		        		String value3=value.substring(0,3); 
		    		//if((i-1)%7==0){
		        	
		         String sql2="select max(week) from kfg_weeklydata where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		         System.out.print(sql2);
		         int week1 = DB.getSQLValue(get_TrxName(), sql2);
		         BigDecimal week2=new BigDecimal(week1);
		           if(!week2.equals(week))
				    {
		        	saveInKFG_WeeklyData(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate,bdywgt);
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
		        	UpdateCloseDate_WeeklyData(flock,orgid,week,type,closedate,value3,processed,bdywgt);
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
		        		BigDecimal bdywgt = (BigDecimal)v1.get(11);
		        		
		        		countProcessed++;
		    		
		        		int i = day.intValue();
		        		String value3=value.substring(0,3);
		        		//if((i-1)%7==0){
		        		
		         String sql2="select max(week) from kfg_weeklydata where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		         System.out.print(sql2);
		         int week1 = DB.getSQLValue(get_TrxName(), sql2);
		         BigDecimal week2=new BigDecimal(week1);
		           if(!week2.equals(week))
				    {
		        	saveInKFG_WeeklyData(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate,bdywgt);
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
		        	
		            	 UpdateCloseDate_WeeklyData(flock,orgid,week,type,closedate,value3,processed,bdywgt);//continue;		   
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
		        		BigDecimal bdywgt = (BigDecimal)v2.get(11);
		    	    	     	    	   
		        		countProcessed++;
		        		int i = day.intValue();
		        		String value3=value.substring(0,3);
		        	//	if((i-1)%7==0){
		        	
		        	
		        	String sql2="select max(week) from kfg_weeklydata where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		 		     System.out.print(sql2);
		 		     int week1 = DB.getSQLValue(get_TrxName(), sql2);
		 		     BigDecimal week2=new BigDecimal(week1);
		 		        if(!week2.equals(week))
		 		        {
		 		        	saveInKFG_WeeklyData(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate,bdywgt);
		 		        	countProcessed=1;
		 		        	count++;
		 		        }
		        	//	}
		 		        else
		 		         {
		 		        	String processed="N";
				        	if(countProcessed==7)
				             {
				        		 processed="Y";
				             }
		 		        	UpdateCloseDate_WeeklyData(flock,orgid,week,type,closedate,value3,processed,bdywgt);//continue;		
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
			        		BigDecimal bdywgt = (BigDecimal)v2.get(11);
			    	    	
			        		countProcessed++;
			        		int i = day.intValue();
			        		String value3=value.substring(0,3);
			        	//	if((i-1)%7==0){
			        	 String sql2="select max(week) from kfg_weeklydata where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
			 		     System.out.print(sql2);
			 		     int week1 = DB.getSQLValue(get_TrxName(), sql2);
			 		     BigDecimal week2=new BigDecimal(week1);
			 		        if(!week2.equals(week))
			 		        {
			 		        	saveInKFG_WeeklyData(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate,bdywgt);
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
			 		        	UpdateCloseDate_WeeklyData(flock,orgid,week,type,closedate,value3,processed,bdywgt);//continue;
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
		        		BigDecimal bdywgt = (BigDecimal)v3.get(11);
		    	    	
		        		countProcessed++;
		        		int i = day.intValue();
		        		String value3=value.substring(0,3);
		        	//	if((i-1)%7==0){
		        		 String sql2="select max(week) from kfg_weeklydata where flock ='"+flock+"' and ad_org_id ="+orgid+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		 		         System.out.print(sql2);
		 		         int week1 = DB.getSQLValue(get_TrxName(), sql2);
		 		         BigDecimal week2=new BigDecimal(week1);
		 		        if(!week2.equals(week))
		 				{
		 		        	saveInKFG_WeeklyData(flock,orgid,product,quantity,pdate,value,week,day,type,locator,closedate,bdywgt);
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
		 		        	
		 		        	UpdateCloseDate_WeeklyData(flock,orgid,week,type,closedate,value3,processed,bdywgt);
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
				//pstmt1.close (); 
	         
			}
		
		catch (Exception e) {
			// TODO: handle exception
		}
			}
			    rs.close ();
			    conn.close();
			    st.close();
				//pstmt.close (); 
			}
		catch(Exception e)
		{
			System.out.println("Record didn't save cause : " +e.getMessage());
		} 
		//if(count>0)
		
		return "Ok Created="+count;
		
    }
	
	
	
	private void saveInKFG_WeeklyData(String flock, Integer AD_Org_ID,
			Integer M_Product_ID, BigDecimal quantity, Timestamp StartDate, String value,
			BigDecimal week,BigDecimal day,String type,Integer locator,Timestamp closedate,BigDecimal bdywgt) {
		  
		X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(getCtx(),0,get_TrxName());
		   
		//X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(m_ctx,0,get_TrxName());
		
        weeklydata.setFlock(flock);
		weeklydata.setAD_Org_ID(AD_Org_ID);
		weeklydata.setM_Product_ID(M_Product_ID);
		weeklydata.setquantity(quantity);
		weeklydata.setStartDate(StartDate);
		weeklydata.setValue(value);
		weeklydata.setWeek(week);
		weeklydata.setDay(day);
		weeklydata.setType(type);
		weeklydata.setM_Locator_ID(locator); 
		weeklydata.setCloseDate(closedate); 
		weeklydata.setBdyWgt(bdywgt);
	    
	    if(!weeklydata.save())  // if does not save then
		{
			log.warning("Error saving in the kfg_data table");
		}
	  }
	
	
	
	private void UpdateCloseDate_WeeklyData(String flock,Integer ad_org_id, BigDecimal week,String type,Timestamp closedate,String value3,String processed, BigDecimal bdywgt) {
		  
		int KFG_WeeklyData_id=0;
		
		   
		//X_KFG_WeeklyData weeklydata = new X_KFG_WeeklyData(m_ctx,0,get_TrxName());
		
		String sql="select KFG_WeeklyData_id from KFG_WeeklyData where flock='"+flock+"' and ad_org_id="+ad_org_id+" and week="+week+" and type='"+type+"' and substr(value,1,3)='"+value3+"'";
		KFG_WeeklyData_id=DB.getSQLValue(get_TrxName(), sql); 
		X_KFG_WeeklyData weeklydata=new X_KFG_WeeklyData(getCtx(),KFG_WeeklyData_id,get_TrxName());
		//X_KFG_WeeklyData weeklydata=new X_KFG_WeeklyData(m_ctx,KFG_WeeklyData_id,get_TrxName());
		weeklydata.setCloseDate(closedate);
		weeklydata.setProcessed(processed);
		if(!bdywgt.equals(Env.ZERO)){
			weeklydata.setBdyWgt(bdywgt);
		}
		
	    if(!weeklydata.save())  // if does not save then
		{
			log.warning("Error saving in the kfg_data table");
		}
	  }
	
}