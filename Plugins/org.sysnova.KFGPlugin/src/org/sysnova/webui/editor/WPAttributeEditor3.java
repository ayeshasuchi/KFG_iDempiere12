/******************************************************************************
 * Copyright (C) 2008 Low Heng Sin  All Rights Reserved.                      *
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

package org.sysnova.webui.editor;



import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.PAttributebox;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WEditorPopupMenu;
import org.adempiere.webui.event.ContextMenuEvent;
import org.adempiere.webui.event.ContextMenuListener;
import org.adempiere.webui.event.ValueChangeEvent;
//import org.adempiere.webui.window.WPAttributeDialog1;
import org.sysnova.webui.window.WPAttributeDialog2;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.Lookup;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MProduct;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.Events;

/**
 * 
 * @author Low Heng Sin
 * Muntasim Munim 
 * Special Form For Flock Merging
 * @date 14 March 2010
 *
 */
public class WPAttributeEditor3 extends WEditor implements ContextMenuListener
{
	private static final String[] LISTENER_EVENTS = {Events.ON_CLICK, Events.ON_CHANGE};
	
	private static final CLogger log = CLogger.getCLogger(WPAttributeEditor3.class);

	private int m_WindowNo;

	private Lookup m_mPAttribute;

	private int m_C_BPartner_ID;
	
	private int m_M_Locator_ID; // 14 Marc 2010
	
	private WEditorPopupMenu	popupMenu;

	private Object m_value;

	private GridTab m_GridTab;
	
	/**	No Instance Key					*/
	private static Integer		NO_INSTANCE = new Integer(0);
	
	
	///////////////////////////////////////
	private int	M_Product_ID=0;
	private int	 M_ProductBOM_ID=0;
	private int	 M_AttributeSetInstance_ID=0;
	////////////////////////////////////////////
	
	public WPAttributeEditor3(GridTab gridTab, GridField gridField,int mProductId,int mProductBOMId ,int mAttributeSetInstanceId,int mLocatorId)
	{
		super(new PAttributebox(), gridField);
		
		this.setReadWrite(true);
		m_GridTab = gridTab;
		
		M_Product_ID=mProductId;
		M_ProductBOM_ID=mProductBOMId;
		M_AttributeSetInstance_ID=mAttributeSetInstanceId;
		m_M_Locator_ID=mLocatorId;
		initComponents();
	}
	
	private void initComponents() 
	{
		getComponent().setButtonImage("/images/PAttribute10.png");
		getComponent().addEventListener(Events.ON_CLICK, this);
		
		m_WindowNo = gridField.getWindowNo();
		m_mPAttribute = gridField.getLookup();
		m_C_BPartner_ID = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "C_BPartner_ID");
		
