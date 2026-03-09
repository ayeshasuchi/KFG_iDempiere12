package org.compiere.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import java.text.SimpleDateFormat;

import org.compiere.model.X_Vehicle_KplTransaction;
import org.compiere.util.CLogger;
import org.compiere.util.DB;


public class MVehicleKplTransaction extends X_Vehicle_KplTransaction{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * 
	 */
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MVehicleKplTransaction.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MVehicleKplTransaction(Properties ctx, int Vehicle_KplTransaction_ID, String trxName) {
		super(ctx, Vehicle_KplTransaction_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MVehicleKplTransaction(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	public static MVehicleKplTransaction get(Properties ctx, int Vehicle_KplTransaction_ID, int M_Product_ID) {
		MVehicleKplTransaction retValue = null;
	    String sql = "SELECT * FROM Vehicle_KplTransaction WHERE Vehicle_KplTransaction_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, Vehicle_KplTransaction_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MVehicleKplTransaction(ctx, rs, null);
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
		int vid=0;
		int vehicle_id=0;
		vehicle_id=this.getVehicle_Info_ID();
		int vehicle_KplTransaction=this.get_ID();
		Timestamp startDate = this.getStartDate();
		SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd");
		String sdate=sd.format((java.util.Date) startDate);
		Timestamp endDate = this.getEndDate();
		SimpleDateFormat ed = new SimpleDateFormat("yyyy-MM-dd");
		String edate=ed.format((java.util.Date) endDate);
		
		String sql = "select distinct vehicle_info_id from vehicle_KplTransaction where " +
				" vehicle_KplTransaction_ID!=" +vehicle_KplTransaction+
		            " AND vehicle_info_id="+vehicle_id + " and "+
		            "(('"+sdate+"'  between startdate and enddate ) or ('"+edate+"'  between startdate and enddate))"  ;
		System.out.println(sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				vid=rs.getInt(1);
			}
			
		rs.close();
		pstmt.close();
	}
	catch (SQLException e)
	{
		log.log(Level.SEVERE, sql.toString(), e);
	}
		
 		if(vid == 0)
		{
			if(startDate.after(endDate))
			{
				System.out.println("Start date is greater than end date");
				log.saveError("Error", "Start date is greater than end date");
				return false;
			}
			else
			{
				return true;
			}
			
		}
		else
		{
			log.saveError("Error", "KPL already exists in Date range");
			return false;
		}
		//return true;
	}

	/**
	 * [OPTIONAL] Called after Save for Post-Save Operation
	 * @param newRecord new record
	 * @param success true if save operation was success
	 * @return if save was a success
	 */
	protected boolean afterSave (boolean newRecord, boolean success)
	{
		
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

	
}




