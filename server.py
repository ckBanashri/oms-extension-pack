from mcp.server.fastmcp import FastMCP
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import List, Dict, Optional
import html

mcp = FastMCP()

# Path to CDT files directory
CDT_FOLDER = Path(r"C:\Users\harshi.chandrafari_a\Desktop\oms-extension-pack\cdt_folder")

def parse_flow_data() -> List[Dict]:
    """Parse YFS_FLOW.cdt file and return list of flows."""
    flow_file = CDT_FOLDER / "YFS_FLOW.cdt.xml"
    if not flow_file.exists():
        return []
    
    tree = ET.parse(flow_file)
    root = tree.getroot()
    print("Root tag:", root.tag)
    print("First 200 chars:", ET.tostring(root, encoding='unicode')[:200])
    
    flows = []
    for flow in root.findall('Flow'):
        flows.append({
            'FlowKey': flow.get('FlowKey', ''),
            'FlowName': flow.get('FlowName', ''),
            'FlowType': flow.get('FlowType', ''),
            'FlowGroupName': flow.get('FlowGroupName', ''),
            'ProcessTypeKey': flow.get('ProcessTypeKey', ''),
            'GraphUIKey': flow.get('GraphUIKey', ''),
            'OwnerKey': flow.get('OwnerKey', ''),
            'IsRealTime': flow.get('IsRealTime', ''),
            'TransportTypeKey': flow.get('TransportTypeKey', ''),
            'SystemDefined': flow.get('SystemDefined', ''),
            'Createts': flow.get('Createts', ''),
            'Modifyts': flow.get('Modifyts', '')
        })
    
    return flows

def parse_subflow_data() -> List[Dict]:
    """Parse YFS_SUB_FLOW.cdt file and return list of subflows."""
    subflow_file = CDT_FOLDER / "YFS_SUB_FLOW.cdt.xml"
    if not subflow_file.exists():
        return []
    
    tree = ET.parse(subflow_file)
    root = tree.getroot()
    
    subflows = []
    for subflow in root.findall('SubFlow'):
        config_xml = html.unescape(subflow.get('ConfigXML', ''))
        subflows.append({
            'SubFlowKey': subflow.get('SubFlowKey', ''),
            'SubFlowName': subflow.get('SubFlowName', ''),
            'FlowKey': subflow.get('FlowKey', ''),
            'SeqNo': subflow.get('SeqNo', ''),
            'ServerKey': subflow.get('ServerKey', ''),
            'QueueKey': subflow.get('QueueKey', ''),
            'ConfigXML': config_xml,
            'Createts': subflow.get('Createts', ''),
            'Modifyts': subflow.get('Modifyts', '')
        })
    
    return subflows

def parse_graph_ui_data() -> List[Dict]:
    """Parse YFS_GRAPH_UI.cdt file and return list of graph UIs."""
    graph_ui_file = CDT_FOLDER / "YFS_GRAPH_UI.cdt.xml"
    if not graph_ui_file.exists():
        return []
    
    tree = ET.parse(graph_ui_file)
    root = tree.getroot()
    
    graph_uis = []
    for graph_ui in root.findall('GraphUI'):
        graph_xml = html.unescape(graph_ui.get('GraphXml', ''))
        graph_uis.append({
            'GraphUIKey': graph_ui.get('GraphUIKey', ''),
            'GraphRefKey': graph_ui.get('GraphRefKey', ''),
            'GraphType': graph_ui.get('GraphType', ''),
            'ProcessTypeKey': graph_ui.get('ProcessTypeKey', ''),
            'OwnerKey': graph_ui.get('OwnerKey', ''),
            'GraphXml': graph_xml,
            'Createts': graph_ui.get('Createts', ''),
            'Modifyts': graph_ui.get('Modifyts', '')
        })
    
    return graph_uis

@mcp.tool()
def get_all_flows() -> str:
    """
    Get all flows from YFS_FLOW.cdt file.
    
    Returns:
        str: JSON string containing all flow information
    """
    import json
    flows = parse_flow_data()
    return json.dumps(flows, indent=2)

