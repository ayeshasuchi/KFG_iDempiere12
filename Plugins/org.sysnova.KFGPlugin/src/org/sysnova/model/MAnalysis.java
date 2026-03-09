package org.compiere.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.compiere.model.X_LT_Analysis;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MAnalysis extends X_LT_Analysis{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * 
	 */
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MAnalysis.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MAnalysis(Properties ctx, int LT_Analysis_ID, String trxName) {
		super(ctx, LT_Analysis_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MAnalysis(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	
	public static MAnalysis get(Properties ctx, int LT_Analysis_ID, int M_Product_ID) {
		MAnalysis retValue = null;
	    String sql = "SELECT * FROM LT_Analysis WHERE LT_Analysis_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, LT_Analysis_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MAnalysis(ctx, rs, null);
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
		
		System.out.println("dsssssss");
   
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





