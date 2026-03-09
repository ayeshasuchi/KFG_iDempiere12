/**
 *
 */
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;

import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 * @author hengsin
 *
 */
public class ProcessedOnValidator implements ModelValidator {

	private static final String PROCESSED_ON = "ProcessedOn";
	private int		m_AD_Client_ID = -1;

	/* (non-Javadoc)
	 * @see org.compiere.model.ModelValidator#docValidate(org.compiere.model.PO, int)
	 */
	public String docValidate(PO po, int timing) 
	{
		//Called in completeIt
		System.out.println("ProcessedOnValidator.java =====  docValidate:::: timing:"+timing);
		//TIMING_BEFORE_PREPARE = 1;
		//TIMING_AFTER_PREPARE = 8;
		//TIMING_BEFORE_COMPLETE = 7;
		//TIMING_AFTER_COMPLETE = 9;
		if (timing == TIMING_AFTER_COMPLETE) //9
		{
			System.out.println("ProcessedOnValidator.java =====  docValidate:::: TIMING_AFTER_COMPLETE");
			if (po.get_ColumnIndex("Processed") >= 0 && po.get_ColumnIndex(PROCESSED_ON) >= 0) {
				//get current time from db
				//Timestamp ts = DB.getSQLValueTS(null, "SELECT SysDate FROM Dual");
				//po.set_Value("ProcessedDate", ts);
				//Yvonne 10/04/2009: set ProcessedDate in nanoseconds instead of Date/Time
				Timestamp ts = DB.getSQLValueTS(null, "SELECT current_timestamp FROM Dual");
				long mili = ts.getTime();
				int nano = ts.getNanos();
				double value = Double.parseDouble(Long.toString(mili) + "." + Integer.toString(nano));
				BigDecimal value2 = new BigDecimal(value);
				po.set_Value(PROCESSED_ON, value2);
				System.out.println("ProcessedOnValidator.java =====  docValidate:::: TIMING_AFTER_COMPLETE Savinggg value2"+value2);
				//
				po.save();
				String tableName=po.get_TableName();
				if(tableName.equals("C_Invoice"))
				{
					updateMatchRecords(po);
				}
			}
		}
		return null;
	}

	/* (non-Javadoc)
	 * @see org.compiere.model.ModelValidator#getAD_Client_ID()
	 */
	public int getAD_Client_ID() {
		return m_AD_Client_ID;
	}

	/* (non-Javadoc)
	 * @see org.compiere.model.ModelValidator#initialize(org.compiere.model.ModelValidationEngine, org.compiere.model.MClient)
	 */
	public void initialize(ModelValidationEngine engine, MClient client) 
	{
		System.out.println("ProcessedOnValidator.java =====  initialize:::: ");
		if (client != null)
			m_AD_Client_ID = client.getAD_Client_ID();

		engine.addDocValidate(X_C_Invoice.Table_Name, this);
		engine.addDocValidate(X_C_AllocationHdr.Table_Name, this);
		engine.addDocValidate(X_C_Cash.Table_Name, this);
		engine.addDocValidate(X_C_BankStatement.Table_Name, this);
		engine.addDocValidate(X_C_Order.Table_Name, this);
		engine.addDocValidate(X_C_Payment.Table_Name, this);
		engine.addDocValidate(X_M_InOut.Table_Name, this);
		engine.addDocValidate(X_M_Inventory.Table_Name, this);
		engine.addDocValidate(X_M_Movement.Table_Name, this);
		engine.addDocValidate(X_M_Production.Table_Name, this);
		engine.addDocValidate(X_GL_Journal.Table_Name, this);
		engine.addDocValidate(X_M_Requisition.Table_Name, this);

		//no docstatus
		engine.addModelChange(X_M_MatchInv.Table_Name, this);
		engine.addModelChange(X_M_MatchPO.Table_Name, this);
		engine.addModelChange(X_C_ProjectIssue.Table_Name, this);
	}

