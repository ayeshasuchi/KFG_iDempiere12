package org.eevolution.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;

import org.adempiere.exceptions.DBException;
import org.compiere.process.SvrProcess; 
import org.compiere.util.AdempiereUserError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.X_T_HR_HTAHistory;

/**
 *	HTA History Processing
 *	
 *  @author shyamal@Sysnova
 *  15-11-2017
 */

public class HRHTAHistoryProcessing  extends SvrProcess
{
	public static BigDecimal distance = Env.ZERO;
	public static BigDecimal distanceAmt = Env.ZERO;
	public static String msg = "OK";
	public final BigDecimal pcRate = new BigDecimal(2);
	
	/**
	 * 	Prepare
	 */
	
	protected void prepare ()
	{
		
	}
	

	protected String doIt () throws Exception
	{
		X_T_HR_HTAHistory history = new X_T_HR_HTAHistory(getCtx(),getRecord_ID(),get_TrxName());
		if(history.getHR_Employee_ID() < 1){
			log.saveError("PayrollError","No Employee ID found");
			throw new AdempiereUserError ("No Employee ID found");
		}
		MHREmployee emp= new  MHREmployee(getCtx(), history.getHR_Employee_ID(), get_TrxName());
		String empgroup=emp.getHR_Employee_Group();
		if(!empgroup.equals("NM")){
			log.saveError("Error","Only Non Management Employee Allow");
			throw new AdempiereUserError ("Only Non Management Employee Allow");
		}
		
		BigDecimal distance = calculateAmt(history.getHR_Employee_ID());
		distanceAmt=distance.multiply(pcRate);
		
		/*
		 * by ayesha for HTA in Salary @24Jan2024@
		 */
		if(history.getJoiningDate() == null)
		{
			log.saveError("PayrollError","Return date not found. ");
			throw new AdempiereUserError ("Return date not found. HR_Employee_ID"+history.getHR_Employee_ID());
		}else {
							
			if(history.getServiceDate().after(history.getJoiningDate())) {
				log.saveError("PayrollError","Return date not correct. Check Leave date. ");
				throw new AdempiereUserError ("Return date not correct. Check Leave date. HR_Employee_ID"+history.getHR_Employee_ID());				
		 	}
						
			Timestamp maxDate = null;
			
			String sql = "select max(JoiningDate) from T_HR_HTAHistory where HR_Employee_ID =  "+history.getHR_Employee_ID()
				+" and T_HR_HTAHistory_ID != "+history.get_ID()+" and isactive ='Y' ";
								
	        PreparedStatement pstmt = null;
	        ResultSet rs = null;
	        try {
	            pstmt = DB.prepareStatement (sql, get_TrxName());
	            rs = pstmt.executeQuery();
	            while (rs.next()) {
	            	maxDate = rs.getTimestamp(1);
	            }
	        } // try
	        catch (SQLException ex)
	        {
	            throw new DBException(ex);
	        }
	        finally {
	            DB.close(rs, pstmt);
	            rs = null; pstmt = null;
	        } 
			
	        if(maxDate != null) {
	        	if(history.getJoiningDate().before(maxDate)) {
					log.saveError("PayrollError","Return date not correct. Exist Max Date :"+maxDate+".");
					throw new AdempiereUserError ("Return date not correct.Exist Max Date :"+maxDate+". HR_Employee_ID"+history.getHR_Employee_ID());				
				}	
	        }
	        
	        
			Calendar calendar = Calendar.getInstance();
			Date date=new Date((history.getServiceDate()).getTime());  
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_MONTH, history.getLeaveTaken().intValue());
			//System.out.println("Date : " + ((Date) calendar.getTime() ));
			calendar.add(Calendar.DAY_OF_MONTH, 30);
			//System.out.println("Date : " + ((Date) calendar.getTime() ));
			Date _30daysAfterLeaveTaken = calendar.getTime();
			
			// --> 1 month checking			
			if(history.getJoiningDate().after(_30daysAfterLeaveTaken)) {
				log.saveError("PayrollError","Return date not correct.(30 days Checking).");
				throw new AdempiereUserError ("Return date not correct.(30 days Checking). HR_Employee_ID"+history.getHR_Employee_ID());				
			}								
		}
		
