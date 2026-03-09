package org.eevolution.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.MProductCategory;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Msg;


/*
 * @by ayesha
 */

public class MHRDepartment extends X_HR_Department{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MHRDepartment(Properties ctx, int HR_Department_ID, String trxName) {
		super(ctx, HR_Department_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MHRDepartment(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	private static CLogger	s_log	= CLogger.getCLogger (MHRDepartment.class);
	
	/**
	 * 	Before Save
	 *	@param newRecord new
	 *	@return true
	 */
	protected boolean beforeSave (boolean newRecord)
	{
		if (hasLoopInTree()) {
			log.saveError("Error", Msg.getMsg(getCtx(), "DepartmentLoopDetected"));
			return false;
		}
		
		return true;
	}	//	beforeSave

	/**
	 *	Loop detection of product category tree.
	 * @param productCategoryId 
	 * @param newParentCategoryId 
	 *
	 *  @param newParentCategoryId New Parent Category
	 *  @return "" or error message
	 */
	public boolean hasLoopInTree ()
	{
		int deptId = getHR_Department_ID();
		int newParentdeptId = getHR_Department_Parent_ID();
		//	get values
		ResultSet rs = null;
		PreparedStatement pstmt = null;
		String sql = " SELECT HR_Department_ID, HR_Department_Parent_ID FROM HR_Department";
		final Vector<SimpleTreeNode> deptNodes = new Vector<SimpleTreeNode>(100);
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getInt(1) == deptId)
					deptNodes.add(new SimpleTreeNode(rs.getInt(1), newParentdeptId));
				deptNodes.add(new SimpleTreeNode(rs.getInt(1), rs.getInt(2)));
			}
 			if (hasLoop(newParentdeptId, deptNodes, deptId))
				return true;
		} catch (SQLException e) {
			s_log.log(Level.SEVERE, sql, e);
			return true;
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		return false;
	}	//	hasLoopInTree
	

	/**
	 * Recursive search for parent nodes - climbs the to the root.
	 * If there is a circle there is no root but it comes back to the start node.
	 * @param parentCategoryId
	 * @param categories
	 * @param loopIndicatorId
	 * @return
	 */
	private boolean hasLoop(int parentCategoryId, Vector<SimpleTreeNode> categories, int loopIndicatorId) {
		final Iterator<SimpleTreeNode> iter = categories.iterator();
		boolean ret = false;
		while (iter.hasNext()) {
			SimpleTreeNode node = (SimpleTreeNode) iter.next();
			if(node.getNodeId()==parentCategoryId){
				if (node.getParentId()==0) {
					//root node, all fine
					return false;
				}
				if(node.getNodeId()==loopIndicatorId){
					//loop found
					return true;
				}
				ret = hasLoop(node.getParentId(), categories, loopIndicatorId);
			}
		}
		return ret;
	}	//hasLoop
	
	/**
	 * Simple class for tree nodes.
	 * @author Karsten Thiemann, kthiemann@adempiere.org
	 *
	 */
	private static class SimpleTreeNode {
		/** id of the node */
		private int nodeId;
		/** id of the nodes parent */
		private int parentId;

		/**
		 * Constructor.
		 * @param nodeId
		 * @param parentId
		 */
		public SimpleTreeNode(int nodeId, int parentId) {
			this.nodeId = nodeId;
			this.parentId = parentId;
		}

		public int getNodeId() {
			return nodeId;
		}

		public int getParentId() {
			return parentId;
		}
	}
}
