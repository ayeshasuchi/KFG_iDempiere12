package org.compiere.model;

/************************************************************
 * 
 *  validation for user Role
 *	@author RifatHim 
 *	@Date 21/11/2012
 *	@Note *p=Power , *sp=Superpower
 *
 ************************************************************/

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.logging.Level;

import org.compiere.util.DB;
import org.compiere.util.Env;

public class validation {
	
	private static char ThirdLastAlphabate='*';
	private static char lastAlphabate='p';
	private static char ThirdLastAlphabateforsp='*';
	private static char SecondLastAlphabateforsp='s';
	private static char LastAlphabateforsp='p';
	private static int daysPreviousfor_all_User=-2;//Request From MR. Reza to change in 7 Days from 14
	private static int daysPreviousfor_p_User=-14;
	private static int daysFuture=0;
	private static char ThirdLastAlphabateforHp='*';
	private static char SecondLastAlphabateforHp='h';
	private static char LastAlphabateforHp='p';
	private static char ThirdLastAlphabateforpe='*';
	private static char SecondLastAlphabateforpe='p';
	private static char LastAlphabateforpe='e';
	private static int daysPreviousfor_pe_User=-182;

	
	
	/**
	 *  Get current DocStatus Value.
	 *	@author Rifat Him 21/11/2012
	 * 	check superPoweruser or not
	 * 	if not superPower user check DocStatus.if DocStatus 'CO' then return false
	 *  They cannot done any other activity like Void,re-active,close,reverse
	 */
	public static Boolean validate (String getDocStatus)
	{
		/*
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		int lenth=AD_Role_Name.length();
		char role_Namelast3 = AD_Role_Name.charAt(lenth-3),
				role_Namelast2 = AD_Role_Name.charAt(lenth-2),
				role_Namelast1 = AD_Role_Name.charAt(lenth-1);
		if((role_Namelast3==ThirdLastAlphabateforsp && role_Namelast2==SecondLastAlphabateforsp)&&(role_Namelast1==LastAlphabateforsp)){
			return true;
		}
		else if((role_Namelast3==ThirdLastAlphabateforHp && role_Namelast2==SecondLastAlphabateforHp)&&(role_Namelast1==LastAlphabateforHp)){
			return true;
		}
		else
		{
			if (getDocStatus.equals("CO"))
			{
				return false;
			}	
		}
		*/
			int AD_Role_Id=Env.getContextAsInt(Env.getCtx(), "#AD_Role_ID");

	        Boolean allaccess=false;
	        Boolean isreverseaccess=false;

	        StringBuffer sql = new StringBuffer("");
			sql.append("select coalesce(backdays,0),coalesce(dayscurrentmonth,0),coalesce(previousmonth,0)," +
					" allaccess,isreverseaccess,fullaccess" +
					" from AD_Role " +
					" Where AD_Role_ID="+AD_Role_Id);
			try
			{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next())
					{
				        allaccess=rs.getBoolean(4);
				        isreverseaccess=rs.getBoolean(5);
					}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				return false;
			}
			if(allaccess || isreverseaccess){
				return true;
			}
			