		if( !history.getDocStatus().equals("DR") )
		{
			log.saveError("PayrollError","Record Already Processed.");
			throw new AdempiereUserError ("Record Already Processed. HR_Employee_ID"+history.getHR_Employee_ID());
		}
		//end
		
		if(history.isProcessed())
		{
			log.saveError("PayrollError","History Already Processed");
			throw new AdempiereUserError ("History Already Processed. HR_Employee_ID"+history.getHR_Employee_ID());
		}
		else
		{
			String sql = "SELECT count(T_HR_HTAHistory_ID) FROM T_HR_HTAHistory WHERE processed='Y' and  HR_Employee_ID = "+history.getHR_Employee_ID()+""
					+ " and servicedate between (select (extract (year from now()::date)||'-01-01')::date) and (select (extract (year from now()::date)||'-12-31')::date)";
	
			int countLeaveEntry = DB.getSQLValue(get_TrxName(), sql);
			if(countLeaveEntry<4)
			{	if(history.getLeaveTaken().signum() != 1)
				{
					throw new AdempiereUserError (" Zero OR Negative entry for leave days. HR_Employee_ID"+history.getHR_Employee_ID());
				}
				history.setName("CTrx");
				history.setDistanceCovered(distance);
				history.setAmount(distanceAmt);
				if(distance.compareTo(Env.ZERO)==0)
				{
					msg="Distance not assign for this employee";
				}
				if(distance.compareTo(Env.ZERO)==1)
				{
					history.setProcessed(true);
					
					/*
					 * by ayesha for HTA in Salary @24Jan2024@
					 */
					history.setDocStatus("CO");
					//end
					
				}
				if(!history.save())
				{
					log.saveError("Error","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError ("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				}
				return msg;
			}
			else if(countLeaveEntry==4)
			{
				history.setName("CTrx");
				history.setDistanceCovered(distance);
				history.setAmount(Env.ZERO);
				history.setProcessed(false);
				history.save();
				msg="Your HTA Maximum limit is 4 ";
			}
			else
			{
				msg="Your HTA Maximum limit is 4 ";
			}
		}
		return msg;	
	}

	private BigDecimal calculateAmt(int EmpID)
	{
		
		String sql="select coalesce(distance,0) as distance"
					+" from"
					+" (select distinct e.ad_org_id,o.name as org,l.c_region_id as emp_region_id,r.name as emp_region,l.c_city_id as emp_city_id,c.name as emp_city,"
					+" ol.c_region_id as org_region_id,orgr.name as org_region,ol.c_city_id as org_city_id,"
					+" d.district_from,d.district_to,thana_from,thana_to,(coalesce(distance,0)*2) as distance"
					+" from hr_employee e" 
					+" join c_bpartner_location bpl on(e.c_bpartner_id=bpl.c_bpartner_id)"
					+" join c_location l on(bpl.c_location_id=l.c_location_id)"
					+" join c_region r on(l.c_region_id=r.c_region_id)"
					+" join c_city c on(r.c_region_id=c.c_region_id and l.c_city_id=c.c_city_id)"
					+" join ad_org o on(e.ad_org_id=o.ad_org_id)"
					+" join ad_orginfo oinf on(o.ad_org_id=oinf.ad_org_id)" 
					+" join c_location ol on(oinf.c_location_id= ol.c_location_id)"
					+" join c_region orgr on(ol.c_region_id=orgr.c_region_id)"
					+" join c_city_distance d on (d.city_from_id = l.c_city_id and d.city_to_id = ol.c_city_id) or (d.city_from_id = ol.c_city_id and d.city_to_id = l.c_city_id)"
					+" where bpl.isdn = 'Permanent Address'"
					+" and e.hr_employee_id = "+EmpID+""
					+" and e.isactive = 'Y' and e.hr_employee_group = 'NM'"
					///+" and l.c_city_id <> ol.c_city_id"
					+" and l.c_region_id <> ol.c_region_id"
					+" ) as f";
	distance = DB.getSQLValueBD(get_TrxName(), sql);
	if(distance==null || distance.equals("")) distance=Env.ZERO;
	return distance;
	}
}
