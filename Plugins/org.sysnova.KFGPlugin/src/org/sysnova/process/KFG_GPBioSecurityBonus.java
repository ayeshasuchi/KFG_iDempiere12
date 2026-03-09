/******************************************************************************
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
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
//import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.Level;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Biosecurity;
import java.util.Calendar;

/**
 *	
 *	
 *  @author Shyamal@Sysnova  26-09-11
 *  @version $Id: UpdateWarehouseData.java,v 1.0 2005/10/05 04:58:38 ogomezi Exp $
 *  Update on 29-01-14 : added new Job line 103: 'Messenger','Peon','Store Assistant','Assistant Cashier'
 *  update on 19-08-15: job='Assistant Store Keeper','Store Assistant','Assistant Foreman'='%Foreman%','Security Supervisor'
 *  
 */
public class KFG_GPBioSecurityBonus extends SvrProcess
{   
	String msg1=" Value Inserted";
	String msg2=" Value updated";
	int counter1=0;
	int counter2=0;
	private Timestamp date1;
	private Timestamp date2;
    private Timestamp indateLast;
  //  private Timestamp expectLast;
	private BigDecimal totalbonus=Env.ZERO;
	private String isprocessed="Y";
	private Timestamp currentDate=null;
	private Integer c_bpartner_id = 0;
	
	/// org parameter added on 19-01-2021 
		private int	m_AD_Org_ID= 0;  
		
	private Timestamp date1Original;
	
	private Timestamp date3;
    
