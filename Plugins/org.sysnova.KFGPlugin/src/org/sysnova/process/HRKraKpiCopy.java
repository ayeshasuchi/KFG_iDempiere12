
package org.eevolution.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.logging.Level;

import org.compiere.model.X_T_KPIEmployee;
import org.compiere.model.X_T_KPIGoalAssessment;
import org.compiere.model.X_T_KPIKeyArea;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MHREmployee;
/**
 * KRA/KPI Copy from previous year to current year.
 * 
 * 
 * @author Shusmita@Sysnova.com
 * Updated by shyamal@sysnova.com on 07-03-2020
 * Finally block added, null replaced get_TrxName() ,Rollback() added
*/
public class HRKraKpiCopy extends SvrProcess {

	//@Override

	int p_AD_Org_ID=0;
	Timestamp p_DateFrom=null;
	Timestamp p_DateTo=null;
	Timestamp dateFrom=null;
	Timestamp dateTo=null;
	
	int countTotalEmp=0;
	int updateTotalEmp=0; //====added on 22 Feb 2016
	
	/*
	 * by ayesha
	 */
	Timestamp copydateFrom1=null;
	Timestamp copydateTo1=null;
	
	Timestamp copyTodateFrom1=null;
	Timestamp copyTodateTo1=null;
	//end
	
	protected void prepare() {
		// TODO Auto-generated method stub
		
		for ( ProcessInfoParameter para : getParameter())
		{
			if (para.getParameterName().equals("AD_Org_ID"))
				p_AD_Org_ID = para.getParameterAsInt();
			else if (para.getParameterName().equals("dd1"))
				copydateFrom1 = (Timestamp)para.getParameter();
			else if (para.getParameterName().equals("dd2")) 
				copydateTo1 = (Timestamp)para.getParameter();
			
			else if (para.getParameterName().equals("DateFrom"))
				copyTodateFrom1 = (Timestamp)para.getParameter();
			else if (para.getParameterName().equals("DateTo")) 
				copyTodateTo1 = (Timestamp)para.getParameter();
			
			else 
				log.info("Parameter not found " + para.getParameterName());
		}
	}

	@Override
	protected String doIt() throws Exception {
		// TODO Auto-generated method stubWorking_Days
		Timestamp currentDate=Env.getContextAsDate(Env.getCtx(), "#Date");
		int currYear=currentDate.getYear();
		int nextYear=currYear+1;
		
		//================Added by Shusmita on 02-01-2016
		int currMonth=currentDate.getMonth();
		int prevYear=currYear-1;

		Timestamp startDate=null;
		Timestamp toDate=null;
		
		if(currMonth < 6){
			startDate=new Timestamp(prevYear, 6, 1, 0, 0, 0, 0);
			toDate=new Timestamp(currYear, 5, 30, 0, 0, 0, 0);
		}
		else{
			startDate=new Timestamp(currYear, 6, 1, 0, 0, 0, 0);
			toDate=new Timestamp(nextYear, 5, 30, 0, 0, 0, 0);
		}
		
		dateFrom=startDate;
		dateTo=toDate;
		
		//======================= Copy From =================
		
		int p_prevYear=prevYear-1;
		Timestamp p_startDate=null;
		Timestamp p_toDate=null;
		
		if(currMonth < 6){
			p_startDate=new Timestamp(p_prevYear, 6, 1, 0, 0, 0, 0);
			p_toDate=new Timestamp(prevYear, 5, 30, 0, 0, 0, 0);
		}
		else{
			p_startDate=new Timestamp(prevYear, 6, 1, 0, 0, 0, 0);
			p_toDate=new Timestamp(currYear, 5, 30, 0, 0, 0, 0);
		}

		p_DateFrom = p_startDate;
		p_DateTo = p_toDate;	
		
		//============= by ayesha @04Jan2024@
		if(copydateFrom1 != null && copydateTo1 != null) {
			p_DateFrom=copydateFrom1;
			p_DateTo=copydateTo1;				
		}
		
		if(copyTodateFrom1 != null && copyTodateTo1 != null) {
			dateFrom=copyTodateFrom1;
			dateTo=copyTodateTo1;				
		}		
		//end
		 
		//=================
		
		String msg ="";
		
		boolean isComplete=copykraKpi_List(p_AD_Org_ID, p_DateFrom, p_DateTo);
		if(isComplete == true){
			msg =countTotalEmp+" employee goal sheet inserted.";
			//====added on 22 Feb 2016
			boolean isUpdate=updateEmpOrg(dateFrom, dateTo);
			if(isUpdate == true){
				msg =msg+"    </br> "+updateTotalEmp+" employee goal sheet updated with org,dept,job,appraiser..";
			}
			else{
				msg ="@Error@";
			}
			//====end
		}
		else{
			msg ="@Error@";
		}
		return msg;
	}

