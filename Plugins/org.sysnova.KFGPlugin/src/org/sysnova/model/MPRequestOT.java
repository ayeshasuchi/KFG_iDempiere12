package org.sysnova.model;
//red1 - refactored methods for consistent reuse by both WMP and VMP classes.
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;

import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

import org.compiere.model.MDocType;
import org.compiere.model.Query;
//import org.compiere.minigrid.MiniTable;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;

public class MPRequestOT {
	
	public boolean createOT(int Job_ID, Timestamp Datetrx,String description,int Asset_ID, int Req_ID ){
		
		//creatin header OT
		X_MP_OT newOT=new X_MP_OT(Env.getCtx(), 0,null);
		newOT.setDateTrx(Datetrx);
		newOT.setDescription(description);
		newOT.setA_Asset_ID(Asset_ID);
		newOT.setMP_JobStandar_ID(Job_ID);
		newOT.setDocStatus("DR");
		newOT.setDocAction("CO");
		newOT.setMP_OT_Request_ID(Req_ID);
		newOT.setC_DocType_ID(MDocType.getOfDocBaseType(Env.getCtx(), "MOF")[0].getC_DocType_ID());
		if(!newOT.save())//created new OT
			return false;
		
		if(!createOTTaskDetail(Job_ID,newOT))
			return false;
		
		return true;
	}
	
	public boolean createOTTaskDetail(int Job_ID, X_MP_OT OT){
		List <MMPJobStandardTask> list = new Query(Env.getCtx(),MMPJobStandardTask.Table_Name,
				MMPJobStandardTask.COLUMNNAME_MP_JobStandar_ID+"=?",null)
		.setParameters(Job_ID).list();
		
		for (MMPJobStandardTask task:list){
			MMPOTTask ta = new MMPOTTask(Env.getCtx(), 0,null);
			//ta.setMP_Maintain_ID(MP_ID);
			ta.setAD_Org_ID(task.getAD_Org_ID());
			ta.setMP_OT_ID(OT.getMP_OT_ID());
			ta.setDescription(task.getDescription());
			ta.setDuration(task.getDuration());
			ta.setC_UOM_ID(task.getC_UOM_ID());
			ta.setStatus(ta.STATUS_NotStarted);
			ta.saveEx();
			
			createOTResourceDetail(task.getMP_JobStandar_Task_ID(),ta.getMP_OT_Task_ID());
		}
		return true;
		
	}
	public boolean createOTResourceDetail(int oldTask_ID, int newTask_ID){
		List<MMPJobStandardResource> list = new Query(Env.getCtx(),MMPJobStandardResource.Table_Name,MMPJobStandardResource.COLUMNNAME_MP_JobStandar_Task_ID+"=?",null)
		.setParameters("")
		.list();
		for (X_MP_JobStandar_Resource job:list){
			X_MP_OT_Resource re=new X_MP_OT_Resource(Env.getCtx(), 0,null);
			re.setAD_Org_ID(job.getAD_Org_ID());
			re.setMP_OT_Task_ID(newTask_ID);
			re.setCostAmt(job.getCostAmt());
			re.setS_Resource_ID(job.getS_Resource_ID());
			re.setM_BOM_ID(job.getM_BOM_ID());
			re.setResourceQty(job.getResourceQty());
			re.setResourceType(job.getResourceType());
			re.set_ValueOfColumn(job.COLUMNNAME_M_Product_ID, job.getM_Product_ID());
			re.saveEx();
		}

		return true;
		
	}

	public void voidData(TableModel prognosis) {
		int rows = prognosis.getRowCount();
		for (int i = 0; i < rows; i++)
		{
			if (((Boolean)prognosis.getValueAt(i, 0)).booleanValue())
			{
				KeyNamePair pp = (KeyNamePair)prognosis.getValueAt(i, 3);//Req
				int Req_ID=pp.getKey();
				
				String sql="Update MP_OT_REQUEST set DocStatus='VO'"
				+ " where MP_OT_REQUEST_ID="+Req_ID; 
				
				DB.executeUpdate(sql);
			}
		}
//		loadMPs (); -- moved back to calling class, 1 level lower there - red1
	}

	
	//log.config("Instance_ID=" +Instance_ID);
	//  Need to have both values
 
