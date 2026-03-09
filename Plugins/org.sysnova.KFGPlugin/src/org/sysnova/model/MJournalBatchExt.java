package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MJournalBatch;
import org.compiere.process.DocAction;
import org.compiere.util.Env;

public class MJournalBatchExt extends MJournalBatch{

	public MJournalBatchExt(Properties ctx, int GL_JournalBatch_ID, String trxName) {
		super(ctx, GL_JournalBatch_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	
	public MJournalBatchExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	@Override
	public String completeIt()
	{
		/*
		 * @author Rifat Sysnova
		 * @version $Id: MJournalBatch.java,v 1.3 2012/07/17 00:51:03 $
		 * @This code for not complete JournalBatch process 
		 *  when Total Credit and Total Dedit amount not equal
		 */
		
		
		BigDecimal TotalDr = Env.ZERO;
		BigDecimal TotalCr = Env.ZERO;	
		TotalDr = getTotalDr();
		TotalCr = getTotalCr();	
		
		BigDecimal a= TotalDr.subtract(TotalCr);
		System.out.println(TotalCr);
		System.out.println(TotalDr);
		System.out.println(a);
		
		if (TotalDr.compareTo(TotalCr)==0)
		{}else 
		{
			System.out.println(getTotalCr());
			System.out.println(getTotalDr());
			m_processMsg = "@Total Credit and Total Dedit amount not equal.@";
			return DocAction.STATUS_Invalid;
		}
		///end rifat
		
		return super.completeIt();
	}
	
}