@mcp.tool()
def search_flows(flow_name: Optional[str] = None, 
                 process_type: Optional[str] = None,
                 flow_type: Optional[str] = None) -> str:
    """
    Search for flows by name, process type, or flow type.
    
    Args:
        flow_name (str, optional): Flow name to search for (partial match)
        process_type (str, optional): Process type key to filter by
        flow_type (str, optional): Flow type to filter by
    
    Returns:
        str: JSON string containing matching flows
    """
    import json
    flows = parse_flow_data()
    
    filtered = flows
    if flow_name:
        filtered = [f for f in filtered if flow_name.upper() in f['FlowName'].upper()]
    if process_type:
        filtered = [f for f in filtered if process_type.upper() in f['ProcessTypeKey'].upper()]
    if flow_type:
        filtered = [f for f in filtered if f['FlowType'] == flow_type]
    
    return json.dumps(filtered, indent=2)

@mcp.tool()
def get_flow_by_key(flow_key: str) -> str:
    """
    Get a specific flow by its FlowKey.
    
    Args:
        flow_key (str): The FlowKey to search for
    
    Returns:
        str: JSON string containing the flow information
    """
    import json
    flows = parse_flow_data()
    
    for flow in flows:
        if flow['FlowKey'] == flow_key:
            return json.dumps(flow, indent=2)
    
    return json.dumps({"error": f"Flow with key {flow_key} not found"})

@mcp.tool()
def get_all_subflows() -> str:
    """
    Get all subflows from YFS_SUB_FLOW.cdt file.
    
    Returns:
        str: JSON string containing all subflow information
    """
    import json
    subflows = parse_subflow_data()
    return json.dumps(subflows, indent=2)

@mcp.tool()
def search_subflows(subflow_name: Optional[str] = None,
                    flow_key: Optional[str] = None) -> str:
    """
    Search for subflows by name or associated flow key.
    
    Args:
        subflow_name (str, optional): Subflow name to search for (partial match)
        flow_key (str, optional): Flow key to filter subflows by
    
    Returns:
        str: JSON string containing matching subflows
    """
    import json
    subflows = parse_subflow_data()
    
    filtered = subflows
    if subflow_name:
        filtered = [s for s in filtered if subflow_name.upper() in s['SubFlowName'].upper()]
    if flow_key:
        filtered = [s for s in filtered if s['FlowKey'] == flow_key]
    
    return json.dumps(filtered, indent=2)

@mcp.tool()
def get_subflow_config(subflow_key: str) -> str:
    """
    Get the detailed configuration XML for a specific subflow.
    
    Args:
        subflow_key (str): The SubFlowKey to search for
    
    Returns:
        str: The ConfigXML content for the subflow
    """
    subflows = parse_subflow_data()
    
    for subflow in subflows:
        if subflow['SubFlowKey'] == subflow_key:
            return subflow['ConfigXML']
    
    return f"Subflow with key {subflow_key} not found"

@mcp.tool()
def get_subflows_by_flow_name(flow_name: str) -> str:
    """
    Get all subflows for a flow by flow name.
    
    Args:
        flow_name (str): The FlowName to search for
    
    Returns:
        str: JSON string containing all subflows for the flow
    """
    import json
    
    # Get the flow by name
    flows = parse_flow_data()
    flow = next((f for f in flows if f['FlowName'].upper() == flow_name.upper()), None)
    
    if not flow:
        return json.dumps({"error": f"Flow with name '{flow_name}' not found"})
    
    flow_key = flow['FlowKey']
    
    # Get subflows for this flow
    subflows = parse_subflow_data()
    related_subflows = [s for s in subflows if s['FlowKey'] == flow_key]
    
    return json.dumps(related_subflows, indent=2)

@mcp.tool()
def get_all_graph_uis() -> str:
    """
    Get all graph UI configurations from YFS_GRAPH_UI.cdt file.
    
    Returns:
        str: JSON string containing all graph UI information
    """
    import json
    graph_uis = parse_graph_ui_data()
    return json.dumps(graph_uis, indent=2)

@mcp.tool()
def search_graph_uis(graph_type: Optional[str] = None,
                     process_type: Optional[str] = None,
                     graph_ui_key: Optional[str] = None) -> str:
    """
    Search for graph UI configurations by type, process type, or key.
    
    Args:
        graph_type (str, optional): Graph type to filter by (e.g., 'StatusCondition', 'EventCondition')
        process_type (str, optional): Process type key to filter by
        graph_ui_key (str, optional): Specific GraphUIKey to search for
    
    Returns:
        str: JSON string containing matching graph UIs
    """
    import json
    graph_uis = parse_graph_ui_data()
    
    filtered = graph_uis
    if graph_type:
        filtered = [g for g in filtered if graph_type.upper() in g['GraphType'].upper()]
    if process_type:
        filtered = [g for g in filtered if process_type.upper() in g['ProcessTypeKey'].upper()]
    if graph_ui_key:
        filtered = [g for g in filtered if g['GraphUIKey'] == graph_ui_key]
    
    return json.dumps(filtered, indent=2)