			if (!getDocStatus.equals("CO"))
			{
				return true;
			}
			return false;

	}
	/**
	 *  Get Account Date Value.
	 *	@return false when daysPreviousfor_all_User<date<=daysFuture or true message
	 *	@author Rifat Him 21/11/2012
	 * 	check HQ user or not
	 * 	if not HQ user they can not entry any data which before 15 days from Today
	 * 
	 */
	 
	public static Boolean userValidationDays (Timestamp DateAcct)
	{
		int AD_Role_Id=Env.getContextAsInt(Env.getCtx(), "#AD_Role_ID");
        
		/**
		 * Rifat adde 4 nov 2018 
		 * set all user access  at Dinamic stage
		 * dicision make by Reza vai, Shohorav bai, Moin sir and Rifat
		 */
		
    	
    	
    	/*************************All value set in ad_role table/ Role Window*******************************************************************
    	 * a) Normal user(Back days Accsss)
    	 * 				set column "backdays" =2
    	 * 				For Complete		: means user get access Today and back 2 days
      	 * b) user(Which have dayscurrentmonth=10 )
      	 * 
      	 * 			1) if Today 10 Mar 2015 
      	 * 				For Complete 		: get access 1-10 date of this month in
    	 *
    	 * c) user(Which have dayscurrentmonth=10 and previousmonth=1)
    	 *			1) if Today 10 Mar 2015 
    	 * 				For Complete 		: get access only last month in the following 10 days
    	 * 
    	 * 			2) if Today 11 Mar 2015 
    	 * 				For Complete 		: get access only current month 1-10 date 
    	 * 
    	 * d) Super user(allaccess=true)
    	 * 				For Complete 		: all access
    	 * 				For Reverse & Void  : all access
    	 * 
    	 * e) user(previousmonth=2  and Previous Month Full Access=true)
    	 * 			1) if Today 10 Mar 2015 
    	 * 				For Complete 		: get access only jan 2018 Date 1-31
    	 * 
    	 * f) user(isreverseaccess=true)
    	 * 			For Complete		: means user get access for complete ,reverse, void,close
    	 * 
    	 ********************************************************************************************/
		
		
		BigDecimal futuredays=Env.ZERO;
        BigDecimal backdays=Env.ZERO;
        BigDecimal dayscurrentmonth=Env.ZERO;
        BigDecimal previousmonth=Env.ZERO;
        Boolean allaccess=false;
        Boolean isreverseaccess=false;
        Boolean fullaccess=false;
        boolean accessFound=false;
        StringBuffer sql = new StringBuffer("");
		sql.append("select coalesce(backdays,0),coalesce(dayscurrentmonth,0),coalesce(previousmonth,0)," +
				" allaccess,isreverseaccess,fullaccess" +
				" from AD_Role " +
				" Where AD_Role_ID="+AD_Role_Id);
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					backdays=rs.getBigDecimal(1);
			        dayscurrentmonth=rs.getBigDecimal(2);
			        previousmonth=rs.getBigDecimal(3);
			        allaccess=rs.getBoolean(4);
			        isreverseaccess=rs.getBoolean(5);
			        fullaccess=rs.getBoolean(6);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			return false;
		}
		Timestamp todayConvert1= new Timestamp(System.currentTimeMillis());
		todayConvert1.setHours(00);
		todayConvert1.setMinutes(00);
		todayConvert1.setNanos(00);
		todayConvert1.setSeconds(00);
		DateAcct.setHours(00);
		DateAcct.setMinutes(00);
		DateAcct.setNanos(00);
		DateAcct.setSeconds(00);
	    long DateAcctYear1 = DateAcct.getTime();
	    long todayConvertYear1  = todayConvert1.getTime();
		long days1 = (DateAcctYear1-todayConvertYear1)/ (24 * 60 * 60 * 1000);
		BigDecimal DAYS1 = new BigDecimal(days1);
		if(DAYS1.compareTo(futuredays)>0)// future date entry not allow
		{
			return false;
		}
		if(allaccess){
			return true;
		}
		if(backdays.signum()!=-1){
			Timestamp todayConvert= new Timestamp(System.currentTimeMillis());
			todayConvert.setHours(00);
			todayConvert.setMinutes(00);
			todayConvert.setNanos(00);
			todayConvert.setSeconds(00);
			DateAcct.setHours(00);
			DateAcct.setMinutes(00);
			DateAcct.setNanos(00);
			DateAcct.setSeconds(00);
		    long DateAcctYear = DateAcct.getTime();
		    long todayConvertYear  = todayConvert.getTime();
			long days = (DateAcctYear-todayConvertYear)/ (24 * 60 * 60 * 1000);
			BigDecimal DAYS = new BigDecimal(days);
			DAYS=DAYS.abs();
			if(DAYS.compareTo(backdays)!=1)
			{
				return true;
			}
		}
		if(dayscurrentmonth.signum()!=0)
		{
			Timestamp todayConvert= new Timestamp(System.currentTimeMillis());
			todayConvert.setHours(00);
			todayConvert.setMinutes(00);
			todayConvert.setNanos(00);
			todayConvert.setSeconds(00);
			
			Calendar cal10thDay = Calendar.getInstance();
			//cal10thDay.set(Calendar.DATE, 10);
			int dayscurrentmonthIntVal=Integer.valueOf(dayscurrentmonth.intValue());
			cal10thDay.set(Calendar.DATE, dayscurrentmonthIntVal);
			cal10thDay.set(Calendar.AM_PM, 0);
			cal10thDay.set(Calendar.HOUR, 0);
			cal10thDay.set(Calendar.MINUTE, 0);
			cal10thDay.set(Calendar.SECOND, 0);
			Date DateOf10thDay = cal10thDay.getTime();
			
			DateAcct.setHours(00);
			DateAcct.setMinutes(00);
			DateAcct.setNanos(00);
			DateAcct.setSeconds(00);

			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.MONTH, 0);
			cal.set(Calendar.DATE, 1);
			cal.set(Calendar.AM_PM, 0);
			cal.set(Calendar.HOUR, 0);
			cal.set(Calendar.MINUTE, 0);
			cal.set(Calendar.SECOND, 0);
			cal.set(Calendar.MILLISECOND, 0);
			Date firstDateOfthisMonth = cal.getTime();
			
			//date 5th nov, get 1-10 access in current moth
			if(DateAcct.compareTo(DateOf10thDay)!=1){ 
				if(DateAcct.compareTo(firstDateOfthisMonth)!=-1 ){
					return true;
				}
			}
			//date 15th nov, get 1-15 access in current month full access if have previous moth access
			if(previousmonth.signum()!=0)
				if(DateAcct.compareTo(DateOf10thDay)==1){
					if(DateAcct.compareTo(firstDateOfthisMonth)!=-1 ){
						if(todayConvert.compareTo(DateAcct)!=-1){
							return true;
						}
						
					}
				}
			//System.out.println("(todayConvert.compareTo(DateOf10thDay)======"+(todayConvert.compareTo(DateOf10thDay)));
			if(todayConvert.compareTo(DateOf10thDay)!=1){
				if(DateAcct.compareTo(DateOf10thDay)!=1){
					if(previousmonth.signum()!=0){
						Calendar monthcal = Calendar.getInstance();
						int previousmonthAccess=Integer.valueOf(previousmonth.intValue());
						
						monthcal.add(Calendar.MONTH, -previousmonthAccess);
						monthcal.set(Calendar.DATE, 1);
						monthcal.set(Calendar.AM_PM, 0);
						monthcal.set(Calendar.HOUR, 0);
						monthcal.set(Calendar.MINUTE, 0);
						monthcal.set(Calendar.SECOND, 0);
						monthcal.set(Calendar.MILLISECOND, 0);
						Date firstDateOfPreviousMonth = monthcal.getTime();
						
						if(DateAcct.compareTo(firstDateOfPreviousMonth)>=0 ){
							return true;
						}
					}
				}
			}
			
		}
		if(fullaccess){
			if(previousmonth.signum()!=0){
				Calendar monthcal = Calendar.getInstance();
				int previousmonthAccess=Integer.valueOf(previousmonth.intValue());
				
				monthcal.add(Calendar.MONTH, -previousmonthAccess);
				monthcal.set(Calendar.DATE, 1);
				monthcal.set(Calendar.AM_PM, 0);
				monthcal.set(Calendar.HOUR, 0);
				monthcal.set(Calendar.MINUTE, 0);
				monthcal.set(Calendar.SECOND, 0);
				monthcal.set(Calendar.MILLISECOND, 0);
				Date firstDateOfPreviousMonth = monthcal.getTime();
				
				Calendar monthcalpuls = Calendar.getInstance();
				int previousmonthplusoneMonth=Integer.valueOf(previousmonth.intValue());
				previousmonthplusoneMonth=previousmonthplusoneMonth-1;
				monthcalpuls.add(Calendar.MONTH, -previousmonthplusoneMonth);
				monthcalpuls.set(Calendar.DATE, 1);
				monthcalpuls.set(Calendar.AM_PM, 0);
				monthcalpuls.set(Calendar.HOUR, 0);
				monthcalpuls.set(Calendar.MINUTE, 0);
				monthcalpuls.set(Calendar.SECOND, 0);
				monthcalpuls.set(Calendar.MILLISECOND, 0);
				Date firstDateOfmonthcalpuls = monthcalpuls.getTime();
				
				if(DateAcct.compareTo(firstDateOfPreviousMonth)!=-1)
				{
					if(DateAcct.compareTo(firstDateOfmonthcalpuls)==-1){
						return true;
					}
				}
			}
		}
		
		if(!accessFound){
			Timestamp todayConvert= new Timestamp(System.currentTimeMillis());
			todayConvert.setHours(00);
			todayConvert.setMinutes(00);
			todayConvert.setNanos(00);
			todayConvert.setSeconds(00);
		
			
			DateAcct.setHours(00);
			DateAcct.setMinutes(00);
			DateAcct.setNanos(00);
			DateAcct.setSeconds(00);
			if(DateAcct.compareTo(todayConvert)==0 ){
				return true;
			}
		}
		
		
		/*
		
        int lenth=AD_Role_Name.length();
		char role_Namelast3 = AD_Role_Name.charAt(lenth-3),
				role_Namelast2 = AD_Role_Name.charAt(lenth-2),
				role_Namelast1 = AD_Role_Name.charAt(lenth-1);
		if((role_Namelast3==ThirdLastAlphabateforsp && role_Namelast2==SecondLastAlphabateforsp)&&(role_Namelast1==LastAlphabateforsp)){
			return true;
		}
		else if((role_Namelast3==ThirdLastAlphabateforHp && role_Namelast2==SecondLastAlphabateforHp)&&(role_Namelast1==LastAlphabateforHp)){
			
			Timestamp todayConvert= new Timestamp(System.currentTimeMillis());
			todayConvert.setHours(00);
			todayConvert.setMinutes(00);
			todayConvert.setNanos(00);
			todayConvert.setSeconds(00);
			
			Calendar cal10thDay = Calendar.getInstance();
			cal10thDay.set(Calendar.DATE, 10);
			cal10thDay.set(Calendar.AM_PM, 0);
			cal10thDay.set(Calendar.HOUR, 0);
			cal10thDay.set(Calendar.MINUTE, 0);
			cal10thDay.set(Calendar.SECOND, 0);
			Date DateOf10thDay = cal10thDay.getTime();
			
			DateAcct.setHours(00);
			DateAcct.setMinutes(00);
			DateAcct.setNanos(00);
			DateAcct.setSeconds(00);

			if(DateAcct.compareTo(DateOf10thDay)!=1 && todayConvert.compareTo(DateOf10thDay)!=1){

				Calendar cal = Calendar.getInstance();
				cal.add(Calendar.MONTH, -1);
				cal.set(Calendar.DATE, 1);
				cal.set(Calendar.AM_PM, 0);
				cal.set(Calendar.HOUR, 0);
				cal.set(Calendar.MINUTE, 0);
				cal.set(Calendar.SECOND, 0);
				cal.set(Calendar.MILLISECOND, 0);
				
				Date firstDateOfPreviousMonth = cal.getTime();
				System.out.println("----------- cal.getTime()  "+cal.getTime()+"  firstDateOfPreviousMonth "+ firstDateOfPreviousMonth+"  ====   "+DateAcct.compareTo(firstDateOfPreviousMonth));
				if(DateAcct.compareTo(firstDateOfPreviousMonth)==-1 ){
					return false;
				}
			}
			else
			{
				Calendar cal = Calendar.getInstance();
				cal.set(Calendar.DATE, 1);
				cal.set(Calendar.AM_PM, 0);
				cal.set(Calendar.HOUR, 0);
				cal.set(Calendar.MINUTE, 0);
				cal.set(Calendar.SECOND, 0);
				cal.set(Calendar.MILLISECOND, 0);
				Date firstDateOfMonth = cal.getTime();
				if(DateAcct.compareTo(firstDateOfMonth)==-1){
					return false;
				}
			}
			
			return true;
		}
		else if((role_Namelast3==ThirdLastAlphabateforpe && role_Namelast2==SecondLastAlphabateforpe)&&(role_Namelast1==LastAlphabateforpe)){
			Timestamp todayConvert= new Timestamp(System.currentTimeMillis());
			todayConvert.setHours(00);
			todayConvert.setMinutes(00);
			todayConvert.setNanos(00);
			todayConvert.setSeconds(00);
			DateAcct.setHours(00);
			DateAcct.setMinutes(00);
			DateAcct.setNanos(00);
			DateAcct.setSeconds(00);
		    long DateAcctYear = DateAcct.getTime();
		    long todayConvertYear  = todayConvert.getTime();
			long days = (DateAcctYear-todayConvertYear)/ (24 * 60 * 60 * 1000);
			if(days<daysPreviousfor_pe_User||days>daysFuture)
			{
				return false;
			}
		}//end Rifat Added 22 Aug 2016
		else if((role_Namelast2==ThirdLastAlphabate)&&(role_Namelast1==lastAlphabate))
		{
			Timestamp todayConvert= new Timestamp(System.currentTimeMillis());
			todayConvert.setHours(00);
			todayConvert.setMinutes(00);
			todayConvert.setNanos(00);
			todayConvert.setSeconds(00);
			DateAcct.setHours(00);
			DateAcct.setMinutes(00);
			DateAcct.setNanos(00);
			DateAcct.setSeconds(00);
		    long DateAcctYear = DateAcct.getTime();
		    long todayConvertYear  = todayConvert.getTime();
			long days = (DateAcctYear-todayConvertYear)/ (24 * 60 * 60 * 1000);
			if(days<daysPreviousfor_p_User||days>daysFuture)
			{
				return false;
			}
		}
		else
		{
			Timestamp todayConvert= new Timestamp(System.currentTimeMillis());
			todayConvert.setHours(00);
			todayConvert.setMinutes(00);
			todayConvert.setNanos(00);
			todayConvert.setSeconds(00);
			DateAcct.setHours(00);
			DateAcct.setMinutes(00);
			DateAcct.setNanos(00);
			DateAcct.setSeconds(00);
		    long DateAcctYear = DateAcct.getTime();
		    long todayConvertYear  = todayConvert.getTime();
			long days = (DateAcctYear-todayConvertYear)/ (24 * 60 * 60 * 1000);
			if(days<daysPreviousfor_all_User||days>daysFuture)
			{
				return false;
			}
		}
		*/
		return false;
	}
}
