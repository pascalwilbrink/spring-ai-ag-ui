package org.springaicommunity.agui;

import com.agui.core.event.BaseEvent;
import com.agui.core.state.State;
import com.agui.server.EventFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.util.json.JsonParser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StateTool {

    private final SpringAiAgent agent;
    private final List<BaseEvent> deferredEvents;

    public StateTool(
        final SpringAiAgent agent,
        final List<BaseEvent> deferredEvents
    ) {
        this.agent = agent;
        this.deferredEvents = deferredEvents;
    }

    @Tool(description = "Update the current state", returnDirect = true)
    void updateState(@ToolParam(description = "The new state as a json string. Use the same keys as the existing state") final String stateJson) {
        @SuppressWarnings("unchecked")
        Map<String, Object> stateMap =
            (Map<String, Object>) JsonParser.fromJson(stateJson, HashMap.class);

        var state = new State(stateMap);

        agent.setState(state);

        this.deferredEvents.add(EventFactory.stateSnapshotEvent(state));
    }
}