	/* (non-Javadoc)
	 * @see org.compiere.model.ModelValidator#login(int, int, int)
	 */
	public String login(int AD_Org_ID, int AD_Role_ID, int AD_User_ID) {
		return null;
	}

	/* (non-Javadoc)
	 * @see org.compiere.model.ModelValidator#modelChange(org.compiere.model.PO, int)
	 */
	public String modelChange(PO po, int type) throws Exception 
	{
		System.out.println("ProcessedOnValidator.java =====  modelChange:::: type::"+type);
		System.out.println("ProcessedOnValidator.java =====  modelChange:::: po.get_ColumnIndex('Processed')::"+po.get_ColumnIndex("Processed")+"po.get_ColumnIndex(PROCESSED_ON)::"+po.get_ColumnIndex(PROCESSED_ON));
		Object a=po.get_Value("Processed");
		System.out.println("ProcessedOnValidator.java =====  modelChange:::: a:::"+a);
		boolean isProcessed=isProcessed(a);
		System.out.println("ProcessedOnValidator.java =====  modelChange:::: isProcessed:::"+isProcessed);

		if (po.get_ColumnIndex("Processed") >= 0 && po.get_ColumnIndex(PROCESSED_ON) >= 0) 
		{
			System.out.println("ProcessedOnValidator.java =====  modelChange:::: if po.get_ColumnIndex('Processed') >= 0 && po.get_ColumnIndex(PROCESSED_ON) >= 0");
			String tableName=po.get_TableName();
			
			System.out.println("ProcessedOnValidator.java =====  modelChange:::: tableName::"+tableName);
			System.out.println("ProcessedOnValidator.java =====  modelChange:::: po.get_WhereClause(true)::"+po.get_WhereClause(true));
			//model change type
			//CHANGETYPE_NEW = 1;
			//TYPE_BEFORE_CHANGE = 2;
			//TYPE_AFTER_NEW = 4;		
			//TYPE_AFTER_CHANGE = 5;	
			if (type == TYPE_AFTER_NEW) //4
			{
				System.out.println("ProcessedOnValidator.java =====  modelChange:::: if po.get_ColumnIndex('Processed') >= 0 && po.get_ColumnIndex(PROCESSED_ON) >= 0 TYPE_AFTER_NEW");
				System.out.println("ProcessedOnValidator.java =====  modelChange:::: po.get_Value('Processed')::"+po.get_Value("Processed"));
				if ("Y".equals(po.get_Value("Processed")))
				//if (isProcessed) // Muntasim Change 03 June 10
				{
					System.out.println("ProcessedOnValidator.java =====  modelChange:::: if po.get_ColumnIndex('Processed') >= 0 && po.get_ColumnIndex(PROCESSED_ON) >= 0 TYPE_AFTER_NEW  IF 'Y'.equals(po.get_Value('Processed')) && po.get_Value(PROCESSED_ON");
					//get current time from db
					Timestamp ts = DB.getSQLValueTS(null, "SELECT current_timestamp FROM Dual");
					long mili = ts.getTime();
					int nano = ts.getNanos();
					double value = Double.parseDouble(Long.toString(mili) + "." + Integer.toString(nano));
					BigDecimal value2 = new BigDecimal(value);
					po.set_Value(PROCESSED_ON, value2);
					System.out.println("ProcessedOnValidator.java =====  modelChange:::: po.save() TYPE_AFTER_NEW");
					po.save();
				}
				else
				{
					System.out.println("ProcessedOnValidator.java =====  modelChange:::: po.get_Value('Processed') NOT EQUALS Y ::"+po.get_Value("Processed"));
				}
			} 
			else if (type == TYPE_AFTER_CHANGE) //5
			{
				System.out.println("ProcessedOnValidator.java =====  modelChange:::: if po.get_ColumnIndex('Processed') >= 0 && po.get_ColumnIndex(PROCESSED_ON) >= 0 TYPE_AFTER_CHANGE");
				System.out.println("ProcessedOnValidator.java =====  modelChange:::: po.get_Value('Processed')::"+po.get_Value("Processed")+"===po.get_Value(PROCESSED_ON)::"+po.get_Value(PROCESSED_ON));
				if ("Y".equals(po.get_Value("Processed")) && po.get_Value(PROCESSED_ON) == null)
				//if (isProcessed && po.get_Value(PROCESSED_ON) == null) //Muntasim 03 June 10
				{
					System.out.println("ProcessedOnValidator.java =====  modelChange:::: if po.get_ColumnIndex('Processed') >= 0 && po.get_ColumnIndex(PROCESSED_ON) >= 0 TYPE_AFTER_CHANGE  IF 'Y'.equals(po.get_Value('Processed')) && po.get_Value(PROCESSED_ON");
					//get current time from db
					Timestamp ts = DB.getSQLValueTS(null, "SELECT current_timestamp FROM Dual");
					long mili = ts.getTime();
					int nano = ts.getNanos();
					double value = Double.parseDouble(Long.toString(mili) + "." + Integer.toString(nano));
					BigDecimal value2 = new BigDecimal(value);
					po.set_Value(PROCESSED_ON, value2);
					System.out.println("ProcessedOnValidator.java =====  modelChange:::: po.save() TYPE_AFTER_CHANGE value2::"+value2);
					po.save();
				}
			}
		}
		return null;
	}
	
	
	public boolean isProcessed (Object a1) 
	{
		Object oo = a1;
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	
	public void updateMatchRecords(PO po) 
	{
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql="";
		ArrayList m_poList=new ArrayList();
		ArrayList m_invList=new ArrayList();
		try
		{
			String mpo_id="";
			String minv_id="";
			sql="" +
					" select "+ 
					"   m_matchinv_id,M_MatchPO_id " +
					" 	from " +
					" 	c_invoiceline il" +
					" 	join m_matchinv minv on (il.c_invoiceline_id = minv.c_invoiceline_id )" +
					" 	join M_MatchPO mpo on (il.c_invoiceline_id = mpo.c_invoiceline_id )" +
					" 	where " +
					 po.get_WhereClause(true) +
					" 	order by 1" 
					;
				System.out.println("sql::"+sql);
				pstmt = DB.prepareStatement (sql.toString(), null);
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					mpo_id=rs.getString(1);
					minv_id=rs.getString(2);
					m_poList.add(mpo_id);
					m_invList.add(minv_id);
				}
				
				for(int i = 0; i < m_poList.size(); i++) 
				{
					mpo_id= (String)m_poList.get(i);
					Timestamp ts = DB.getSQLValueTS(null, "SELECT current_timestamp FROM Dual");
					long mili = ts.getTime();
					int nano = ts.getNanos();
					double value = Double.parseDouble(Long.toString(mili) + "." + Integer.toString(nano));
					BigDecimal value2 = new BigDecimal(value);
					sql="" +
							"UPDATE " +
							"M_MatchPO " +
							"SET processedon= "+value2+" ," +
							" Updated=SysDate," +
							" UpdatedBy=" +po.getUpdatedBy()+
							" WHERE M_MatchPO_ID="+mpo_id;
					System.out.println("sql::"+sql);
					int no = DB.executeUpdate (sql, null);
				}

				for(int i = 0; i < m_invList.size(); i++) 
				{
					minv_id= (String)m_invList.get(i);
					Timestamp ts = DB.getSQLValueTS(null, "SELECT current_timestamp FROM Dual");
					long mili = ts.getTime();
					int nano = ts.getNanos();
					double value = Double.parseDouble(Long.toString(mili) + "." + Integer.toString(nano));
					BigDecimal value2 = new BigDecimal(value);
					sql="" +
							"UPDATE " +
							"M_MatchInv " +
							"SET processedon= "+value2+" ," +
							" Updated=SysDate," +
							" UpdatedBy=" +po.getUpdatedBy()+
							" WHERE M_MatchInv_ID="+minv_id;
					System.out.println("sql::"+sql);
					int no = DB.executeUpdate (sql, null);
				}

		}		
		catch (Exception e)
		{
			System.out.println("Ex"+e.getMessage());
		}
		finally 
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
	}

}