	protected void prepare ()
	{
			ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("dd1")) 
				date1 = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2")) 
				date2 = (Timestamp)para[i].getParameter();
			else if (name.equals("AD_Org_ID"))
				m_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		 
	    }	//	prepare
		date1Original=date1;
		Calendar cal = Calendar.getInstance();
    	cal.setTime(date1);
    	cal.add(Calendar.MONTH, -3);
    	Timestamp dateTime = new Timestamp(cal.getTimeInMillis());
    	date1=dateTime;
    	
    	Calendar cal1 = Calendar.getInstance();
    	cal1.setTime(date2);
    	cal1.add(Calendar.MONTH, -3);
    	date3 = new Timestamp(cal1.getTimeInMillis());
    	
    	String sqldate3="select enddate from c_period where ad_client_id ="+Env.getAD_Client_ID(getCtx())+" and '"+date3+"'::date  between startdate and enddate";
    	date3= DB.getSQLValueTS(get_TrxName(), sqldate3);
    }

	@SuppressWarnings("unchecked")
	protected String doIt () throws Exception
	{   
		 String qryExtn="";
			if(m_AD_Org_ID>0)
			{
				qryExtn=" AND org.AD_Org_ID="+m_AD_Org_ID;
			}
			
		int count=0;
        TreeMap<Integer,ArrayList> map = new TreeMap<Integer,ArrayList>();
       // Hashtable<Integer,ArrayList> map = new Hashtable<Integer,ArrayList>();
        
        
        String sql =" select distinct p.hr_employee_id,p.c_bpartner_id,p.ad_org_id,p.hr_job_id,q.hr_gatepass_id,q.outdate,q.expdate,q.indate,p.joindate"+
        " from"+ 

        " (select distinct e.hr_employee_id,org.ad_org_id,job.hr_job_id,e.c_bpartner_id,e.startdate as joindate "+
        " from"+ 
              " hr_job job"+
              " join hr_employee e on(e.hr_job_id=job.hr_job_id)"+
              " join ad_org org on(org.ad_org_id=e.ad_org_id)"+
              " join ad_orginfo info on(org.ad_org_id=info.ad_org_id)"+
              " join ad_orgtype typ on(info.ad_orgtype_id=typ.ad_orgtype_id)"+
              " join hr_list l on(job.hr_list_id=l.hr_list_id)"+
        " where to_number('0'||l.value, '9999') <= 3 "+
             /// " and e.hr_employee_id=1001109"+  
              " and e.isactive='Y'"+
              " and e.Residence='In'"+
              " "+qryExtn+
              " and (typ.ad_orgtype_id=1000006)" +
              " and e.startdate<= '"+date2+"'"+
        " order by e.hr_employee_id) as p"+

        " left join"+

        " (select distinct pass.datedoc as outdate,pass.hr_gatepass_id,pass.datepromised as expdate,pass.datereceived as indate,pass.c_bpartner_id"+
        " from"+ 
              " hr_employee e"+
              " join ad_org org on(org.ad_org_id=e.ad_org_id)"+
              " join ad_orginfo info on(org.ad_org_id=info.ad_org_id)"+
              " join ad_orgtype typ on(info.ad_orgtype_id=typ.ad_orgtype_id)"+
              " join hr_gatepass pass on(pass.c_bpartner_id=e.c_bpartner_id)"+
        " where pass.datedoc between '"+date1+"' and '"+date2+"'"+
                 " and (typ.ad_orgtype_id=1000006)"+
                 " and e.isactive='Y'"+
                 " "+qryExtn+
           " ) as q on(p.c_bpartner_id=q.c_bpartner_id)"+

        " order by p.hr_employee_id,q.outdate";
	
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			ArrayList al=new ArrayList(); 
			while (rs.next ())
			{
				Integer hr_employee_id=rs.getInt("hr_employee_id");
				c_bpartner_id=rs.getInt("c_bpartner_id");
				Integer orgid=rs.getInt("ad_org_id");
				Integer hr_job_id=rs.getInt("hr_job_id");
				Integer hr_gatepass_id=rs.getInt("hr_gatepass_id");
				Timestamp outdate=rs.getTimestamp("outdate");
				Timestamp expdate=rs.getTimestamp("expdate");
				Timestamp indate=rs.getTimestamp("indate");
				Timestamp joindate=rs.getTimestamp("joindate");
				
				Date dd1=rs.getDate("expdate");
				Date dd2=rs.getDate("indate");
				
	        	 if(map.containsKey(hr_employee_id))
	        	   {
	        		 al=map.get(hr_employee_id);
	        	   }
	        	 else
	        	   {
	        		 al=new ArrayList(); 
	        	    
	        	   }
	        	 Vector v=new Vector();
	        	 
	        	 v.add(hr_employee_id);
	        	 v.add(c_bpartner_id);
	        	 v.add(orgid);
	        	 v.add(hr_job_id);
	        	 v.add(hr_gatepass_id);
	        	 v.add(outdate);
	        	 v.add(expdate);
	        	 v.add(indate);
	        	 v.add(dd1);
	        	 v.add(dd2);
                 v.add(joindate);	        	
	        	 al.add(v);
	           map.put(hr_employee_id, al);
	         count++;
	         System.out.println("map::"+count);
	         
			}
			///System.out.println("map::"+map);
			
			 Iterator iter = map.entrySet().iterator(); 
             
		      
			 
			 while (iter.hasNext()) 
		        {
		       	  boolean isGatePass = false;
		          Map.Entry entry = (Map.Entry)iter.next();
		          Integer employee_id= (Integer)entry.getKey();
		          
		          ArrayList list =(ArrayList)entry.getValue();
		          
		          Cal: 
		          if(list!=null && list.size()>0)
		          {
		        	  Timestamp startdate=date1;
		        	  Timestamp enddate=date2;
		        	  Timestamp joindate=null;
		        	  for(int j=0;j<list.size();j++)
		        	  {
		        		  Vector vj=(Vector)list.get(j);
		        		  joindate=(Timestamp)vj.get(10);
		        		  break;
		        	  }
		        	  if(joindate.compareTo(date1)==1)
		        	  {
		        		  startdate=joindate;
		        	  }
		        		  
		        		Integer hr_employee_id = null;
		        		Integer orgid = null;
		        		Integer hr_job_id = null;
		        		Timestamp outdate=null;
		        		Timestamp indate=null;
		        		Date dd1=null;
		        		Date dd2=null;
		        	  for(int i=0;i<list.size();i++) 
		        	  {
		        		  Vector v=(Vector)list.get(i); 
		        			
		        		    hr_employee_id=(Integer)v.get(0);
			        		c_bpartner_id=(Integer)v.get(1);
			        		orgid=(Integer)v.get(2);
			        		hr_job_id=(Integer)v.get(3);
			        		Integer hr_gatepass_id=(Integer)v.get(4);
			        	    if(hr_gatepass_id==null || hr_gatepass_id==0)
			        	      continue;
			        	    isGatePass = true; 
			        		outdate=(Timestamp)v.get(5);
			        		Timestamp expdate=(Timestamp)v.get(6);
							indate=(Timestamp)v.get(7);
							dd1=(Date)v.get(8);
							dd2=(Date)v.get(9);
							
							 /**
	                          * when gate pass is between two period calculation start from here 
							  */
							noBackCal:
							if(date1.compareTo(outdate)==1)
					          {
					            Calendar cal = Calendar.getInstance();
					        	cal.setTime(outdate);
					        	int day = cal.get(Calendar.DATE);
					        	int month = cal.get(Calendar.MONTH) + 1;
					        	int year = cal.get(Calendar.YEAR);
					        	startdate=  BackPeriodStartdate(month,year);
					        	
					        	/**
					        	 * Query to check wheater Back calculation is required or not, when gate pass is between two period 	    
					        	 */
					        	String qry="select processed from hr_biosecurity where hr_employee_id="+hr_employee_id+" and startdate='"+startdate+"'";  
					        	System.out.print(qry);
					        	PreparedStatement pstmt2 = null;
					        	String process="";
					        	try
				    		      {
					        	   pstmt2 = DB.prepareStatement (qry, get_TrxName());
				    			   ResultSet rs2 = pstmt2.executeQuery();
				    			   while (rs2.next ())
				    			       {
				    				     process=rs2.getString("processed");
				    				   }
				    		      }
				    			catch (Exception e) {
									// TODO: handle exception
								  }
				    			 if(process.equals("Y") || process.equals(""))
		                          {
		                        	startdate=date1;
		                          // long absent1 =(indate.getTime()+ 86400000) ;
								  // Timestamp a=new Timestamp(absent1);
								  // startdate=a;
								  // indateLast=a;
								   break noBackCal;
								  }
		                        else
		                          {
		                           FromBackBonus(startdate,date2,hr_employee_id);  //This method will call when previous period is not processed
		                          }
		                      break Cal;
					        }						
							
							if(indate==null)  break;
							//if(indate==null)  continue;
							indateLast= indate;
							if(dd2.compareTo(dd1)==1)
							{
								long absent1 =(indate.getTime()+ 86400000) ;
								Timestamp a=new Timestamp(absent1);
								 startdate=a;
								 indateLast=a;
								 continue;
							} 
							else
							{
							    totalbonus =totalbonus.add(bonusCalculation(outdate,startdate));
							    System.out.println(totalbonus);
								long absent1 =(indate.getTime()+ 86400000) ;
								Timestamp a=new Timestamp(absent1);
								startdate=a;
								indateLast=a;
								System.out.print(startdate);
							}
							
						  } // End of For Loop
		        	  
		        	  if(isGatePass && indate==null)
		        	    { //gate pass but no indate
		        		 totalbonus=Env.ZERO;
		        		 isprocessed="N";
		        	    }
		        	  else if(isGatePass && indate!=null){
		        		 isprocessed="Y";
		        		 totalbonus =totalbonus.add(bonusCalculation(date2,indateLast));
		        		 System.out.println(totalbonus);
		        	     }
		        	  else
		        		  { // No Gate pass
		        		  
		        		 if(currentOutStatus(c_bpartner_id))
		        		 {
		        			 GeteBonus(c_bpartner_id,startdate);
		        		 }
		        		  else
		        		  {
		        	      isprocessed="Y";
		        	      totalbonus = bonusCalculation(date2,startdate);
		        		  }
		        	     }	        
		        	     // Save data
		        	  if(!updateOrInsert(date1,date2,hr_employee_id)){
		        	     saveInBioSecurity(hr_employee_id,orgid,hr_job_id,date1,date2,totalbonus,isprocessed);
		        	     totalbonus = Env.ZERO;
		        	     counter1++;
		        	     }
		        	     // Update data
		        	  else if(updateOrInsert(date1,date2,hr_employee_id)){
		        		  updateInBioSecurity(hr_employee_id,orgid,hr_job_id,date1,date2,totalbonus,isprocessed);
			        	  totalbonus = Env.ZERO;
			        	  counter2++;
			        	  }
		             }
		    	    	
		          }
		         
		        rs.close ();
			    pstmt.close ();
		}
	  
		catch(Exception e)
		{
			System.out.println("Record didn't save cause : " +e.getMessage());
		} 
		
		return "Ok"+msg1+"="+counter1+"<br><br> and "+msg2+"="+counter2 ;
	
  }
	
	public BigDecimal bonusCalculation(Timestamp end,Timestamp start)
	 {
		///long duration=((end.getTime()-start.getTime())/ 86400000)+1 ;
		///System.out.println(duration);
		long duration3=((end.getTime()-start.getTime()) / 86400000)+1;
		
		long w=end.getTime();
		long q=start.getTime();
		BigDecimal duration1=new BigDecimal(end.getTime()-start.getTime()).divide(new BigDecimal(86400000), RoundingMode.DOWN).add(Env.ONE);
		int duration=duration1.intValue();
		System.out.println(duration);
		
		BigDecimal bonus=Env.ZERO;  
		if(duration>=30 && duration<36)
		{
			bonus=new BigDecimal(700);
		}
		else if(duration>=36 && duration<42)
		{
			bonus=new BigDecimal(850);
		}
		else if(duration>=42 && duration<48)
		{
			bonus=new BigDecimal(1000);
		}
		else if(duration>=48 && duration<54)
		{
			bonus=new BigDecimal(1150);
		}
		else if(duration>=54 && duration<60)
		{
			bonus=new BigDecimal(1300);
		}
		else if(duration>=60 && duration<66)
		{
			bonus=new BigDecimal(1600);
		}
		else if(duration>=66 && duration<72)
		{
			bonus=new BigDecimal(1750);
		}
		else if(duration>=72 && duration<78)
		{
			bonus=new BigDecimal(1900);
		}
		else if(duration>=78 && duration<84)
		{
			bonus=new BigDecimal(2050);
		}
		else if(duration>=84 && duration<90)
		{
			bonus=new BigDecimal(2200);
		}
		/*else if(duration>=90)
		{
			bonus=new BigDecimal(2350);
		}*/
		///
		else if(duration>=90 && duration<120)
		{
			bonus=new BigDecimal(2350);
		}
		else if(duration>=120 && duration<150)
		{
			bonus=new BigDecimal(3550);
		}
		else if(duration>=150 && duration<180)
		{
			bonus=new BigDecimal(5050);
		}
		else if(duration>=180)
		{
			bonus=new BigDecimal(7050);
		}
		///
		
	  return bonus;
	 }




