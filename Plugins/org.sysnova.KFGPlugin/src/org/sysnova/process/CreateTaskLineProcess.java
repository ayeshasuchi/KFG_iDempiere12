package org.sysnova.process;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.ObjectInputStream.GetField;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.StringTokenizer;
import java.util.Vector;

import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.sysnova.model.MProjectLineExt;
import org.sysnova.model.MProjectTaskExt;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MProduct;
import org.compiere.model.MProjectLine;
import org.compiere.model.MProjectTask;
import org.compiere.model.MProjectTypeTask;

/**
 * Analysis Processing
 * 
 * @author Rifat@ Sysnova
 */

public class CreateTaskLineProcess extends SvrProcess {

	public static final String PROCESS_STATUS_SUCCESS = "Number Of Taskline Saved ";
	public static final String PROCESS_STATUS_FAIL = "@Error@";

	private String sql = "";

	private int no = 0;
	int count1 = 0;
	int count2 = 0;
	// private String get_TrxName();

	/**
	 * Prepare
	 */

	protected void prepare() {

	}

	@Override
	protected String doIt() throws Exception {

		MProjectTaskExt task = new MProjectTaskExt(getCtx(), getRecord_ID(), get_TrxName());
		try {
			if(task.getFileName()==null) {
				throw new Exception ("No File attached.");
			}
		} catch (Exception e) {
			throw new Exception ("No File attached.");
		}
		File fileName = new File(task.getFileName());
		
		if(!task.getFileName().endsWith(".csv")) {
			throw new Exception ("File type should be '|' separated  csv format");
		}
		ArrayList data = new ArrayList();
		BufferedReader br = new BufferedReader(new FileReader(fileName));
		try {
			String line;
		    while ((line = br.readLine()) != null) {
		    	StringTokenizer st = new StringTokenizer(line, "|");
		    	String productCode= st.nextToken();
		    	String Qty= st.nextToken();
		    	Qty = Qty.replace(",", "");
		    	BigDecimal quantity= new BigDecimal(""+Qty);
		    	String amt= st.nextToken();
		    	amt = amt.replace(",", "");
		    	BigDecimal amount= new BigDecimal(""+amt);
		    	
		    	Vector<Object> vline = new Vector<Object>();
				vline.add(productCode);
				vline.add(quantity);
				vline.add(amount);
				data.add(vline);
		    	
		        //System.out.println(line);
		    }  
		}

		catch (Exception e) {
			throw new Exception ("Data Formate Mismatch. 1sT Product Code, 2nd Product Quantity, 3rd Price .File type should be '|' separated  csv format");
		}
		finally {
			br.close();
			
		}
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		MAcctSchema as = acctschemas[0];
		for (int i = 0; i < data.size(); i++)
		{
			Vector productLine=(Vector)data.get(i);
			String value=(String)productLine.get(0);
			String Sql="select m_product_ID from m_product mp where isactive ='Y' and value='"+value+"' ";
			int m_product_id=DB.getSQLValue(get_TrxName(), Sql);
			MProduct product = new MProduct(getCtx(), m_product_id, get_TrxName());
			if(m_product_id<1) {
				throw new Exception ("No Active Product Found for Product code: "+value);
			}
			/**
			 * Rifat Block for std costing
			 * Allow avg and std both product in project
			 *
			if(m_product_id > 0) {
				if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(product.getCostingMethod(as)) ) {
					throw new Exception ("No standard cost product can be issued to project, "
							+ " create new product and name will be 'construction-(product)'. Product code: "+value);
				}
			}
			*/
			
			BigDecimal Qty =(BigDecimal)productLine.get(1);
			BigDecimal amount =(BigDecimal)productLine.get(2);
			MProjectLineExt ProjectLine = new MProjectLineExt(getCtx(), 0, get_TrxName());
			ProjectLine.setAD_Org_ID(task.getAD_Org_ID());
			ProjectLine.setM_Product_ID(m_product_id);
			ProjectLine.setM_Product_Category_ID(product.getM_Product_Category_ID());
			ProjectLine.setPlannedQty(Qty);
			ProjectLine.setC_ProjectTask_ID(getRecord_ID());
			ProjectLine.set_ValueOfColumn("C_UOM_ID", product.getC_UOM_ID());		
			ProjectLine.setC_Project_ID(task.getC_ProjectPhase().getC_Project_ID());
			ProjectLine.setPlannedPrice(amount);
            if(!ProjectLine.save())
            {
            	throw new Exception ("TaskLine Not Saved for Product code: "+value
            			+" . "+ProjectLine.get_Logger().retrieveError());
            } 
		}
		
		task.setFileName(null);
		task.save();
		//ProjectLine

		return PROCESS_STATUS_SUCCESS+data.size();
	}
}
