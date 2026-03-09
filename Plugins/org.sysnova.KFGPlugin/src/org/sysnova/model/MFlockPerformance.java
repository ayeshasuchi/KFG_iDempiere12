package org.compiere.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.compiere.model.X_T_FlockPerformance;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MFlockPerformance extends X_T_FlockPerformance{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6646559328650357847L;

	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MFlockPerformance.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MFlockPerformance(Properties ctx, int T_FlockPerformance_ID, String trxName) {
		super(ctx, T_FlockPerformance_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MFlockPerformance(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	
	public static MFlockPerformance get(Properties ctx, int T_FlockPerformance_ID, int M_Product_ID) {
		MFlockPerformance retValue = null;
	    String sql = "SELECT * FROM T_FlockPerformance WHERE T_FlockPerformance_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, T_FlockPerformance_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MFlockPerformance(ctx, rs, null);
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
	 * [OPTIONAL] Called before Save for Pre-Save Operation.
	 * @param newRecord new record
	 * @return true if record can be saved
	 */
	protected boolean beforeSave(boolean newRecord)
	{
		BigDecimal  floksize=getflockSize();
		BigDecimal  mortalityQty=getMortalityQty();
		BigDecimal  avgbw=getAvgBW();
		BigDecimal  totalfeedcnsmd=gettotalFeedCnsmd();
		if(floksize.compareTo(Env.ZERO)!=1){
			log.saveError("Error", "flok size must be grated than Zero");
			return false;
		}
		if(mortalityQty.compareTo(Env.ZERO)!=1){
			log.saveError("Error", "mortalityQty must be grated than Zero");
			return false;
		}
		if(avgbw.compareTo(Env.ZERO)!=1){
			log.saveError("Error", "avgbw must be grated than Zero");
			return false;
		}
		if(totalfeedcnsmd.compareTo(Env.ZERO)!=1){
			log.saveError("Error", "totalfeedcnsmd must be grated than Zero");
			return false;
		}
		return true;
	}

	

	
}





