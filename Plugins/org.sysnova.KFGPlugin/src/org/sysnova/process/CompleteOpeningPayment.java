package org.eevolution.process;
//org.eevolution.process.CompleteOpeningPayment
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.logging.*;

import org.compiere.model.*;
import org.compiere.process.DocAction;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Trx;

/**
 * 
 * @author Nurul Asad @ Sysnova
 * Version 1.0
 *
 */


public class CompleteOpeningPayment extends SvrProcess
{
	public static final String ACTION_Complete = "CO";
	
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (translated text)
	 *  @throws Exception if not successful
	 */
	protected String doIt () throws Exception
	{
		int updated = 0;
		Trx trx = Trx.get(Trx.createTrxName("Pay_CO_"), true);
		
		String sql = "SELECT C_Payment_ID " +
				" FROM C_Payment p " +
				" WHERE AD_Client_ID = 1000000 " +
				" AND AD_Org_ID = 1000000 " +
				" AND C_BankAccount_ID=1000084 " +
				" AND C_DocType_ID=1000008 " +
				" AND DateAcct = '2009-02-01' " +
				" AND DocStatus = 'DR'";
		
		System.out.println("Sql="+sql);
		
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int C_Payment_ID = rs.getInt("C_Payment_ID");
				if (C_Payment_ID > 0)
				{
					//	complete Payment
					MPayment m_payment = new MPayment (getCtx(),C_Payment_ID,trx.getTrxName());
					
					if (m_payment == null)
						return "@Error@: No Invoice";
					
					m_payment.setDocAction(ACTION_Complete);
					m_payment.processIt(ACTION_Complete);
					if(m_payment.save())
					{	
						updated++;
					}
					m_payment = null;
						
					if(!trx.commit())
					{
						log.warning("Error in trx commit");
					}
					
				}
				
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
			if(!trx.close())
			{
				{
					log.warning("Error in trx close");
				}
			}
			trx = null;
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		finally
		{
			
		}
		return " "+updated+" Payment Completed";
	}	
		
}
