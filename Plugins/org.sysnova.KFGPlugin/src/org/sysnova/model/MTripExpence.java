package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.adempiere.exceptions.DBException;
 import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MTripExpence extends X_T_TripExpence{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6646559328650357847L;
	private static final int T_TripExpence_ID = 0;
	private static final int M_Product_ID = 0;
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MTripExpence.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MTripExpence(Properties ctx, int T_TripExpence_ID, String trxName) {
		super(ctx, T_TripExpence_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MTripExpence(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	
	public static MTripExpence get(Properties ctx, int T_TripExpence_ID, int M_Product_ID) {
		MTripExpence retValue = null;
	    String sql = "SELECT * FROM T_TripExpence WHERE T_TripExpence_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, T_TripExpence_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MTripExpence(ctx, rs, null);
	            }
	            rs.close ();
	            pstmt.close ();
	            pstmt = null;
	       } catch (SQLException e){
	            s_log.log(Level.SEVERE, sql, e);
	       } 
	       try {
	            if (pstmt != null){
	               pstmt.close ();
	            }
	            pstmt = null;
	       } catch (SQLException e)	{
	            pstmt = null;
	       }
	       return retValue;
	}

	
	/**
	 *  [OPTIONAL] Called when the object load is complete
	 *  @param success success
	 */
	protected void loadComplete (boolean success)
	
	{
		
		
	}

	/**
	 * [OPTIONAL] Called before Save for Pre-Save Operation.
	 * @param newRecord new record
	 * @return true if record can be saved
	 */
	protected boolean beforeSave(boolean newRecord)
	{
		/**
		 * Rifat block 
		 * Date 2 sep 2024
		 * New calculation from 1 sep 2024
		 * */
		int count;
		String sql = "SELECT COUNT(*) FROM T_TripExpence" +
				" where T_TripExpence_ID!=" +get_ID()+
				" AND Vehicle_Trip_ID="+getVehicle_Trip_ID();
		count =DB.getSQLValue(get_TrxName(), sql);
		
		if(count>0){
			log.saveError(
				    "Error",
				    Msg.parseTranslation(getCtx(), "Trip expense already exists for this vehicle trip")
				);
			return false;
		}
		

		BigDecimal kmrun=Env.ZERO;
		StringBuffer sql1 = new StringBuffer("");	
		sql1.append(" select distancecovered from Vehicle_Trip" +
				" where Vehicle_Trip_ID="+getVehicle_Trip_ID());
		
		log.fine("InvSQL=" + sql1.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs1 = pstmt.executeQuery();
			if (rs1.next())
			{
				kmrun=rs1.getBigDecimal(1);

			}
		rs1.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		} 
		//rifat blocked for request meskat vai at change commission rules
		//setdriverkmcom(kmrun);
		//sethelperkmcom(kmrun.multiply(new BigDecimal(".85")));

		//setdriverkmcom(kmrun.multiply(new BigDecimal("1.25")));
		//sethelperkmcom(kmrun);
		
		//@ayesha@12sept2024@new ploicy for fixed loc, no fixed loc
		String isKm = "N";
		try {
			if(getVehicle_Trip().getVehicle_Info_ID() > 0) {
				sql = " select iskm from Vehicle_Info where Vehicle_Info_ID = "+getVehicle_Trip().getVehicle_Info_ID();
				isKm = DB.getSQLValueString(get_TrxName(), sql, (Object[])null);
			}
		} catch (Exception e) {			
		}
		updateTripAllowance(kmrun,isKm);
		updateFoodAllowance(kmrun,isKm);
		//

		return true;
	}

	/**
	 * [OPTIONAL] Called after Save for Post-Save Operation
	 * @param newRecord new record
	 * @param success true if save operation was success
	 * @return if save was a success
	 */
	protected boolean afterSave (boolean newRecord, boolean success)
	{
		/*
		 * Date 02.06.20012
		 * Crerated : Rifat
		 * Org:		Sysnova Information Systems Limited
		 * 
		
		String sql = "UPDATE LT_SampleRegistration "
			+ " SET M_Product_ID="
				+ "(SELECT M_Product_ID FROM T_TripExpence  WHERE T_TripExpence_ID="+ getT_TripExpence_ID() + ") "
			+ "WHERE LT_SampleRegistration_ID=" + getLT_SampleRegistration_ID();
		
		int no = DB.executeUpdate(sql, get_TrxName());
		if (no != 1)
			log.warning("(1) #" + no);
		
		sql = "UPDATE LT_SampleRegistration "
			+ " SET LT_SampleRegistrationLine_ID="+ getT_TripExpence_ID() 
				//+ "(SELECT T_TripExpence_ID FROM LT_Supplier  WHERE LT_Supplier_ID="+ getLT_Supplier_ID() 
			+ " WHERE LT_SampleRegistration_ID=" + getLT_SampleRegistration_ID();
		
		no = DB.executeUpdate(sql, get_TrxName());
		if (no != 1)
			log.warning("(1) #" + no);
		
		 */
		return success;
	}

	/**
	 * [OPTIONAL] Executed before Delete operation.
	 * @return true if record can be deleted
	 */
	protected boolean beforeDelete ()
	{
		return true;
	}
	
	/**
	 * [OPTIONAL] Executed after Delete operation.
	 * @param success true if record deleted
	 * @return true if delete is a success
	 */
	protected boolean afterDelete (boolean success)
	{
		return success;
	}

	public void setProcessed(boolean b) {
		// TODO Auto-generated method stub
		
	}

	public void setProcessing(boolean b) {
		// TODO Auto-generated method stub
		
	}
	
	/**
	 *  [OPTIONAL] A nice string representation for your object
	 *  @return String representation
	 */

	/*
	 * ayesha@12sep2024@
	 */
	
	private void updateTripAllowance(BigDecimal kmrun, String isKm) {
		//KM basis 
		if(isKm.equals("Y")) {			
			setdriverkmcom(kmrun.multiply(new BigDecimal("1.40")));
			sethelperkmcom(kmrun.multiply(new BigDecimal("1.15")));										
		}else {
			try {
				if(getVehicle_Trip().getT_Allowance_Location_ID() > 0) {
					X_T_Allowance_Location allowLoc =  new X_T_Allowance_Location(Env.getCtx(), getVehicle_Trip().getT_Allowance_Location_ID(), get_TrxName());
					setdriverkmcom(allowLoc.getDriverTripAllowance());
					sethelperkmcom(allowLoc.getHelperTripAllowance());		
				}			
			} catch (Exception e) {	
				System.out.print(e.getMessage());
			}
		}		
	}
	
	private void updateFoodAllowance(BigDecimal kmrun, String isKm) {

		if (isKm.equals("Y")) {

			String sql = "select coalesce(max(maxamt),0) from T_FoodAllowance_KM where isActive ='Y' ";
			BigDecimal maxKM = Env.ZERO; //DB.getSQLValueBD(get_TrxName(), sql, 0);
			
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					maxKM = rs.getBigDecimal(1);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			if(maxKM != null) {
				BigDecimal driverfoodallowance = Env.ZERO;
				BigDecimal helperfoodallowance = Env.ZERO;
	
				BigDecimal kmrun_c = kmrun;
				boolean isExeedMaxKM = false;
				BigDecimal Additional_kmrun = Env.ZERO;
	
				if (maxKM.compareTo(Env.ZERO) == 1 &&  kmrun.compareTo(maxKM) == 1) {
					isExeedMaxKM = true;
					kmrun_c = maxKM;
					
					Additional_kmrun = kmrun.subtract(maxKM);				
					Additional_kmrun = (Additional_kmrun.divide(Env.ONEHUNDRED, 0, BigDecimal.ROUND_HALF_UP)).multiply(new BigDecimal(90));					
				}
				
				sql = " select driverfoodallowance,helperfoodallowance  from T_FoodAllowance_KM "
						+ " where isActive ='Y' and "+kmrun_c+" between minamt and maxamt ";
	
				pstmt = null;
				rs = null;
				try {
					pstmt = DB.prepareStatement(sql, get_TrxName());
					rs = pstmt.executeQuery();
					while (rs.next()) {
						driverfoodallowance = rs.getBigDecimal(1);
						helperfoodallowance = rs.getBigDecimal(2);
					}
				} // try
				catch (SQLException ex) {
					throw new DBException(ex);
				} finally {
					DB.close(rs, pstmt);
					rs = null;
					pstmt = null;
				}
	
				
				/*
				 * by ayesha @24oct2024@ for extra food allowance
				 */
				//setdriverfoodallowance(driverfoodallowance.add(Additional_kmrun));
				//sethelperfoodallowance(helperfoodallowance.add(Additional_kmrun));
				
				setERPdriverfoodallowance(driverfoodallowance.add(Additional_kmrun));
				setERPhelperfoodallowance(helperfoodallowance.add(Additional_kmrun));
				
				
			}
		}
		
		//
		//sum
		setdriverfoodallowance(getERPdriverfoodallowance().add(getWaitingdriverfoodallowance()));
		sethelperfoodallowance(getERPhelperfoodallowance().add(getWaitinghelperfoodallowance()));
		//end
		
	}	
}