@mcp.tool()
def get_graph_xml(graph_ui_key: str) -> str:
    """
    Get the detailed graph XML for a specific graph UI.
    
    Args:
        graph_ui_key (str): The GraphUIKey to search for
    
    Returns:
        str: The GraphXml content
    """
    graph_uis = parse_graph_ui_data()
    
    for graph_ui in graph_uis:
        if graph_ui['GraphUIKey'] == graph_ui_key:
            return graph_ui['GraphXml']
    
    return f"Graph UI with key {graph_ui_key} not found"

@mcp.tool()
def get_graph_ui_by_flow_name(flow_name: str) -> str:
    """
    Get the graph UI configuration for a flow by flow name.
    
    Args:
        flow_name (str): The FlowName to search for
    
    Returns:
        str: JSON string containing the graph UI information
    """
    import json
    
    # Get the flow by name
    flows = parse_flow_data()
    flow = next((f for f in flows if f['FlowName'].upper() == flow_name.upper()), None)
    
    if not flow:
        return json.dumps({"error": f"Flow with name '{flow_name}' not found"})
    
    graph_ui_key = flow.get('GraphUIKey', '')
    if not graph_ui_key:
        return json.dumps({"error": f"Flow '{flow_name}' does not have a GraphUIKey"})
    
    # Get the graph UI
    graph_uis = parse_graph_ui_data()
    graph_ui = next((g for g in graph_uis if g['GraphUIKey'] == graph_ui_key), None)
    
    if not graph_ui:
        return json.dumps({"error": f"Graph UI with key '{graph_ui_key}' not found"})
    
    return json.dumps(graph_ui, indent=2)

@mcp.tool()
def get_flow_with_subflows(flow_key: str) -> str:
    """
    Get a flow along with all its associated subflows and graph UI information.
    
    Args:
        flow_key (str): The FlowKey to search for
    
    Returns:
        str: JSON string containing flow, its subflows, and graph UI data
    """
    import json
    
    # Get the flow
    flows = parse_flow_data()
    flow = next((f for f in flows if f['FlowKey'] == flow_key), None)
    
    if not flow:
        return json.dumps({"error": f"Flow with key {flow_key} not found"})
    
    # Get associated subflows
    subflows = parse_subflow_data()
    related_subflows = [s for s in subflows if s['FlowKey'] == flow_key]
    
    # Get graph UI if available
    graph_ui_key = flow.get('GraphUIKey', '')
    graph_ui = None
    if graph_ui_key:
        graph_uis = parse_graph_ui_data()
        graph_ui = next((g for g in graph_uis if g['GraphUIKey'] == graph_ui_key), None)
    
    result = {
        'flow': flow,
        'subflows': related_subflows,
        'graph_ui': graph_ui
    }
    
    return json.dumps(result, indent=2)

@mcp.tool()
def get_complete_flow_info(flow_name: str) -> str:
    """
    Get complete flow information by flow name including flow details, all subflows, and graph UI.
    
    Args:
        flow_name (str): The FlowName to search for
    
    Returns:
        str: JSON string containing flow, its subflows, and graph UI data
    """
    import json
    
    # Get the flow by name
    flows = parse_flow_data()
    flow = next((f for f in flows if f['FlowName'].upper() == flow_name.upper()), None)
    
    if not flow:
        return json.dumps({"error": f"Flow with name '{flow_name}' not found"})
    
    flow_key = flow['FlowKey']
    
    # Get associated subflows
    subflows = parse_subflow_data()
    related_subflows = [s for s in subflows if s['FlowKey'] == flow_key]
    
    # Get graph UI if available
    graph_ui_key = flow.get('GraphUIKey', '')
    graph_ui = None
    if graph_ui_key:
        graph_uis = parse_graph_ui_data()
        graph_ui = next((g for g in graph_uis if g['GraphUIKey'] == graph_ui_key), None)
    
    result = {
        'flow': flow,
        'subflows': related_subflows,
        'graph_ui': graph_ui
    }
    
    return json.dumps(result, indent=2)

if __name__ == "__main__":
    print("Starting MCP server for CDT Flow data on stdio...")
    print(f"Looking for CDT files in: {CDT_FOLDER.absolute()}")
    mcp.run(transport="stdio")