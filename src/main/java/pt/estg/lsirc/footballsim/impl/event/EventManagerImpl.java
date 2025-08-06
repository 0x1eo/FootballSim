package pt.estg.lsirc.footballsim.impl.event;

import com.ppstudios.footballmanager.api.contracts.event.IEvent;
import com.ppstudios.footballmanager.api.contracts.event.IEventManager;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * Manages a collection of game events in the simulation. This class implements {@link IEventManager}
 * and stores {@link IEvent} objects in an internal array. It has a fixed maximum capacity,
 * defaulting to 255, but can be set with a custom capacity.
 * If capacity is reached, no more events can be added, and an error is printed.
 *
 * @see IEvent
 * @see IEventManager
 */
public class EventManagerImpl implements IEventManager {

    /**
     * The internal array storing {@link IEvent} objects.
     */
    private IEvent[] events;
    /**
     * The current number of events in the {@link #events} array.
     */
    private int eventCount;
    /**
     * The default maximum number of events this manager can store.
     */
    private static final int DEFAULT_MAX_EVENTS = 255;

    /**
     * Creates a new {@code EventManagerImpl} with a default maximum capacity of {@value #DEFAULT_MAX_EVENTS} events.
     */
    public EventManagerImpl() {
        this(DEFAULT_MAX_EVENTS);
    }

    /**
     * Creates a new {@code EventManagerImpl} with a specified maximum event capacity.
     *
     * @param maxEvents The maximum number of events this manager can store. Must be positive.
     * @throws IllegalArgumentException If {@code maxEvents} is zero or negative.
     */
    public EventManagerImpl(int maxEvents) {
        if (maxEvents <= 0) {
            throw new IllegalArgumentException("A capacidade máxima de eventos deve ser positiva.");
        }
        this.events = new IEvent[maxEvents];
        this.eventCount = 0;
    }

    /**
     * {@inheritDoc}
     * Adds a new event to the manager. An error is printed if the event is {@code null}
     * or if the manager's capacity is full.
     *
     * @param event The {@link IEvent} object to add.
     */
    @Override
    public void addEvent(IEvent event) {
        if (event == null) {
            System.err.println("Não é possível adicionar um evento nulo.");
            return;
        }
        if (eventCount == events.length) {
            System.err.println("O gestor de eventos está cheio (capacidade: " + events.length + "). Não é possível adicionar mais eventos. Considere aumentar a capacidade ou usar uma estrutura de dados dinâmica.");
            return; // If fixed size and full
        }
        this.events[this.eventCount++] = event;
    }

    /**
     * {@inheritDoc}
     * Returns the current number of events in the manager.
     *
     * @return The number of events.
     */
    @Override
    public int getEventCount() {
        return this.eventCount;
    }

    /**
     * {@inheritDoc}
     * Returns a new array containing all current events.
     * This creates a copy to prevent external modification of the internal array.
     *
     * @return An array of {@link IEvent} objects. Returns an empty array if no events.
     */
    @Override
    public IEvent[] getEvents() {
        IEvent[] currentEvents = new IEvent[this.eventCount];
        System.arraycopy(this.events, 0, currentEvents, 0, this.eventCount);
        return currentEvents;
    }

    /**
     * Clears all events from the manager.
     * This resets the event manager, setting the event count to zero and nullifying references in the internal array.
     */
    public void clearEvents() {
        for (int i = 0; i < this.eventCount; i++) {
            this.events[i] = null; // Help GC by removing references
        }
        this.eventCount = 0;
    }
}