package pt.estg.lsirc.footballsim.impl.event;

import com.ppstudios.footballmanager.api.contracts.event.IEvent;
import org.json.JSONObject;
import org.json.JSONException;
import java.io.IOException;
import pt.estg.lsirc.footballsim.impl.data.ExporterHelper;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Represents a generic event during a football match simulation.
 * This class implements {@link IEvent} and is a base for specific event types like goals or fouls.
 * It stores basic information: minute, description, type, and success status.
 * It also provides functionality to convert event data into JSON for export or persistence.
 *
 * @see IEvent
 * @see EventType
 * @see GoalEventImpl
 * @see ExporterHelper
 */
public class EventImpl implements IEvent {

    /**
     * The minute in the match when the event occurred. Must be non-negative.
     */
    protected int minute;
    /**
     * A textual description of the event.
     */
    protected String description;
    /**
     * The specific type of the event, defined by the {@link EventType} enumeration.
     * Defaults to {@link EventType#GENERIC_EVENT} if not provided.
     */
    protected EventType type;
    /**
     * Indicates if the event was successful (ex., a goal scored, an accurate pass).
     */
    protected boolean successful;

    /**
     * Creates a new {@code EventImpl} with all details.
     *
     * @param minute      The minute the event occurred. Cannot be negative.
     * @param type        The {@link EventType} of the event. Defaults to {@link EventType#GENERIC_EVENT} if {@code null}.
     * @param description A custom description. If {@code null} or empty, a default description based on {@code type} is used.
     * @param successful  {@code true} if the event was successful, {@code false} otherwise.
     * @throws IllegalArgumentException If the minute is negative.
     */
    public EventImpl(int minute, EventType type, String description, boolean successful) {
        if (minute < 0) {
            throw new IllegalArgumentException("O minuto do evento não pode ser negativo.");
        }
        this.minute = minute;
        this.type = (type == null) ? EventType.GENERIC_EVENT : type;
        this.description = (description == null || description.trim().isEmpty()) ?
                this.type.getDefaultDescription() : description;
        this.successful = successful;
    }

    /**
     * Creates a new {@code EventImpl} instance, assuming the event was successful.
     * This calls the main constructor with {@code successful} set to {@code true}.
     *
     * @param minute      The minute the event occurred. Cannot be negative.
     * @param type        The {@link EventType} of the event. Defaults to {@link EventType#GENERIC_EVENT} if {@code null}.
     * @param description A custom description. If {@code null} or empty, a default description based on {@code type} is used.
     */
    public EventImpl(int minute, EventType type, String description) {
        this(minute, type, description, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() { return this.description; }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getMinute() { return this.minute; }

    /**
     * Returns the specific type of this event.
     *
     * @return The {@link EventType} of the event.
     */
    public EventType getEventType() { return this.type; } // Getter for the enum type

    /**
     * Checks if the event was successful.
     *
     * @return {@code true} if successful, {@code false} otherwise.
     */
    public boolean isSuccessful() { return this.successful; }

    /**
     * Sets the success status of the event.
     *
     * @param successful {@code true} to mark as successful, {@code false} otherwise.
     */
    public void setSuccessful(boolean successful) { this.successful = successful; }

    /**
     * Populates a {@link JSONObject} with the common properties of this event.
     * This method is for {@link #toJsonObject()} or subclasses to include common event data in JSON.
     *
     * @param jsonEvent The {@link JSONObject} to populate.
     * @throws JSONException If a JSON error occurs during manipulation.
     */
    protected void populateJson(JSONObject jsonEvent) throws JSONException {
        jsonEvent.put("minute", this.minute);
        jsonEvent.put("type", this.type != null ? this.type.name() : "GENERIC_EVENT"); // Store enum name
        jsonEvent.put("description", this.description);
        jsonEvent.put("successful", this.successful);
    }

    /**
     * Converts this event object into a {@link JSONObject}.
     * This creates a new JSON object and populates it with event details.
     *
     * @return A {@link JSONObject} representing this event.
     * @throws JSONException If a JSON error occurs during creation or population.
     */
    public JSONObject toJsonObject() throws JSONException {
        JSONObject jsonEvent = new JSONObject();
        populateJson(jsonEvent);
        return jsonEvent;
    }

    /**
     * {@inheritDoc}
     * This exports the event's JSON representation to a file.
     * The filename is dynamically generated based on the event's minute, type,
     * and a nanosecond timestamp for uniqueness (ex., {@code "event_log_m75_goal_12345.json"}).
     *
     * @throws IOException If an I/O error occurs during file writing, or if JSON generation fails.
     */
    @Override
    public void exportToJson() throws IOException {
        try {
            JSONObject eventJsonToExport = this.toJsonObject();
            String eventTypeStr = (this.type != null ? this.type.name() : "GENERIC").toLowerCase();
            String filename = "event_log_m" + this.minute + "_" + eventTypeStr + "_" + System.nanoTime() + ".json"; // nanoTime for more uniqueness
            ExporterHelper.exportToFile(eventJsonToExport, filename);
            System.out.println("Evento exportado para: " + filename);
        } catch (JSONException e) {
            throw new IOException("Falha ao gerar JSON para o evento: " + e.getMessage(), e);
        }
    }

    /**
     * Returns a string representation of the event.
     * The format includes the minute, event type, success status, and description.
     * Example: {@code "Minuto 75: [GOAL] - Golo marcado por Ronaldo!"}
     * Example: {@code "Minuto 30: [FOUL (Falhou)] - Falha na desmarcação"}
     *
     * @return A formatted string describing the event.
     */
    @Override
    public String toString() {
        return "Minuto " + minute + ": [" + (type != null ? type.name() : "N/A") +
                (successful ? "" : " (Falhou)") + "] - " + description;
    }
}