		//	Popup
		popupMenu = new WEditorPopupMenu(true, false, false);
		getComponent().getTextbox().setContext(popupMenu.getId());		
	}
		
	@Override
	public WEditorPopupMenu getPopupMenu() {
		return popupMenu;
	}

	@Override	
	public PAttributebox getComponent() 
	{
		return (PAttributebox) component;
	}

	@Override
	public void setValue(Object value) 
	{
		if (value == null || NO_INSTANCE.equals(value))
		{
			getComponent().setText("");
			m_value = value;
			return;
		}
		//	The same
		if (value.equals(m_value))
		{
			return;
		}
		//	new value
		log.fine("Value=" + value);
		m_value = value;
	}

	@Override
	public Object getValue() 
	{
		return m_value;
	}

	@Override
	public String getDisplay() 
	{
		return getComponent().getText();
	}

	public void onEvent(Event event) 
	{
		if (Events.ON_CHANGE.equals(event.getName()))
		{
			ValueChangeEvent changeEvent = new ValueChangeEvent(this, this.getColumnName(), getComponent().getText(), getComponent().getText());
			fireValueChange(changeEvent);
		}
		else if (Events.ON_CLICK.equals(event.getName()))
		{
			cmd_dialog();			
		}
	}
	
	/**
	 *  Start dialog
	 */
	private void cmd_dialog()
	{
		Integer oldValue = (Integer)getValue ();
		int oldValueInt = oldValue == null ? 0 : oldValue.intValue ();
		log.config("M_Product_ID=" + M_Product_ID + "/" + M_ProductBOM_ID
			+ ",M_AttributeSetInstance_ID=" + M_AttributeSetInstance_ID
			+ ", AD_Column_ID=" + gridField.getAD_Column_ID());

		//	M_Product.M_AttributeSetInstance_ID = 8418
		boolean productWindow = (gridField.getAD_Column_ID() == 8418);		//	HARDCODED
		
		//	Exclude ability to enter ASI
		boolean exclude = true;
		
		if (M_Product_ID != 0)
		{
			MProduct product = MProduct.get(Env.getCtx(), M_Product_ID);
			int M_AttributeSet_ID = product.getM_AttributeSet_ID();
			if (M_AttributeSet_ID != 0)
			{
				MAttributeSet mas = MAttributeSet.get(Env.getCtx(), M_AttributeSet_ID);
				exclude = mas.excludeEntry(gridField.getAD_Column_ID(), Env.isSOTrx(Env.getCtx(), m_WindowNo));
			}
		}
		
		boolean changed = false;
		if (M_ProductBOM_ID != 0)	//	Use BOM Component
			M_Product_ID = M_ProductBOM_ID;
		//	
		if (!productWindow && (M_Product_ID == 0 || exclude))
		{
			changed = true;
			getComponent().setText(null);
			M_AttributeSetInstance_ID = 0;
		}
		else
		{
			//Muntasim 27 Mar 10
			WPAttributeDialog2 vad = new WPAttributeDialog2 ( 
					M_AttributeSetInstance_ID, M_Product_ID, m_C_BPartner_ID,
					productWindow, gridField.getAD_Column_ID(), m_WindowNo,m_M_Locator_ID);

			if (vad.isChanged())
			{
				getComponent().setText(vad.getM_AttributeSetInstanceName());
				M_AttributeSetInstance_ID = vad.getM_AttributeSetInstance_ID();
				if (m_GridTab != null && !productWindow)
					m_GridTab.setValue("M_Locator_ID", vad.getM_Locator_ID());
				changed = true;
			}
		}
		
		//	Set Value
		if (changed)
		{
			log.finest("Changed M_AttributeSetInstance_ID=" + M_AttributeSetInstance_ID);
			m_value = new Object();				//	force re-query display
			if (M_AttributeSetInstance_ID == 0)
			{
				setValue(null);
			}
			else
			{
				setValue(new Integer(M_AttributeSetInstance_ID));
			}
			ValueChangeEvent vce = new ValueChangeEvent(this, gridField.getColumnName(), new Object(), getValue());
			fireValueChange(vce);
			if (M_AttributeSetInstance_ID == oldValueInt && m_GridTab != null && gridField != null)
			{
				//  force Change - user does not realize that embedded object is already saved.
				m_GridTab.processFieldChange(gridField); 
			}
		}	//	change		
	}   //  cmd_file
	
	public String[] getEvents()
    {
        return LISTENER_EVENTS;
    }
	
	public void onMenu(ContextMenuEvent evt)
	{
		if (WEditorPopupMenu.ZOOM_EVENT.equals(evt.getContextEvent()))
		{
			actionZoom();
		}
	}
	
	public void actionZoom()
	{
	   	AEnv.actionZoom(m_mPAttribute, getValue());
	}

	@Override
	public boolean isReadWrite() 
	{
		//return !getComponent().getTextbox().isReadonly();
		return getComponent().getTextbox().isReadonly();
	}

	@Override
	public void setReadWrite(boolean readWrite) {
		getComponent().setEnabled(readWrite);
	}
}
