package org.eevolution.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.eevolution.model.X_T_KPIBehaviour;

public class BehavioralInfoEntry extends SvrProcess{
	
	
	Timestamp p_DateFrom=null;
	Timestamp p_DateTo=null;
	int p_AD_Org_ID=0;

	@Override
	protected void prepare() {

		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)	;
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("dd1"))
				p_DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2"))
				p_DateTo = (Timestamp)para[i].getParameter();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}

	@Override
	protected String doIt() throws Exception {

		int counter=0;
		PreparedStatement stmt=null;
		ResultSet rs=null;
		
		String ext="";
		if(p_AD_Org_ID>0)
		{
			ext=" and ad_org_id="+p_AD_Org_ID+"";
		}
		///int delete = DB.executeUpdate("DELETE FROM T_KPIBehaviour m WHERE datefrom= '"+p_DateFrom+"' AND dateto='"+p_DateTo+"' "+ext+"", get_TrxName());
		
		String sql="select ad_org_id,hr_employee_id,hr_department_id,hr_job_id,startdate" + 
				" from hr_employee e where e.ad_client_id<>11 and e.ad_org_id<>0 and e.isactive='Y'" + 
				" and not exists(select 1 from T_KPIBehaviour kpib where kpib.hr_employee_id = e.hr_employee_id "+
				" and kpib.datefrom='"+p_DateFrom+"' and kpib.dateto='"+p_DateTo+"' "+ext+" ) "+ 
				"";
		if(p_AD_Org_ID>0)
			sql=sql+" and ad_org_id="+p_AD_Org_ID+"";
		sql=sql+" order by ad_org_id";
		
		
		try {
			stmt = DB.prepareStatement(sql);
			rs = stmt.executeQuery();
			while(rs.next())
			{
				int ad_org_id=rs.getInt(1);
				int hr_employee_id=rs.getInt(2);
				int hr_department_id=rs.getInt(3);
				int hr_job_id=rs.getInt(4);
				Timestamp joiningDate=rs.getTimestamp(5);
			
			X_T_KPIBehaviour beh=new X_T_KPIBehaviour(getCtx(),0,get_TrxName());
			
			beh.setAD_Org_ID(ad_org_id);
			beh.setHR_Employee_ID(hr_employee_id);
			beh.setHR_Department_ID(hr_department_id);
			beh.setHR_Job_ID(hr_job_id);
			beh.setStartDate(joiningDate);
			beh.setDateFrom(p_DateFrom);
			beh.setDateTo(p_DateTo);
			beh.save();
			System.out.println("Data Inserted for emp_id:"+hr_employee_id);
			counter++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally
		{
			if (rs != null)
			{
				rs.close();
				rs=null;
			}
			if (stmt != null)
			{
				stmt.close();
				stmt=null;
			}
		}
		return counter+": Employee Inserted";
	}
}