private void saveInBioSecurity(Integer HR_Employee_ID, Integer AD_Org_ID,
		Integer HR_Job_ID, Timestamp StartDate, Timestamp EndDate, BigDecimal totalbonus, String isprocessed) {
	  
	///BigDecimal previousAmt=PreviousAmtToDeduct(StartDate, HR_Employee_ID);
	BigDecimal previousAmt=previousPeriodValue(HR_Employee_ID);
	totalbonus=totalbonus.subtract(previousAmt);
	if(totalbonus.compareTo(Env.ZERO)<=0) totalbonus=Env.ZERO;
	
	X_HR_Biosecurity bio=new X_HR_Biosecurity(getCtx(),0,get_TrxName());
    bio.setHR_Employee_ID (HR_Employee_ID);
	bio.setAD_Org_ID(AD_Org_ID);
	bio.setHR_Job_ID(HR_Job_ID);
	///bio.setStartDate(date1);
	bio.setStartDate(date1Original);
    bio.setCloseDate(date2);
    bio.setTotalAmt(totalbonus);
    bio.setProcessed(isprocessed);
    
    if(!bio.save())  // if does not save then
	{
		log.warning("Error saving in the Biosecurity table");
	}
  }
	


private void updateInBioSecurity(Integer HR_Employee_ID, Integer AD_Org_ID,
		Integer HR_Job_ID, Timestamp StartDate, Timestamp EndDate, BigDecimal totalbonus,String isprocessed) {
	int HR_Biosecurity_ID=0;
	
	//X_HR_Biosecurity bio1=new X_HR_Biosecurity(getCtx(),HR_Employee_ID,get_TrxName());
	//bio1.setStartDate(date1);
	
	///BigDecimal previousAmt=PreviousAmtToDeduct(StartDate, HR_Employee_ID);
	BigDecimal previousAmt=previousPeriodValue(HR_Employee_ID);
	totalbonus=totalbonus.subtract(previousAmt);
	if(totalbonus.compareTo(Env.ZERO)<=0) totalbonus=Env.ZERO;
   
	///String sql="select hr_biosecurity_id from hr_biosecurity where startdate='"+date1+"' and closedate='"+EndDate+"' and hr_employee_id="+HR_Employee_ID+"";

	String sql="select hr_biosecurity_id from hr_biosecurity where closedate='"+EndDate+"' and hr_employee_id="+HR_Employee_ID+"";

	HR_Biosecurity_ID=DB.getSQLValue(get_TrxName(), sql);
    X_HR_Biosecurity bio=new X_HR_Biosecurity(getCtx(),HR_Biosecurity_ID,get_TrxName());
    bio.setHR_Employee_ID (HR_Employee_ID);
	bio.setAD_Org_ID(AD_Org_ID);
	bio.setHR_Job_ID(HR_Job_ID);
	///bio.setStartDate(date1);
	bio.setStartDate(date1Original);
    bio.setCloseDate(date2);
    bio.setProcessed(isprocessed);
    bio.setTotalAmt(totalbonus);
    
    if(!bio.save())  // if does not save then
	{
		log.warning("Error saving in the Biosecurity table");
	}
   }

