package org.compiere.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Properties;

import org.adempiere.exceptions.FillMandatoryException;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MICFireExtinguisher extends X_T_ICFire_Extinguisher implements DocAction{

	protected String m_processMsg = null;
	
	/**************************************************************************
	 *  Default Constructor
	 *  @param ctx context
	 *  @param  T_ICGeneral_ID    order to load, (0 create new order)
	 *  @param trxName trx name
	 */
	public MICFireExtinguisher(Properties ctx, int T_ICFire_Extinguisher_ID, String trxName) {
		super(ctx, T_ICFire_Extinguisher_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	protected boolean beforeSave (boolean newRecord) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		//	Client/Org Check
		if (getAD_Org_ID() == 0) {
			
			int context_AD_Org_ID = Env.getAD_Org_ID(getCtx());
			if (context_AD_Org_ID != 0) {
				setAD_Org_ID(context_AD_Org_ID);
				log.warning("Changed Org to Context=" + context_AD_Org_ID);
			}
		}
		
		if (getAD_Client_ID() == 0) {
			
			m_processMsg = "AD_Client_ID = 0";
			return false;
		}
		
		if(newRecord || is_ValueChanged("location")) {
			int countselect_type = 0;
			String location =  getlocation();
			String loc_type = getloc_type();
		//	System.out.println(location);
			
	//		System.out.println(getT_ICGeneral_ID());
			
			String sql = "SELECT count(loc_type) FROM t_icfire_extinguisher ti  \n"
					+ "WHERE ti.location = '"+getlocation()+"' and ti.loc_type = '"+getloc_type()+"' and ti.T_ICGeneral_ID = "+getT_ICGeneral_ID();
			
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					countselect_type = rs.getInt(1);
				} 
			}catch (Exception e){
				log.severe("main - " + e);
			}finally{ 
				DB.close(rs, pstmt);
				rs = null; pstmt = null; 
			}
			
	//		System.out.println(countselect_type);
			if(countselect_type > 0) {
				log.saveError("Error", getlocation()+ " and "+getloc_type() + " is already added");
				return false;
			}
			
		}else {
			System.out.println("bye bye world");
		}

		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd");  
		
		Calendar cnow = Calendar.getInstance();   // this takes current date
	//    System.out.println(cnow.getTime());
	    Timestamp now = new Timestamp(cnow.getTimeInMillis());
		
	    Calendar c = Calendar.getInstance();   // this takes current date
	    c.set(Calendar.DAY_OF_MONTH, 1);
//	    System.out.println(c.getTime());
	    Timestamp firstDay = new Timestamp(c.getTimeInMillis());
	    
	    Calendar bla = Calendar.getInstance();   // this takes current date
	    bla.set(Calendar.DAY_OF_MONTH, 30);
//	    System.out.println(bla.getTime());
	    Timestamp secondDay = new Timestamp(bla.getTimeInMillis());
	    
	    
	    if(now.before(firstDay) || now.after(secondDay)) {
	    	System.out.println("Sorry, the form is closed");
	    	//return false;
	    }
		return true;
	}

	@Override
	public void setDocStatus(String newStatus) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getDocStatus() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean processIt(String action) throws Exception {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean unlockIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean invalidateIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public String prepareIt() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean approveIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean rejectIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public String completeIt() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean voidIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean closeIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean reverseCorrectIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean reverseAccrualIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean reActivateIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public String getSummary() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getDocumentNo() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getDocumentInfo() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public File createPDF() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getProcessMsg() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getDoc_User_ID() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getC_Currency_ID() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public BigDecimal getApprovalAmt() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getDocAction() {
		// TODO Auto-generated method stub
		return null;
	}

}