	/*
	 *  Load Request table
	 *      1-TrxDate, 2-DocumentNo, (3-Currency, 4-PayAmt,)
	 *      5-ConvAmt, 6-ConvOpen, 7-Allocated
	 */
/*	
 public MiniTable loadMP(MiniTable requestTable, CLogger log) {

		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		StringBuffer sql = new StringBuffer("select rt.DATEDOC,rt.DATEREQUIRED,rt.DOCUMENTNO,rt.MP_OT_REQUEST_ID, rt.AD_Org_ID, rt.AD_User_ID, "+
			"rt.A_Asset_ID, rt.MP_JOBSTANDAR_ID, rt.Description, u.name, a.name as AssetName, jo.name as jobName,rl.name as PriorityRule, rt.OT_Request_Type "+
			"from MP_OT_REQUEST rt "+
			"inner join AD_User u on (rt.AD_User_ID=u.AD_User_ID) "+
			"inner join A_Asset a on (rt.A_Asset_ID=a.A_Asset_ID) "+
			"left outer join MP_JOBSTANDAR jo on (rt.MP_JOBSTANDAR_ID=jo.MP_JOBSTANDAR_ID) " +
			"inner join AD_Ref_List rl on (rt.PriorityRule=rl.value and rl. AD_Reference_ID=154) " +
			"where rt.DocStatus='WC' and rt.processed='Y'");
		
		log.config("Prognosis=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			//pstmt.setInt(1, Instance_ID);
			String tipo=new String();
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false));       //  0-Selection
				if(rs.getString(14).equals("RV"))
					tipo="Revision";
				if(rs.getString(14).equals("RP"))
					tipo="Reparacion";
				if(rs.getString(14).equals("CN"))
					tipo="Completar Niveles";
				line.add(tipo); // 1-tipo solicitud
				line.add(rs.getTimestamp(2));       //  2-fecha solicitada
				KeyNamePair pp = new KeyNamePair(rs.getInt(4), rs.getString(3));
				line.add(pp); //  3-numero documento
				line.add(rs.getTimestamp(1));  //  4-fecha doc
				KeyNamePair pp2 = new KeyNamePair(rs.getInt(6), rs.getString(10));
				line.add(pp2);  //  5-user
				KeyNamePair pp3 = new KeyNamePair(rs.getInt(7), rs.getString(11));
				line.add(pp3);      //  6-asset
				line.add(rs.getString(9)); 				//  7-description
				line.add(rs.getString(13)); //8-prioridad
				KeyNamePair pp4 = new KeyNamePair(rs.getInt(8), rs.getString(12));
				line.add(pp4);   //9 - jobstandard
				//
				data.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//  Remove previous listeners
		requestTable.getModel().removeTableModelListener((TableModelListener) this);
		//  Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add(Msg.getMsg(Env.getCtx(), "Selected"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Type"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Date Programed"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Request No"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Date Request"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "AD_User_ID"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Asset"));
		columnNames.add("Descripcion");
		columnNames.add(Msg.getMsg(Env.getCtx(), "Priority"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Standard Job"));

		
		//  Set Model
		DefaultTableModel modelP = new DefaultTableModel(data, columnNames);
		modelP.addTableModelListener((TableModelListener) this);
		requestTable.setModel(modelP);
		//
		int i = 0;
		requestTable.setColumnClass(i++, Boolean.class, false);         //  0-Selection
		requestTable.setColumnClass(i++, String.class, true);			//1-tipo solicitud
		requestTable.setColumnClass(i++, Timestamp.class, false);         //  2-fecha solicitada
		requestTable.setColumnClass(i++, String.class, true);           //  3-numero documento
		requestTable.setColumnClass(i++, Timestamp.class, true);        //  4-fecha doc
		requestTable.setColumnClass(i++, String.class, true);       //  5-user
		requestTable.setColumnClass(i++, String.class, true);       //  6-asset
		requestTable.setColumnClass(i++, String.class, true);      //  7-description
		requestTable.setColumnClass(i++, String.class, true);		//8-prioridad
		requestTable.setColumnClass(i++, String.class, true);      //  9-jobstandard

		//  Table UI
		requestTable.autoSize();
		
		requestTable.setColumnReadOnly(1, false);
				
		return requestTable;
	}*/

}
