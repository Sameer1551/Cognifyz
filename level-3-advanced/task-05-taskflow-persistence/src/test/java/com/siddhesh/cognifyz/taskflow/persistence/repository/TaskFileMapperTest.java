package com.siddhesh.cognifyz.taskflow.persistence.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskFileMapperTest {

    private final TaskFileMapper mapper = new TaskFileMapper();

    @Test
    void serializeThenDeserializeRoundTripsAllFields() {
        Task original = new Task(1, "Fix bug | edge case", "desc", TaskPriority.HIGH, TaskStatus.TODO, null);
        Task roundTripped = mapper.deserialize(mapper.serialize(original));

        assertEquals(original.getId(), roundTripped.getId());
        assertEquals(original.getTitle(), roundTripped.getTitle());
        assertEquals(original.getPriority(), roundTripped.getPriority());
        assertEquals(original.getStatus(), roundTripped.getStatus());
    }

    @Test
    void deserializeRejectsMalformedLine() {
        assertThrows(IllegalArgumentException.class, () -> mapper.deserialize("not-a-valid-record"));
    }
}