private boolean updateOrInsert(Timestamp d1,Timestamp d2,int hr_employee) 
   {
	//X_HR_Biosecurity bio=new X_HR_Biosecurity(getCtx(),hr_employee,get_TrxName());
	//bio.setStartDate(date1);
	
  /// String sql="select *  from hr_biosecurity where startdate='"+date1+"' and closedate='"+d2+"' and hr_employee_id="+hr_employee+"";
	String sql="select *  from hr_biosecurity where closedate='"+d2+"' and hr_employee_id="+hr_employee+"";

	int count = DB.getSQLValue(get_TrxName(), sql);
	if(count > 0)
		return true;
	else
		return false;
   }

private BigDecimal PreviousAmtToDeduct(Timestamp d1 ,int hr_employee_id)
{
	BigDecimal prevousAmt=Env.ZERO;
	String sql="select coalesce(totalamt,0) as totalamt  from hr_biosecurity where startdate='"+d1+"' and hr_employee_id="+hr_employee_id+"";
	
	prevousAmt=DB.getSQLValueBD(get_TrxName(), sql);
	if(prevousAmt==null) prevousAmt=Env.ZERO;
	return prevousAmt;
}

/**
 * This method used to calculate when getpass entry is in 2 peroid and previous period is not processed
 * @param month
 * @param year
 * @return
 * @throws ParseException
 */

private Timestamp BackPeriodStartdate(Integer month,Integer year) throws ParseException{
 String startdate=null;	
 Timestamp date1=null;
 int Month=month;
 int Year=year;
 switch(Month)
	{
       case 1: case 2:
       {
    	   startdate=Year+"-01-01";
    	   SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
    	   Calendar c = Calendar.getInstance();
    	   c.setTime(df.parse(startdate));
    	   date1 = new Timestamp(c.getTimeInMillis());
    	   break;
       }
       case 3: case 4:
       {
    	   startdate=Year+"-03-01";
    	   SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
    	   Calendar c = Calendar.getInstance();
    	   c.setTime(df.parse(startdate));
    	   date1 = new Timestamp(c.getTimeInMillis());
    	   break;
       }
       case 5: case 6:
       {
    	   startdate=Year+"-05-01";
    	   SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
    	   Calendar c = Calendar.getInstance();
    	   c.setTime(df.parse(startdate));
    	   date1 = new Timestamp(c.getTimeInMillis());
    	   break;
       }
       case 7: case 8:
       {
    	   startdate=Year+"-07-01";
    	   SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
    	   Calendar c = Calendar.getInstance();
    	   c.setTime(df.parse(startdate));
    	   date1 = new Timestamp(c.getTimeInMillis());
    	   break;
       }
       case 9: case 10:
       {
    	   startdate=Year+"-09-01";
    	   SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
    	   Calendar c = Calendar.getInstance();
    	   c.setTime(df.parse(startdate));
    	   date1 = new Timestamp(c.getTimeInMillis());
    	   break;
       }
       case 11: case 12:
       {
    	   startdate=Year+"-11-01";
    	   SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
    	   Calendar c = Calendar.getInstance();
    	   c.setTime(df.parse(startdate));
    	   date1 = new Timestamp(c.getTimeInMillis());
    	   break;
       }
       
	 }
 return date1;
   }




