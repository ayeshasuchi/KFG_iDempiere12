/******************************************************************************
 * Copyright (C) 2009 Low Heng Sin                                            *
 * Copyright (C) 2009 Idalica Corporation                                     *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.apps.IStatusBar;
import org.compiere.grid.CreateFrom;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.GridTab;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.X_T_Inv;
import org.compiere.model.X_T_InvLine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;

/**
 *  Create Transactions for RMA
 * @author ashley
 * @author Teo Sarca, www.arhipac.ro
 * 			<li>BF [ 2007837 ] VCreateFrom.save() should run in trx
 */
public abstract class CreateFromInv extends CreateFrom {

	public CreateFromInv(GridTab mTab)
	{
		super(mTab);
		if (log.isLoggable(Level.INFO)) log.info(mTab.toString());
	}
	
	@Override
	public boolean dynInit() throws Exception 
	{
		log.config("");
		setTitle(Msg.getElement(Env.getCtx(), "T_Inv_ID") + " .. " + Msg.translate(Env.getCtx(), "CreateFrom"));

		return true;
	}
	
	protected Vector<Vector<Object>> getINVData()
	{
		int T_Inv_ID = Env.getContextAsInt(Env.getCtx(), getGridTab().getWindowNo(), "T_Inv_ID");
		StringBuilder sqlStmt = new StringBuilder();
        sqlStmt.append("select m_product_id from t_invline  where t_inv_id= "+T_Inv_ID); 
        HashMap prodMap=new HashMap();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try
        {
            pstmt = DB.prepareStatement(sqlStmt.toString(), null);
            rs = pstmt.executeQuery();
            while (rs.next())
            {
            	prodMap.put(rs.getInt(1), Env.ONE); 
            }
        }
        catch (SQLException e)
        {
            log.log(Level.SEVERE, sqlStmt.toString(), e);
        }
        finally
        {
        	DB.close(rs, pstmt);
        	rs = null;
        	pstmt = null;
        }
		
		
		
		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
        sqlStmt = new StringBuilder();
        sqlStmt.append("select main.m_product_id, main.prod,main.uomid, main.uom,coalesce(main.qty,0),coalesce(ss.qty,0),coalesce(main.qty,0)-coalesce(ss.qty,0) qty "
        		+ "from "
        		+ "(select cl.m_product_id m_product_id, mp.value ||'-'||mp.name prod,mp.c_uom_id uomid,cu.x12de355 uom, cl.qtyentered qty "
        		+ "from t_inv iv "
        		+ "join t_lc tl on (iv.t_lc_id=tl.t_lc_id) "
        		+ "join c_orderline cl on (cl.c_order_id=tl.c_order_id) "
        		+ "left join m_product mp on (mp.m_product_id=cl.m_product_id) "
        		+ "left join c_uom cu on (mp.c_uom_id=cu.c_uom_id) "
        		+ "where t_inv_id =? order by cl.line) main "
        		+ "left join "
        		+ "(select max(il.m_product_id) m_product_id, max(mp.value ||'-'||mp.name) prod ,cu.c_uom_id uomid,max(cu.x12de355) uom, sum(il.qty) qty "
        		+ "from t_lc tl "
        		+ "join t_inv iv on (iv.t_lc_id=tl.t_lc_id) "
        		+ "join t_invline il on (il.t_inv_id=iv.t_inv_id) "
        		+ "left join m_product mp on (mp.m_product_id=il.m_product_id) "
        		+ "left join c_uom cu on (mp.c_uom_id=cu.c_uom_id) "
        		+ "where iv.t_lc_id =( select t_lc_id from t_inv where t_inv_id=? ) "
        		+ "group by il.m_product_id,cu.c_uom_id) ss on (ss.m_product_id=main.m_product_id)"); 
        
        pstmt = null;
        rs = null;
        try
        {
            pstmt = DB.prepareStatement(sqlStmt.toString(), null);
            pstmt.setInt(1, T_Inv_ID);
            pstmt.setInt(2, T_Inv_ID);
            rs = pstmt.executeQuery();
            while (rs.next())
            {
                Vector<Object> line = new Vector<Object>(8);
                
            	if (prodMap.containsKey(rs.getInt(1))) {
            		continue;
            	}
                line.add(Boolean.FALSE);           //  0-Selection
                line.add(rs.getInt(1));
                line.add(rs.getString(2)); //2-Product
                line.add(rs.getInt(3));
                line.add(rs.getString(4));
                line.add(rs.getBigDecimal(5));
                line.add(rs.getBigDecimal(6));
                line.add(rs.getBigDecimal(7));
                
                data.add(line);
            }
        }
        catch (SQLException e)
        {
            log.log(Level.SEVERE, sqlStmt.toString(), e);
        }
        finally
        {
        	DB.close(rs, pstmt);
        	rs = null;
        	pstmt = null;
        }
        
        return data;
	}

