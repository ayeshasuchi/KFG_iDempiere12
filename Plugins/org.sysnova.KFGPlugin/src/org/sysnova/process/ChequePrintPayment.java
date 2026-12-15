package org.sysnova.process;


import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
//##################### Start: T20 ##################
//original code blocked for package system
//import org.compiere.report.ReportStarter;
import org.adempiere.report.jasper.ReportStarter;
//##################### End: T20 ####################
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;


/**
*	SampleRegistration Processing
*	
*  @author Rifat@ Sysnova
*/

public class ChequePrintPayment  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
		
	private String sql = "";
	
	private BigDecimal			C_Payment_ID= new BigDecimal(0);
	private int no = 0;
	private String payTo="";
	private String Account_Pay="";
	
	/**
	 * 	Prepare
	 */
	
	
	protected void prepare ()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("C_Payment_ID"))
				C_Payment_ID = ((BigDecimal)para[i].getParameter());
			else if (name.equals("name"))
				payTo = ((String)para[i].getParameter());
			else if (name.equals("Account_Pay"))
				Account_Pay = ((String)para[i].getParameter());
			
		}
	}


	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx = null;
	@Override
	protected String doIt() throws Exception {
		
		
		try {
			String updateSql = "Update C_Payment set R_PnRef_DC='"+Account_Pay+"-"+payTo+"' where C_Payment_ID="+C_Payment_ID ;
			int a=DB.executeUpdate(updateSql);	
			System.out.println(a);
		} catch (Exception e) {
			e.printStackTrace();
		}
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='Cheque Print Format' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return PROCESS_STATUS_FAIL;
		}

		if (m_Name == null)
			return PROCESS_STATUS_FAIL;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return PROCESS_STATUS_FAIL;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),
					instance.getAD_PInstance_ID(), 0);
			para.setParameterName("C_Payment_ID");
			para.setP_Number(C_Payment_ID);
			para.setInfo("C_Payment_ID");
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return PROCESS_STATUS_FAIL;
		}
		if (!okpara)
			return PROCESS_STATUS_FAIL;
		
				
		m_pi = new ProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		trx = Trx.get(Trx.createTrxName(get_TrxName()), true);
		ReportStarter pp = new ReportStarter();
		boolean isprint=pp.startProcess(getCtx(), m_pi, trx);
		if(isprint){
			try {
				String updateSql = "Update C_Payment set isprinted='Y' where C_Payment_ID="+C_Payment_ID ;
				int a=DB.executeUpdate(updateSql);		
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		else{
			try {
				String updateSql = "Update C_Payment set R_PnRef_DC='' where C_Payment_ID="+C_Payment_ID ;
				int a=DB.executeUpdate(updateSql);		
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		trx.commit();
		trx.close();
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	