private String FromBackBonus(Timestamp date1,Timestamp date2,Integer hr_employee_id)
{
	int count=0;
    TreeMap<Integer,ArrayList> map = new TreeMap<Integer,ArrayList>();
    
    
    String sql =" select distinct p.hr_employee_id,p.c_bpartner_id,p.ad_org_id,p.hr_job_id,q.hr_gatepass_id,q.outdate,q.expdate,q.indate,p.joindate"+
    " from"+ 

    " (select distinct e.hr_employee_id,org.ad_org_id,job.hr_job_id,e.c_bpartner_id,e.startdate as joindate"+
    " from"+ 
          " hr_job job"+
          " join hr_employee e on(e.hr_job_id=job.hr_job_id)"+
          " join ad_org org on(org.ad_org_id=e.ad_org_id)"+
          " join ad_orginfo info on(org.ad_org_id=info.ad_org_id)"+
          " join ad_orgtype typ on(info.ad_orgtype_id=typ.ad_orgtype_id)"+
          " join hr_list l on(job.hr_list_id=l.hr_list_id)"+
    " where to_number('0'||l.value, '9999') <= 3 "+
          " and e.hr_employee_id="+hr_employee_id+""+  
          " and e.isactive='Y'"+
          " and e.Residence='In'"+
          " and (typ.ad_orgtype_id=1000006)" +
    " order by e.hr_employee_id) as p"+

    " left join"+

    " (select distinct pass.datedoc as outdate,pass.hr_gatepass_id,pass.datepromised as expdate,pass.datereceived as indate,pass.c_bpartner_id"+
    " from"+ 
          " hr_employee e"+
          " join ad_org org on(org.ad_org_id=e.ad_org_id)"+
          " join ad_orginfo info on(org.ad_org_id=info.ad_org_id)"+
          " join ad_orgtype typ on(info.ad_orgtype_id=typ.ad_orgtype_id)"+
          " join hr_gatepass pass on(pass.c_bpartner_id=e.c_bpartner_id)"+
    " where pass.datedoc between '"+date1+"' and '"+date2+"'"+
             " and (typ.ad_orgtype_id=1000006)"+
             " and e.isactive='Y'"+
             " and e.Residence='In'"+
       " ) as q on(p.c_bpartner_id=q.c_bpartner_id)"+

    " order by p.hr_employee_id,q.outdate"; 

	PreparedStatement pstmt = null;
	try
	{
		pstmt = DB.prepareStatement (sql, get_TrxName());
		ResultSet rs = pstmt.executeQuery();
		ArrayList al=new ArrayList(); 
		while (rs.next ())
		{
			//Integer hr_employee_id=hr_employee_id; //rs.getInt("hr_employee_id");
			Integer c_bpartner_id=rs.getInt("c_bpartner_id");
			Integer orgid=rs.getInt("ad_org_id");
			Integer hr_job_id=rs.getInt("hr_job_id");
			Integer hr_gatepass_id=rs.getInt("hr_gatepass_id");
			Timestamp outdate=rs.getTimestamp("outdate");
			Timestamp expdate=rs.getTimestamp("expdate");
			Timestamp indate=rs.getTimestamp("indate");
			Timestamp joindate=rs.getTimestamp("joindate");
			Date dd1=rs.getDate("expdate");
			Date dd2=rs.getDate("indate");
			
        	 if(map.containsKey(hr_employee_id))
        	   {
        		 al=map.get(hr_employee_id);
        	   }
        	 else
        	   {
        		 al=new ArrayList(); 
        	    
        	   }
        	 Vector v=new Vector();
        	 
        	 v.add(hr_employee_id);
        	 v.add(c_bpartner_id);
        	 v.add(orgid);
        	 v.add(hr_job_id);
        	 v.add(hr_gatepass_id);
        	 v.add(outdate);
        	 v.add(expdate);
        	 v.add(indate);
        	 v.add(dd1);
        	 v.add(dd2);
        	 v.add(joindate);
        	 al.add(v);
           map.put(hr_employee_id, al);
         count++;
         System.out.println("map::"+count);
         
		}
		///System.out.println("map::"+map);
		
		 Iterator iter = map.entrySet().iterator(); 
         
	       	while (iter.hasNext()) 
	        {
	       	  boolean isGatePass = false;
	          Map.Entry entry = (Map.Entry)iter.next();
	          Integer employee_id= (Integer)entry.getKey();
	          
	          ArrayList list =(ArrayList)entry.getValue();
	          if(list!=null && list.size()>0)
	          {
	        	  Timestamp startdate=date1;
	        	  Timestamp enddate=date2;
	        	  Timestamp joindate=null;
	        	  for(int j=0;j<list.size();j++)
	        	  {
	        		  Vector vj=(Vector)list.get(j);
	        		  joindate=(Timestamp)vj.get(10);
	        	  }
	        	  if(joindate.compareTo(date1)==1)
	        	  {
	        		  startdate=joindate;
	        	  }
	        		//Integer hr_employee_id = null;
	        		Integer orgid = null;
	        		Integer hr_job_id = null;
	        		Timestamp indate=null;
	        		Date dd1=null;
	        		Date dd2=null;
	        	  for(int i=0;i<list.size();i++) 
	        	  {
	        		  Vector v=(Vector)list.get(i); 
	        			
	        		    hr_employee_id=(Integer)v.get(0);
		        		Integer c_bpartner_id=(Integer)v.get(1);
		        		orgid=(Integer)v.get(2);
		        		hr_job_id=(Integer)v.get(3);
		        		Integer hr_gatepass_id=(Integer)v.get(4);
		        	    if(hr_gatepass_id==null || hr_gatepass_id==0)
		        	      continue;
		        	    isGatePass = true; 
		        		Timestamp outdate=(Timestamp)v.get(5);
		        		
						Timestamp expdate=(Timestamp)v.get(6);
						indate=(Timestamp)v.get(7);
						dd1=(Date)v.get(8);
						dd2=(Date)v.get(9);
						
					//testBlock  Recuesive for previous period
						noBackCal:
						if(date1.compareTo(outdate)==1)
				          {
				            Calendar cal = Calendar.getInstance();
				        	cal.setTime(outdate);
				        	int day = cal.get(Calendar.DATE);
				        	int month = cal.get(Calendar.MONTH) + 1;
				        	int year = cal.get(Calendar.YEAR);
				        	startdate=  BackPeriodStartdate(month,year);
				        	
				        	/**
				        	 * Query to check wheater Back calculation is required or not, when gate pass is between two period 	    
				        	 */
				        	String qry="select processed from hr_biosecurity where hr_employee_id="+hr_employee_id+" and startdate='"+startdate+"'";  
				        	System.out.print(qry);
				        	PreparedStatement pstmt2 = null;
				        	String process=null;
				        	try
			    		      {
				        	   pstmt2 = DB.prepareStatement (qry, get_TrxName());
			    			   ResultSet rs2 = pstmt2.executeQuery();
			    			   while (rs2.next ())
			    			       {
			    				     process=rs2.getString("processed");
			    				   }
			    		      }
			    			catch (Exception e) {
								// TODO: handle exception
							  }
			    			if(process.equals("Y") || process.equals(""))
	                          {
	                        	startdate=date1;
	                          // long absent1 =(indate.getTime()+ 86400000) ;
							  // Timestamp a=new Timestamp(absent1);
							  // startdate=a;
							  // indateLast=a;
							   break noBackCal;
							  }
	                        else
	                          {
	                           ///FromBackBonus(startdate,date2,hr_employee_id);  //This method will call when previous period is not processed
	                          }
	                     
				        } 			
						
					//end testBlock	
						
						
						
						if(indate==null)  break;
						
						indateLast= indate;
						if(dd2.compareTo(dd1)==1)
						{
							long absent1 =(indate.getTime()+ 86400000) ;
							Timestamp a=new Timestamp(absent1);
							 startdate=a;
							 indateLast=a;
							continue;
						} 
						else
						{
						    totalbonus =totalbonus.add(bonusCalculation(outdate,startdate));
						    System.out.println(totalbonus);
							long absent1 =(indate.getTime()+ 86400000) ;
							Timestamp a=new Timestamp(absent1);
							startdate=a;
							indateLast=a;
							System.out.print(startdate);
						}
						
						
				
					
					  } // End of For Loop
	        	  
	        	  if(isGatePass && indate==null)
	        	  {
	        		  totalbonus=Env.ZERO;
	        		  isprocessed="N";
	        	  }
	        	  else if(isGatePass && indate!=null){
	        		  isprocessed="Y";
	        		 totalbonus =totalbonus.add(bonusCalculation(date2,indateLast));
	        		 System.out.println(totalbonus);
	        	     }
	        	     else{ // No Gate pass
	        	       isprocessed="Y";
	        	       totalbonus = bonusCalculation(date2,date1);
	        	     }	        
	        	     
	        	  if(!updateOrInsert(date1,date2,hr_employee_id)){
	        	     saveInBioSecurity(hr_employee_id,orgid,hr_job_id,date1,date2,totalbonus,isprocessed);
	        	     totalbonus = Env.ZERO;
	        	     counter1++;
	        	  }
	        	  
	        	  else if(updateOrInsert(date1,date2,hr_employee_id)){ 
	        		  
	        		  updateInBioSecurity(hr_employee_id,orgid,hr_job_id,date1,date2,totalbonus,isprocessed);
		        	  totalbonus = Env.ZERO;
		        	  counter2++;
		        	 }
	            }    
	    	    	
	          }
	         
	        rs.close ();
		    pstmt.close ();
	}
  
	catch(Exception e)
	{
		System.out.println("Record didn't save cause : " +e.getMessage());
	} 
	
	return "Ok"+msg1+"="+counter1+"<br><br> and "+msg2+"="+counter2 ;

 }



