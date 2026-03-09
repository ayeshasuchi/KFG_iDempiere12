package org.compiere.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Vector;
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
public class CopyFeedFormulation extends SvrProcess
{
	private int		p_T_FM_ProductBOM_ID = 0;
	private int		p_copy_ProductBOM_ID = 0;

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
			else if (name.equals("copy_ProductBOM_ID"))
				p_copy_ProductBOM_ID = ((BigDecimal)para[i].getParameter()).intValue();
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
		if (p_copy_ProductBOM_ID == 0)
			throw new IllegalArgumentException("Source p_copy_ProductBOM_ID == 0");
		
		if(getExistFMProdBOMLine() > 0) {
			int dLine = DB.executeUpdateEx("Delete From T_FM_ProductBOMLine WHERE T_FM_ProductBOM_ID=?",
			new Object[]{p_T_FM_ProductBOM_ID},
			get_TrxName());
			if(dLine > 0 ) 
			{
				msg=msg+" Confirmation Done.";
			}
			else{
				msg=msg+" @Error@ Can not be confirmed.";
			}		
		}
		
		ArrayList bomlineList=getFMProdBOMLine();
		int noLine =0;
		
		if(bomlineList != null && bomlineList.size() > 0 && !msg.contains("@Error@")) {
			for(int i=0;i<bomlineList.size() && !msg.contains("@Error@");i++) {
				int T_FM_ProductBOMLine_ID = (Integer)bomlineList.get(i);
				
				X_T_FM_ProductBOMLine bml=new X_T_FM_ProductBOMLine(Env.getCtx(),T_FM_ProductBOMLine_ID,get_TrxName());
				X_T_FM_ProductBOMLine nbml=new X_T_FM_ProductBOMLine(Env.getCtx(),0,get_TrxName());

				nbml.setAD_Org_ID(bml.getAD_Org_ID());
				nbml.setM_Product_ID(bml.getM_Product_ID());
				nbml.setLine(bml.getLine());
				nbml.setQtyBOM(bml.getQtyBOM());
				nbml.setPercent(bml.getPercent()); //2025-06-24 added by shanzida
				nbml.setT_FM_ProductBOM_ID(p_T_FM_ProductBOM_ID);
				
				if(nbml.save()) {
					noLine=noLine+1;
				}
				else {
					msg=msg+" @Error@ Can not save BOM product.";
				}
			}
		}

		if(noLine > 0 ) {
			msg=msg+" Copied Successfully.";
		}
		
		
		if(msg.contains("@Error@")){	
			addLog (msg);
			return "@Error@";
		}
		//
		return msg;
	}	//	doIt
	

	public ArrayList getFMProdBOMLine()
	{
		ArrayList bomline_list=new ArrayList();
		
		String sql = " SELECT T_FM_ProductBOMLine_ID FROM T_FM_ProductBOMLine "
				+ " WHERE T_FM_ProductBOM_ID= ? ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			pstmt.setInt (1,p_copy_ProductBOM_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				bomline_list.add(rs.getInt(1));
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
		return bomline_list;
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

