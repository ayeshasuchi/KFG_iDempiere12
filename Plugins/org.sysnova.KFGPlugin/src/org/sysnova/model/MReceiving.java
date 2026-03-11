package org.sysnova.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.sysnova.model.X_LT_Receiving;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MReceiving extends X_LT_Receiving{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6646559328650357847L;
	private static final int LT_Receiving_ID = 0;
	private static final int M_Product_ID = 0;
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MReceiving.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MReceiving(Properties ctx, int LT_Receiving_ID, String trxName) {
		super(ctx, LT_Receiving_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MReceiving(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	
	public static MReceiving get(Properties ctx, int LT_Receiving_ID, int M_Product_ID) {
		MReceiving retValue = null;
	    String sql = "SELECT * FROM LT_Receiving WHERE LT_Receiving_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, LT_Receiving_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MReceiving(ctx, rs, null);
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
		
		int count;
		String sql = "SELECT COUNT(*) FROM LT_Receiving where LT_SampleRegistration_ID="+getLT_SampleRegistration_ID();
		count =DB.getSQLValue(get_TrxName(), sql);
		
		if(count>0){
			return false;
		}

   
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
		 */
		String sql = "UPDATE LT_SampleRegistration "
			+ " SET M_Product_ID="
				+ "(SELECT M_Product_ID FROM LT_Receiving  WHERE LT_Receiving_ID="+ getLT_Receiving_ID() + ") "
			+ "WHERE LT_SampleRegistration_ID=" + getLT_SampleRegistration_ID();
		
		int no = DB.executeUpdate(sql, get_TrxName());
		if (no != 1)
			log.warning("(1) #" + no);
		
		sql = "UPDATE LT_SampleRegistration "
			+ " SET LT_SampleRegistrationLine_ID="+ getLT_Receiving_ID() 
				//+ "(SELECT LT_Receiving_ID FROM LT_Supplier  WHERE LT_Supplier_ID="+ getLT_Supplier_ID() 
			+ " WHERE LT_SampleRegistration_ID=" + getLT_SampleRegistration_ID();
		
		no = DB.executeUpdate(sql, get_TrxName());
		if (no != 1)
			log.warning("(1) #" + no);
		
		
		return success;
	}

	/**
	 * [OPTIONAL] Executed before Delete operation.
	 * @return true if record can be deleted
	 */
	protected boolean beforeDelete ()
	{
		String sql = "UPDATE LT_SampleRegistration "
			+ " SET LT_SampleRegistrationLine_ID=0"
				//+ "(SELECT M_Product_ID FROM LT_Receiving  WHERE LT_Receiving_ID="+ getLT_Receiving_ID() + ") "
			+ "WHERE LT_SampleRegistration_ID=" + getLT_SampleRegistration_ID();
		
		int no = DB.executeUpdate(sql, get_TrxName());
		if (no != 1)
			log.warning("(1) #" + no);
		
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