private void GeteBonus(Integer c_bpartner_id,Timestamp startdate) throws ParseException{
	
	  Timestamp outdate1=null;
	  Timestamp expdate1=null;
	  Timestamp indate1=null;
	  Date dd3=null;
	  Date dd4=null;
	 // currentDate=currentTime();
	  long  fixtime=date2.getTime()+1036800000;
	  Timestamp fixedDate = new Timestamp(fixtime);
     System.out.print(date2+"and"+ fixedDate);
     String sql1="select datedoc,datepromised,datereceived from hr_gatepass where datedoc between '"+date2+"' and '"+fixedDate+"' and C_BPartner_ID="+c_bpartner_id+" "+
                " and datedoc=(select min(datedoc) from hr_gatepass where C_BPartner_ID="+c_bpartner_id+" and datedoc between '"+date2+"' and '"+fixedDate+"') order by datedoc";
     PreparedStatement pstmt3 = null;
   	try
	      {
   	   pstmt3 = DB.prepareStatement (sql1, get_TrxName());
		   ResultSet rs3 = pstmt3.executeQuery();
		  
		   while (rs3.next ())
		       {
			   outdate1=rs3.getTimestamp("datedoc");
			   expdate1=rs3.getTimestamp("datepromised");
			   indate1=rs3.getTimestamp("datereceived");
			   dd3=rs3.getDate("datepromised");
			   dd4=rs3.getDate("datereceived");
		       
	
	  if(outdate1!=null)
	  {
	      if(indate1==null)
	      {
	    	  totalbonus=Env.ZERO;
	    	  isprocessed="N";
	    	  break ;    	
	      }
	      else if(indate1!=null && dd4.compareTo(dd3)==1)
	      {
	    	  totalbonus=Env.ZERO;
	    	  isprocessed="Y";
	    	  break ;
	      }
	     else
	      {
	      isprocessed="Y";
   	      totalbonus = bonusCalculation(date2,startdate);
	      }
	  }
    }
	
  }

    catch (Exception e) {
			// TODO: handle exception
    }
  }	
	