	@Override
	public void info(IMiniTable miniTable, IStatusBar statusBar) 
	{

	}
	
	protected void configureMiniTable (IMiniTable miniTable)
	{
		miniTable.setColumnClass(0, Boolean.class, false);      //  0-Selection
		miniTable.setColumnClass(1, String.class, true);        //  1-
		miniTable.setColumnClass(2, String.class, true);        //  2- 
		miniTable.setColumnClass(3, String.class, true);        //  
		miniTable.setColumnClass(4, String.class, true);        //  
		miniTable.setColumnClass(5, BigDecimal.class, true);        //  
		miniTable.setColumnClass(6, BigDecimal.class, true );        //  
		miniTable.setColumnClass(7, BigDecimal.class, false);        //  

        //  Table UI
		miniTable.autoSize();
	}

	@Override
	public boolean save(IMiniTable miniTable, String trxName) 
	{
		int T_Inv_ID = Env.getContextAsInt(Env.getCtx(), getGridTab().getWindowNo(), "T_Inv_ID");
        
		X_T_Inv inv= new X_T_Inv(Env.getCtx(), T_Inv_ID, trxName);
        for (int i = 0; i < miniTable.getRowCount(); i++)
        {
            if (((Boolean)miniTable.getValueAt(i, 0)).booleanValue())
            {
                BigDecimal Qty = (BigDecimal)miniTable.getValueAt(i, 7);              //  5- Qty
                
                if(Qty.signum()!=1) {
                	continue;
                }
                X_T_InvLine InvLine = new X_T_InvLine(Env.getCtx(), 0, trxName);
                int m_product_id=(Integer)miniTable.getValueAt(i, 1);
                int C_UOM_id=(Integer)miniTable.getValueAt(i, 3);
                InvLine.setAD_Org_ID(inv.getAD_Org_ID());
                InvLine.setM_Product_ID(m_product_id);
                InvLine.setC_UOM_ID(C_UOM_id);
                InvLine.setQty(Qty);
                InvLine.setIsActive(true);
                InvLine.setLine(i*10);
                InvLine.setT_Inv_ID(T_Inv_ID);
                if (!InvLine.save())
                {
                    throw new IllegalStateException("Could not create Pre Shipment Details (Bill Of Lading Details) Line");
                }
            }
        }
        return true;
	}
	
	protected Vector<String> getOISColumnNames()
	{
		//  Header Info
        Vector<String> columnNames = new Vector<String>(7);
        columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
        columnNames.add(Msg.translate(Env.getCtx(), "Product_ID"));
        columnNames.add(Msg.translate(Env.getCtx(), "M_Product_ID"));
        columnNames.add(Msg.translate(Env.getCtx(), "Unit_ID"));
        columnNames.add(Msg.translate(Env.getCtx(), "Unit"));
        columnNames.add(Msg.translate(Env.getCtx(), "PO Quantity"));
        columnNames.add(Msg.translate(Env.getCtx(), "BOL Qty"));
        columnNames.add(Msg.getElement(Env.getCtx(), "Qty", false));
        

	    return columnNames;
	}
}
