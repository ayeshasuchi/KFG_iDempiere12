package org.compiere.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.logging.Level;

import org.compiere.model.X_T_FM_ProductBOM;
import org.compiere.model.X_T_FM_ProductBOMLine;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 * 
 *
 *	@author Shusmita
 *	
 */
public class ConfirmFeedFormulation extends SvrProcess
{
	private int		p_T_FM_ProductBOM_ID = 0;
		
	String msg="";
	String docNo="";

	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			
			else if (name.equals("T_FM_ProductBOM_ID"))
				p_T_FM_ProductBOM_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (clear text)
	 *  @throws Exception if not successful
	 */
	protected String doIt() throws Exception
	{	
		
		log.info("doIt - p_T_FM_ProductBOM=" + p_T_FM_ProductBOM_ID );		
		if (p_T_FM_ProductBOM_ID == 0)
			throw new IllegalArgumentException("Source p_T_FM_ProductBOM == 0");
		
		X_T_FM_ProductBOM bm=new X_T_FM_ProductBOM(Env.getCtx(),p_T_FM_ProductBOM_ID,get_TrxName());
		Timestamp max_validFrom=getMaxValidFrom();
		
		if(max_validFrom != null && bm.getValidFrom().compareTo(max_validFrom) <= 0) {
			throw new IllegalArgumentException("Valid From date must be greater than previous BOM version."
					+ "\n Given valid from date = "+bm.getValidFrom()
					+ "\n Maximum valid from date = "+max_validFrom);
		}
		
		if(getExistFMProdBOMLine() <= 0) {
			throw new IllegalArgumentException("No BOM Line Found. Can not be confirmed.");
		}

		/*int noLine = DB.executeUpdateEx("Update T_FM_ProductBOM set isProcessed='Y' WHERE T_FM_ProductBOM_ID=?",
        		new Object[]{p_T_FM_ProductBOM_ID},
        		get_TrxName());*/
		bm.setisprocessed(true);
		//if(noLine > 0 ) 
		if(bm.save())
		{
			msg=msg+" Confirmation Done.";
		}
		else{
			msg=msg+" @Error@ Can not be confirmed.";
		}		
		
		if(msg.contains("@Error@")){	
			addLog (msg);
			return "@Error@";
		}
		//
		return msg;
	}	//	doIt
	
	public Timestamp getMaxValidFrom()
	{
		Timestamp validFrom=null;
		
		String sql = " SELECT max(validFrom) FROM T_FM_ProductBOM "
				+ " WHERE M_Product_ID=(Select M_Product_ID from T_FM_ProductBOM where T_FM_ProductBOM_ID= ?)"
				+ " and T_FM_ProductBOM_ID != ? ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			pstmt.setInt (1,p_T_FM_ProductBOM_ID);
			pstmt.setInt (2,p_T_FM_ProductBOM_ID);

			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				validFrom=rs.getTimestamp(1);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
			rs=null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			try
			{
				if (pstmt != null) {
					pstmt.close ();
					pstmt = null;
				}
				if (rs != null) {
					rs.close ();
					rs = null;
				}
			}
			catch (Exception e)
			{
				pstmt = null;
				rs = null;
			}
		}
		return validFrom;
	}
	
	public int getExistFMProdBOMLine()
	{
		int total_line=0;;
		
		String sql = " SELECT count(T_FM_ProductBOMLine_ID) FROM T_FM_ProductBOMLine "
				+ " WHERE T_FM_ProductBOM_ID= ? ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			pstmt.setInt (1,p_T_FM_ProductBOM_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				total_line=rs.getInt(1);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
			rs=null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			try
			{
				if (pstmt != null) {
					pstmt.close ();
					pstmt = null;
				}
				if (rs != null) {
					rs.close ();
					rs = null;
				}
			}
			catch (Exception e)
			{
				pstmt = null;
				rs = null;
			}
		}
		return total_line;
	}
	
}

