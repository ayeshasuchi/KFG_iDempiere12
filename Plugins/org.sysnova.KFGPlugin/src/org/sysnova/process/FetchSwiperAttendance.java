package org.eevolution.process;

/**
 * 
 * @author Asad
 * 10 November,2009
 * To import the Swiper Attendance data into the Adempiere System
 */
import java.io.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;
import org.compiere.process.SvrProcess;
import org.eevolution.model.X_HR_Daily_Attendance;

public class FetchSwiperAttendance extends SvrProcess
{

	protected void prepare ()
	{
	}	
	protected String doIt () throws Exception
    {
		/** To get the list of file */
		int count = 0;
		File dir = new File("hr_rawfile");
	    
		if(dir.exists() == false)
		{
			return "Invalid location:"+dir.getAbsolutePath();
		}
	    String[] children = dir.list();
	    
	    if (children == null) {
	        // Either dir does not exist or is not a directory
	    	return "@No directory or file@";
	    } 
	    else 
	    {
	    	count = 0;
	        for (int i=0; i<children.length; i++) 
	        {
	            // Get filename of file or directory
	            String filename = children[i];
	            if(filename.startsWith("reco") && filename.endsWith("dat"))
	            {
	            	//String filename = "/u01/reco1112.dat";
	            	filename = dir.toString()+"/"+filename;
	            	BufferedReader input = null;
	            	File file = new File(filename);
	            	
	            	try
	        		{
	        			input = new BufferedReader( new FileReader(file),1 );
	        			String line = null; //not declared within while loop
	        			while (( line = input.readLine()) != null) {
	        				if(line.length() < 5)
	        					break;
	        				line = (String)line.subSequence(1, line.length()-1); //remove the starting " and ending "
	        				StringTokenizer st = new StringTokenizer(line,":");
	        					String l2 =st.nextToken();
	        			         //Token 1 = Node_ID
	        					int Node_ID = Integer.parseInt(l2);
	        					//Token 2 = Badge_ID
	        					l2 =st.nextToken();
	        					String Badge_ID = l2;
	        					
	        					//Token 3 = Date
	        					l2 =st.nextToken();
	        					String Date = l2;
	        					
	        					StringBuffer dateStrig = new StringBuffer("20");
	        					dateStrig.append((String)Date.subSequence(0, 2)+"-");
	        					dateStrig.append((String)Date.subSequence(2, 4)+"-");
	        					dateStrig.append((String)Date.subSequence(4, 6)+" ");//space
	        					
	        					//Token 4 = Time
	        					l2 =st.nextToken();
	        					String Time = l2;
	        					dateStrig.append((String)Time.subSequence(0, 2)+":");
	        					dateStrig.append((String)Time.subSequence(2, 4)+":");
	        					dateStrig.append((String)Time.subSequence(4, 6));
	        					
	        					java.sql.Timestamp date = null; 
	        					/**SimpleDateFormat
	        					 * Symbol   Meaning                 Presentation        Example
	        					 */
	        					/** ------   -------                 ------------        -------
	        			         G        era designator          (Text)              AD
	        			         y        year                    (Number)           1996
	        			         M        month in year           (Text & Number)    July & 07
	        			         d        day in month            (Number)           10
	        			         h        hour in am/pm (1~12)    (Number)           12
	        			         H        hour in day (0~23)      (Number)           0
	        			         m        minute in hour          (Number)           30
	        			         s        second in minute        (Number)           55
	        			         S        millisecond             (Number)           978
	        			         E        day in week             (Text)             Tuesday
	        			         D        day in year             (Number)           189
	        			         F        day of week in month    (Number)           2 (2nd Wed in July)
	        			         w        week in year            (Number)           27
	        			         W        week in month           (Number)           2
	        			         a        am/pm marker            (Text)             PM
	        			         k        hour in day (1~24)      (Number)           24
	        			         K        hour in am/pm (0~11)    (Number)           0
	        			         z        time zone               (Text)             Pacific Standard Time
	        			         '        escape for text
	        			         ''        single quote                              '
	        			         */

	        					try
	        					{
	        						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	        						
	        						java.util.Date parsedDate = sdf.parse(dateStrig.toString());
	        						date = new java.sql.Timestamp(parsedDate.getTime());
	        					}
	        					catch (Exception e)
	        					{
	        						e.printStackTrace();
	        					}
	        					
	        					//Token 5 = Name
	        					l2 =st.nextToken();
	        					String Name = l2;
	        					
	        					//Token 6 = Shift
	        					l2 =st.nextToken();
	        					int Shift = Integer.parseInt(l2);
	        					
	        					X_HR_Daily_Attendance da = new X_HR_Daily_Attendance(getCtx(),0,get_TrxName());
	        					da.setHR_Badge(Badge_ID);
	        					da.setNode_ID(Node_ID);
	        					da.setShift(Shift);
	        					da.setDateTime(date);
	        					da.save();
	        					count++;

	        			}
	        		}
	        		catch (FileNotFoundException ex) 
	        		{
	        			ex.printStackTrace();
	        		}
	        		catch (IOException ex)
	        		{
	        			ex.printStackTrace();
	        		}
	        		finally
	        		{
	        			input.close();
	        		}
	        		// File (or directory) with old name
	        	    // file
	        	    // File (or directory) with new name
	        	    File file2 = new File(filename+".processed");
	        	    
	        	    // Rename file (or directory)
	        	    boolean success = file.renameTo(file2);
	        	    if (!success) {
	        	        // File was not successfully renamed
	        	    	System.out.println("File was not successfully renamed");
	        	    }
	            } // if 
	        } //for
	    }//else

		return ""+count+" Record inserted";
  } //doIt
}//FetchSwiperAttendance