	private boolean copykraKpi_List(int bpID,Timestamp date1,Timestamp date2){
		
		countTotalEmp=0;
		boolean isCommit=true;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		
		String sql= "";
		
		if ( p_AD_Org_ID > 0){
			sql= " Select emp.T_KPIEmployee_ID from 	T_KPIEmployee emp "+
			" join HR_Employee hemp on (hemp.HR_Employee_ID=emp.HR_Employee_ID)"+
			" where hemp.isActive ='Y'  and " +
			" trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"+
			" and emp.AD_Org_ID = "+p_AD_Org_ID+
			" order by T_KPIEmployee_ID "	;
		}
		else{		
		sql= " Select emp.T_KPIEmployee_ID from 	T_KPIEmployee emp "+
					" join HR_Employee hemp on (hemp.HR_Employee_ID=emp.HR_Employee_ID)"+
					" where hemp.isActive ='Y'  and " +
					"  trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"+
					" order by T_KPIEmployee_ID "	;
		
		}
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next() && isCommit==true){
				
					int kpiEmpID=rs.getInt(1);
				
					X_T_KPIEmployee prevkpiEmp=new X_T_KPIEmployee(Env.getCtx(),kpiEmpID,get_TrxName());
					
					int existKPI_ID=checkExistKpi(prevkpiEmp.getHR_Employee_ID());
					
					if(existKPI_ID > 0) continue;

					X_T_KPIEmployee kpiEmp=new X_T_KPIEmployee(Env.getCtx(),0,get_TrxName());
					MHREmployee emp=new MHREmployee(Env.getCtx(),prevkpiEmp.getHR_Employee_ID(),get_TrxName());
										
					int apraser_ID=getApraiserID(emp.getC_BPartner_ID());
					
					kpiEmp.setAD_Org_ID(emp.getAD_Org_ID());
					kpiEmp.setHR_Employee_ID(prevkpiEmp.getHR_Employee_ID());
					kpiEmp.setValue(emp.getValue());
					kpiEmp.setHR_Department_ID(emp.getHR_Department_ID());
					kpiEmp.setHR_Job_ID(emp.getHR_Job_ID());
					kpiEmp.setDateFrom(dateFrom);
					kpiEmp.setDateTo(dateTo);
					kpiEmp.setHR_EmployeeApraiser_ID(apraser_ID);
					kpiEmp.setTotalWeight(prevkpiEmp.getTotalWeight());
					boolean isKpiEmpSave=kpiEmp.save();
					if(!isKpiEmpSave){
						isCommit=false;
						rollback();
						return false;
					}
					System.out.println("Data Inserted:"+ countTotalEmp++);
					ArrayList kra_List=getkra_List(kpiEmpID);
					
					for(int i=0;i<kra_List.size() && isCommit==true;i++)
					{
						
						int kraID=(Integer)kra_List.get(i);
						X_T_KPIKeyArea prevkraObj=new X_T_KPIKeyArea(Env.getCtx(),kraID,get_TrxName());
						

						X_T_KPIKeyArea kraObj = new X_T_KPIKeyArea(Env.getCtx(),0,get_TrxName());
						kraObj.setName(prevkraObj.getName());
						kraObj.setT_KPIEmployee_ID(kpiEmp.getT_KPIEmployee_ID());

    					boolean isKraObjSave=kraObj.save();
    					if(!isKraObjSave){
    						isCommit=false;
    						rollback();
    						return false;
    					}
						
						
						if(kraObj.getT_KPIKeyArea_ID() > 0 && isCommit==true){
							ArrayList kpiList=getkpi_List(kraID);
							
							for(int j=0;j<kpiList.size();j++)
							{
								int kpiID=(Integer)kpiList.get(j);
		
		  						X_T_KPIGoalAssessment prevkpiGoal= new X_T_KPIGoalAssessment(Env.getCtx(),kpiID,null);
		
		  						X_T_KPIGoalAssessment kpiGoal= new X_T_KPIGoalAssessment(Env.getCtx(),0,get_TrxName());
		  						
		  						kpiGoal.setT_KPIKeyArea_ID(kraObj.getT_KPIKeyArea_ID());
		  						kpiGoal.setName(prevkpiGoal.getName());
		  						kpiGoal.setCriteria(prevkpiGoal.getCriteria());
		  						kpiGoal.setTarget(prevkpiGoal.getTarget());
		  						kpiGoal.setWeight(prevkpiGoal.getWeight());
		  						
		  						boolean isKpiGoalSave=kpiGoal.save();
		  						
		  						if(!isKpiGoalSave){
		  							isCommit=false;
		  							rollback();
		  							return false;
		  						}
							}
						}			
					}
					
					countTotalEmp=countTotalEmp+1;
			}
			///rs.close();
			///pstmt.close();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs=null;pstmt=null;
		}
		return isCommit;
	}
	
	////====added on 22 Feb 2016 to update employee goalsheet org,dept,job,appraiser
	
	private boolean updateEmpOrg(Timestamp date1,Timestamp date2){
		
		updateTotalEmp=0;
		boolean isCommit=true;		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		
		String sql= "";
		
		if ( p_AD_Org_ID > 0){
			sql= " Select emp.T_KPIEmployee_ID from 	T_KPIEmployee emp "+
			" join HR_Employee hemp on (hemp.HR_Employee_ID=emp.HR_Employee_ID)"+
			" where hemp.isActive ='Y'  and " +
			" trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"+
			" and hemp.ad_org_id != emp.ad_org_id "+
			" and emp.ad_org_id="+p_AD_Org_ID+" "+
			" order by T_KPIEmployee_ID "	;
		}
		else
		{
				sql= " Select emp.T_KPIEmployee_ID from 	T_KPIEmployee emp "+
				" join HR_Employee hemp on (hemp.HR_Employee_ID=emp.HR_Employee_ID)"+
				" where hemp.isActive ='Y'  and " +
				" trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"+
				" and hemp.ad_org_id != emp.ad_org_id "+
				" order by T_KPIEmployee_ID "	;
		}
		
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next() && isCommit==true){
				
				int kpiEmpID=rs.getInt(1);
			
				X_T_KPIEmployee prevkpiEmp=new X_T_KPIEmployee(Env.getCtx(),kpiEmpID,get_TrxName());

				MHREmployee emp=new MHREmployee(Env.getCtx(),prevkpiEmp.getHR_Employee_ID(),get_TrxName());
									
				int apraser_ID=getApraiserID(emp.getC_BPartner_ID());
				
				prevkpiEmp.setAD_Org_ID(emp.getAD_Org_ID());
				prevkpiEmp.setHR_Department_ID(emp.getHR_Department_ID());
				prevkpiEmp.setHR_Job_ID(emp.getHR_Job_ID());
				prevkpiEmp.setHR_EmployeeApraiser_ID(apraser_ID);
				boolean isKpiEmpSave=prevkpiEmp.save();
				if(!isKpiEmpSave){
					isCommit=false;
					rollback();
				}
									
				updateTotalEmp=updateTotalEmp+1;
			}
		///	rs.close();
		///	pstmt.close();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs=null;pstmt=null;
		}
		return isCommit;
	}
	
	private ArrayList getkra_List(int kpiEmpID){
		
		ArrayList kraKpi_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select kra.T_KPIKeyArea_ID "+
					" from 	T_KPIEmployee emp "+
					" join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
					" where emp.T_KPIEmployee_ID = "+kpiEmpID+
					" order by kra.T_KPIKeyArea_ID "	;
		
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				kraKpi_List.add(rs.getInt(1));
			}
			///rs.close();
			///pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs=null;pstmt=null;
		}
		return kraKpi_List;
	}
	
	private ArrayList getkpi_List(int kraID){
		
		ArrayList kpi_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select T_KPIGoalAssessment_ID "+
		" from 	T_KPIEmployee emp "+
		" join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
		" join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) "+
		" where kra.T_KPIKeyArea_ID = "+kraID+
		" order by T_KPIGoalAssessment_ID "	;

		
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				kpi_List.add(rs.getInt(1));
			}
			///rs.close();
			///pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs=null;pstmt=null;
		}
		return kpi_List;
	}
	
	private int getApraiserID(int bpartner_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int apraiserID=0;
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		String sql = ""
				+"Select 	Distinct su.ad_user_id "
				+" from AD_User as usr "
				+" left join AD_User as su on (usr.Supervisor_ID =su.AD_User_ID)"
				+" where usr.C_BPartner_ID="+bpartner_id
				;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{				
				apraiserID=rs.getInt(1);

			}
		///	rs.close();
		///	pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}
		finally {
			DB.close(rs, pstmt);
			rs=null;pstmt=null;
		}
		return apraiserID;
	}
	
	private int checkExistKpi(int employee_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int empID=0;
		

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql= " Select emp.T_KPIEmployee_ID from 	T_KPIEmployee emp "+
		" where trunc(dateFrom) = '"+dateFrom+"' and trunc(dateto)='"+dateTo+"' and emp.HR_Employee_ID= "+employee_id+
		" order by T_KPIEmployee_ID "	;
				;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{				
				empID=rs.getInt(1);
			}
			///rs.close();
			///pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}
		finally {
			DB.close(rs, pstmt);
			rs=null;pstmt=null;
		}
		return empID;
	}
		
}
	