private boolean currentOutStatus(Integer c_bpartner_id) throws ParseException
  {  
	 long  fixtime=date2.getTime()+1036800000;
	 Timestamp fixedDate = new Timestamp(fixtime);
	 String sql2="select count(datedoc) from hr_gatepass where datedoc between '"+date2+"' and '"+fixedDate+"' and C_BPartner_ID="+c_bpartner_id+" "+
    " and datedoc=(select min(datedoc) from hr_gatepass where C_BPartner_ID="+c_bpartner_id+" and datedoc between '"+date2+"' and '"+fixedDate+"') ";
	
	 int count = DB.getSQLValue(get_TrxName(), sql2);
		if(count > 0)
			return true;
		else
			return false;
	
  }

public BigDecimal previousPeriodValue(int employeeid)
{

    String qryExtn="";

    BigDecimal totalbonus1=Env.ZERO;
	int count=0;
    TreeMap<Integer,ArrayList> map1 = new TreeMap<Integer,ArrayList>();
   // Hashtable<Integer,ArrayList> map = new Hashtable<Integer,ArrayList>();
    
    String sql =" select distinct p.hr_employee_id,p.c_bpartner_id,p.ad_org_id,p.hr_job_id,q.hr_gatepass_id,q.outdate,q.expdate,q.indate,p.joindate"+
            " from"+ 

            " (select distinct e.hr_employee_id,org.ad_org_id,job.hr_job_id,e.c_bpartner_id,e.startdate as joindate "+
            " from"+ 
                  " hr_job job"+
                  " join hr_employee e on(e.hr_job_id=job.hr_job_id)"+
                  " join ad_org org on(org.ad_org_id=e.ad_org_id)"+
                  " join ad_orginfo info on(org.ad_org_id=info.ad_org_id)"+
                  " join ad_orgtype typ on(info.ad_orgtype_id=typ.ad_orgtype_id)"+
                  " join hr_list l on(job.hr_list_id=l.hr_list_id)"+
            " where to_number('0'||l.value, '9999') <= 3 "+
            	" and e.hr_employee_id="+employeeid+""+
                 // " and e.hr_employee_id=1017883"+  
                  " and e.isactive='Y'"+
                  " and e.Residence='In'"+
                  " "+qryExtn+
                  " and (typ.ad_orgtype_id=1000006)" +
                  " and e.startdate<= '"+date3+"'"+
            " order by e.hr_employee_id) as p"+

            " left join"+

            " (select distinct pass.datedoc as outdate,pass.hr_gatepass_id,pass.datepromised as expdate,pass.datereceived as indate,pass.c_bpartner_id"+
            " from"+ 
                  " hr_employee e"+
                  " join ad_org org on(org.ad_org_id=e.ad_org_id)"+
                  " join ad_orginfo info on(org.ad_org_id=info.ad_org_id)"+
                  " join ad_orgtype typ on(info.ad_orgtype_id=typ.ad_orgtype_id)"+
                  " join hr_gatepass pass on(pass.c_bpartner_id=e.c_bpartner_id)"+
            " where pass.datedoc between '"+date1+"' and '"+date3+"'"+
                     " and (typ.ad_orgtype_id=1000006)"+
                     " and e.isactive='Y'"+
                     " "+qryExtn+
               " ) as q on(p.c_bpartner_id=q.c_bpartner_id)"+

            " order by p.hr_employee_id,q.outdate";

	PreparedStatement pstmt = null;
	try
	{
		pstmt = DB.prepareStatement (sql, get_TrxName());
		ResultSet rs = pstmt.executeQuery();
		ArrayList al=new ArrayList(); 
		while (rs.next ())
		{
			Integer hr_employee_id=rs.getInt("hr_employee_id");
			c_bpartner_id=rs.getInt("c_bpartner_id");
			Integer orgid=rs.getInt("ad_org_id");
			Integer hr_job_id=rs.getInt("hr_job_id");
			Integer hr_gatepass_id=rs.getInt("hr_gatepass_id");
			Timestamp outdate=rs.getTimestamp("outdate");
			Timestamp expdate=rs.getTimestamp("expdate");
			Timestamp indate=rs.getTimestamp("indate");
			Timestamp joindate=rs.getTimestamp("joindate");
			Date dd1=rs.getDate("expdate");
			Date dd2=rs.getDate("indate");
			
        	 if(map1.containsKey(hr_employee_id))
        	   {
        		 al=map1.get(hr_employee_id);
        	   }
        	 else
        	   {
        		 al=new ArrayList(); 
        	    
        	   }
        	 Vector v=new Vector();
        	 
        	 v.add(hr_employee_id);
        	 v.add(c_bpartner_id);
        	 v.add(orgid);
        	 v.add(hr_job_id);
        	 v.add(hr_gatepass_id);
        	 v.add(outdate);
        	 v.add(expdate);
        	 v.add(indate);
        	 v.add(dd1);
        	 v.add(dd2);
             v.add(joindate);	        	
        	 al.add(v);
           map1.put(hr_employee_id, al);
         count++;
         System.out.println("map::"+count);
         
		}
		System.out.println("map::"+map1);
		
		 Iterator iter = map1.entrySet().iterator(); 
         
	      
		 
		 while (iter.hasNext())
	        {
	       	  boolean isGatePass = false;
	          Map.Entry entry = (Map.Entry)iter.next();
	          Integer employee_id= (Integer)entry.getKey();
	          
	          ArrayList list =(ArrayList)entry.getValue();
	          
	          Cal: 
	          if(list!=null && list.size()>0)
	          {
	        	  Timestamp startdate=date1;
	        	  Timestamp enddate=date3;
	        	  Timestamp joindate=null;
	        	  for(int j=0;j<list.size();j++)
	        	  {
	        		  Vector vj=(Vector)list.get(j);
	        		  joindate=(Timestamp)vj.get(10);
	        		  break;
	        	  }
	        	  if(joindate.compareTo(date1)==1)
	        	  {
	        		  startdate=joindate;
	        	  }
	        		  
	        		Integer hr_employee_id = null;
	        		Integer orgid = null;
	        		Integer hr_job_id = null;
	        		Timestamp outdate=null;
	        		Timestamp indate=null;
	        		Date dd1=null;
	        		Date dd2=null;
	        	  for(int i=0;i<list.size();i++)
	        	  {
	        		  Vector v=(Vector)list.get(i); 
	        			
	        		    hr_employee_id=(Integer)v.get(0);
		        		c_bpartner_id=(Integer)v.get(1);
		        		orgid=(Integer)v.get(2);
		        		hr_job_id=(Integer)v.get(3);
		        		Integer hr_gatepass_id=(Integer)v.get(4);
		        	    if(hr_gatepass_id==null || hr_gatepass_id==0)
		        	      continue;
		        	    isGatePass = true; 
		        		outdate=(Timestamp)v.get(5);
		        		Timestamp expdate=(Timestamp)v.get(6);
						indate=(Timestamp)v.get(7);
						dd1=(Date)v.get(8);
						dd2=(Date)v.get(9);
						
						 /**
                          * when gate pass is between two period calculation start from here 
						  */
						noBackCal:
						if(date1.compareTo(outdate)==1)
				          {
				            Calendar cal = Calendar.getInstance();
				        	cal.setTime(outdate);
				        	int day = cal.get(Calendar.DATE);
				        	int month = cal.get(Calendar.MONTH) + 1;
				        	int year = cal.get(Calendar.YEAR);
				        	startdate=  BackPeriodStartdate(month,year);
				        	
				        	/**
				        	 * Query to check whether Back calculation is required or not, when gate pass is between two period 	    
				        	 */
				        	String qry="select processed from hr_biosecurity where hr_employee_id="+hr_employee_id+" and startdate='"+startdate+"'";  
				        	System.out.print(qry);
				        	PreparedStatement pstmt2 = null;
				        	String process="";
				        	try
			    		      {
				        	   pstmt2 = DB.prepareStatement (qry, get_TrxName());
			    			   ResultSet rs2 = pstmt2.executeQuery();
			    			   while (rs2.next ())
			    			       {
			    				     process=rs2.getString("processed");
			    				   }
			    		      }
			    			catch (Exception e) {
								// TODO: handle exception
							  }
	                        if(process.equals("Y") || process.equals(""))
	                          {
	                        	startdate=date1;
	                          // long absent1 =(indate.getTime()+ 86400000) ;
							  // Timestamp a=new Timestamp(absent1);
							  // startdate=a;
							  // indateLast=a;
							   break noBackCal;
							  }
	                        else
	                          {
	                           ///FromBackBonus(startdate,date3,hr_employee_id);  //This method will call when previous period is not processed
	                          }
	                      break Cal;
				        }						
						
						if(indate==null)  break;
						//if(indate==null)  continue;
						indateLast= indate;
						if(dd2.compareTo(dd1)==1)
						{
							long absent1 =(indate.getTime()+ 86400000) ;
							Timestamp a=new Timestamp(absent1);
							 startdate=a;
							 indateLast=a;
							 continue;
						} 
						else
						{
						    totalbonus1 =totalbonus1.add(bonusCalculation(outdate,startdate));
						    System.out.println(totalbonus1);
							long absent1 =(indate.getTime()+ 86400000) ;
							Timestamp a=new Timestamp(absent1);
							startdate=a;
							indateLast=a;
							System.out.print(startdate);
						}
						
					  } // End of For Loop
	        	  
	        	  if(isGatePass && indate==null)
	        	    { //gate pass but no indate
	        		 totalbonus1=Env.ZERO;
	        		 isprocessed="N";
	        	    }
	        	  else if(isGatePass && indate!=null){
	        		 isprocessed="Y";
	        		 totalbonus1 =totalbonus1.add(bonusCalculation(date3,indateLast));
	        		 System.out.println(totalbonus1);
	        	     }
	        	  else
	        		  { // No Gate pass
	        		  
	        		/* if(currentOutStatus(c_bpartner_id))
	        		 {
	        			 GeteBonus(c_bpartner_id,startdate);
	        		 }
	        		  else
	        		  {
	        	      isprocessed="Y";
	        	      totalbonus1 = bonusCalculation(date3,startdate);
	        		  }*/
	        	      totalbonus1 = bonusCalculation(date3,startdate);
	        	     }	        
	        	     // Save data
	        	/*  if(!updateOrInsert(date1,date3,hr_employee_id)){
	        	     saveInBioSecurity(hr_employee_id,orgid,hr_job_id,date1,date3,totalbonus,isprocessed);
	        	     totalbonus = Env.ZERO;
	        	     counter1++;
	        	     }
	        	     // Update data
	        	  else if(updateOrInsert(date1,date3,hr_employee_id)){
	        		  updateInBioSecurity(hr_employee_id,orgid,hr_job_id,date1,date3,totalbonus,isprocessed);
		        	  totalbonus = Env.ZERO;
		        	  counter2++;
		        	  }*/
	             }
	    	    	
	          }
	         
	        rs.close ();
		    pstmt.close ();
	}
  
	catch(Exception e)
	{
		System.out.println("Record didn't save cause : " +e.getMessage());
	} 
return 	totalbonus1;
}
	
}