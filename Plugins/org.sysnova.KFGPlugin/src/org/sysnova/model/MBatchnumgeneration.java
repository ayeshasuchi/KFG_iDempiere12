package org.compiere.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.compiere.model.X_T_Batch_num_generation;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MBatchnumgeneration extends X_T_Batch_num_generation{

	public MBatchnumgeneration(Properties ctx, int T_Batch_num_generation_ID, String trxName) {
		super(ctx, T_Batch_num_generation_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MBatchnumgeneration(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	
	/**
	 * 	Before Save
	 *	@param newRecord new
	 *	@return true/false
	 */
	protected boolean beforeSave (boolean newRecord)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int serialNumber=0;
		String BatchNo="";
		int serial = getserial();
		if(serial==0) {
			try{
				String sql_chk = "select COALESCE(max(serial),0) from T_Batch_num_generation where breed='"+getbreed()
						+ "' and isActive='Y' and AD_Client_ID="+AD_Client_ID;
				
				PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
				ResultSet rs1 = pstmt1.executeQuery();
				while (rs1.next())
				{
					serialNumber=rs1.getInt(1);
				}
				rs1.close();
				pstmt1.close();
			}
			catch (SQLException e1)
			{
				log.log(Level.SEVERE,"", e1);
			}
			serialNumber++;
			BatchNo=""+getbreed();
			if(serialNumber<10) {
				BatchNo=BatchNo+"-00"+serialNumber;
			}
			else if(serialNumber<100) {
				BatchNo=BatchNo+"-0"+serialNumber;
			}
			else {
				BatchNo=BatchNo+"-"+serialNumber;
			}

			Date date = new Date(getStartDate().getTime());
			DateFormat f = new SimpleDateFormat("MM/dd/yyyy");
			String d = f.format(date);
			BatchNo=BatchNo+"_"+d;
			setBatchNo(BatchNo);
			setserial(serialNumber);
		}
		else {
			BatchNo=getBatchNo();
			String[] arrOfStr = BatchNo.split("_", 2);
			String BreedDate=arrOfStr[0];
			String date=arrOfStr[1];
			String previousBreed=getbreed();
			String[] arrOfBDate = BreedDate.split("-", 2);
			String Breed=arrOfBDate[0];
			if(Breed.compareTo(previousBreed)==0) {// just update Date
				Date date1 = new Date(getStartDate().getTime());
				DateFormat f = new SimpleDateFormat("MM/dd/yyyy");
				String d = f.format(date1);
				BatchNo=BreedDate+"_"+d;
				setBatchNo(BatchNo);
				setserial(serial);
			}
			else {
				try{
					String sql_chk = "select COALESCE(max(serial),0) from T_Batch_num_generation where breed='"+getbreed()
							+ "' and isActive='Y' and AD_Client_ID="+AD_Client_ID;
					
					PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
					ResultSet rs1 = pstmt1.executeQuery();
					while (rs1.next())
					{
						serialNumber=rs1.getInt(1);
					}
					rs1.close();
					pstmt1.close();
				}
				catch (SQLException e1)
				{
					log.log(Level.SEVERE,"", e1);
				}
				serialNumber++;
				BatchNo=""+getbreed();
				if(serialNumber<10) {
					BatchNo=BatchNo+"-00"+serialNumber;
				}
				else if(serialNumber<100) {
					BatchNo=BatchNo+"-0"+serialNumber;
				}
				else {
					BatchNo=BatchNo+"-"+serialNumber;
				}

				Date date1 = new Date(getStartDate().getTime());
				DateFormat f = new SimpleDateFormat("MM/dd/yyyy");
				String d = f.format(date1);
				BatchNo=BatchNo+"_"+d;
				setBatchNo(BatchNo);
				setserial(serialNumber);
			}
		}
		
		
		
		
		
		
		return true;
		
	}
}





