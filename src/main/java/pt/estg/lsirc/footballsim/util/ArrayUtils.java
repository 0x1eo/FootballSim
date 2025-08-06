package pt.estg.lsirc.footballsim.util;

import com.ppstudios.footballmanager.api.contracts.player.IPlayer;
import com.ppstudios.footballmanager.api.contracts.team.IClub;
import com.ppstudios.footballmanager.api.contracts.match.IMatch;
import com.ppstudios.footballmanager.api.contracts.event.IEvent;
import com.ppstudios.footballmanager.api.contracts.league.ISeason;
import com.ppstudios.footballmanager.api.contracts.league.IStanding;

/*
 * Nome: Leandro de Almeida Glórias Afonso
 * Número: 8220302
 * Turma: LSIRC T1
 */

/**
 * A utility class with common array manipulation methods for game objects.
 * It provides static helper methods for adding, removing, checking for elements,
 * and creating copies of arrays for {@link IPlayer}, {@link IClub}, {@link IMatch},
 * {@link IEvent}, {@link ISeason}, and {@link IStanding} objects.
 * These methods support dynamic array behavior by resizing when needed,
 * typically by a {@link #DEFAULT_CAPACITY_INCREMENT}.
 */
public class ArrayUtils {

    /**
     * The default number of additional slots to add when an array is resized.
     */
    private static final int DEFAULT_CAPACITY_INCREMENT = 10;

    /**
     * Adds an {@link IPlayer} to an array. If the array is full, it's resized by adding
     * {@link #DEFAULT_CAPACITY_INCREMENT} slots, and the element is added.
     *
     * @param array       The original array of {@link IPlayer} objects.
     * @param element     The {@link IPlayer} element to add.
     * @param currentSize The current number of active elements in the array.
     * @return The updated array with the added element.
     */
    public static IPlayer[] add(IPlayer[] array, IPlayer element, int currentSize) {
        if (currentSize == array.length) {
            IPlayer[] newArray = new IPlayer[array.length + DEFAULT_CAPACITY_INCREMENT];
            System.arraycopy(array, 0, newArray, 0, array.length);
            array = newArray;
        }
        array[currentSize] = element;
        return array; // Return potentially new array reference
    }

    // NOT IMPLEMENTED
    public static IPlayer[] remove(IPlayer[] array, IPlayer element, int currentSize) {
        int indexToRemove = -1;
        for (int i = 0; i < currentSize; i++) {
            // Check for null before calling equals to prevent NullPointerException
            if (array[i] != null && array[i].equals(element)) {
                indexToRemove = i;
                break;
            }
        }
        if (indexToRemove != -1) {
            // Shift elements to the left
            for (int i = indexToRemove; i < currentSize - 1; i++) {
                array[i] = array[i + 1];
            }
            array[currentSize - 1] = null; // Null out the last element
            // Note: The caller must decrement currentSize after this call if it tracks the count.
        }
        return array; // Array reference doesn't change, but content does
    }

    /**
     * Checks if an {@link IPlayer} is present in the active part of an array.
     *
     * @param array       The array of {@link IPlayer} objects to search.
     * @param element     The {@link IPlayer} element to search for.
     * @param currentSize The current number of active elements in the array.
     * @return {@code true} if found, {@code false} otherwise.
     */
    public static boolean contains(IPlayer[] array, IPlayer element, int currentSize) {
        for (int i = 0; i < currentSize; i++) {
            if (array[i] != null && array[i].equals(element)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates a new array and copies a specified number of elements from the original {@link IPlayer} array.
     * This makes a "defensive copy" to expose only active elements and prevent external modification.
     *
     * @param original  The source array of {@link IPlayer} objects.
     * @param newLength The number of elements to copy.
     * @return A new array with the copied elements.
     */
    public static IPlayer[] copyOf(IPlayer[] original, int newLength) {
        IPlayer[] copy = new IPlayer[newLength];
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        return copy;
    }

    // NOT IMPLEMENTED
    public static IClub[] addClub(IClub[] array, IClub element, int currentSize) {
        if (currentSize == array.length) {
            IClub[] newArray = new IClub[array.length + DEFAULT_CAPACITY_INCREMENT];
            System.arraycopy(array, 0, newArray, 0, array.length);
            array = newArray;
        }
        array[currentSize] = element;
        return array;
    }

    // NOT IMPLEMENTED
    public static IClub[] removeClub(IClub[] array, IClub element, int currentSize) {
        int indexToRemove = -1;
        for (int i = 0; i < currentSize; i++) {
            if (array[i] != null && array[i].equals(element)) {
                indexToRemove = i;
                break;
            }
        }
        if (indexToRemove != -1) {
            for (int i = indexToRemove; i < currentSize - 1; i++) {
                array[i] = array[i + 1];
            }
            array[currentSize - 1] = null;
        }
        return array;
    }

    /**
     * Creates a new array and copies elements from the original {@link IClub} array.
     * Similar to {@link #copyOf(IPlayer[], int)}.
     *
     * @param original  The source array of {@link IClub} objects.
     * @param newLength The number of elements to copy.
     * @return A new array with the copied elements.
     */
    public static IClub[] copyOfClubs(IClub[] original, int newLength) {
        IClub[] copy = new IClub[newLength];
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        return copy;
    }

    // NOT IMPLEMENTED
    public static IMatch[] addMatch(IMatch[] array, IMatch element, int currentSize) {
        if (currentSize == array.length) {
            IMatch[] newArray = new IMatch[array.length + DEFAULT_CAPACITY_INCREMENT * 5]; // Matches can grow faster
            System.arraycopy(array, 0, newArray, 0, array.length);
            array = newArray;
        }
        array[currentSize] = element;
        return array;
    }

    /**
     * Creates a new array and copies elements from the original {@link IMatch} array.
     * Similar to {@link #copyOf(IPlayer[], int)}.
     *
     * @param original  The source array of {@link IMatch} objects.
     * @param newLength The number of elements to copy.
     * @return A new array with the copied elements.
     */
    public static IMatch[] copyOfMatches(IMatch[] original, int newLength) {
        IMatch[] copy = new IMatch[newLength];
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        return copy;
    }

    // NOT IMPLEMENTED
    public static IEvent[] addEvent(IEvent[] array, IEvent element, int currentSize) {
        if (currentSize == array.length) {
            IEvent[] newArray = new IEvent[array.length + DEFAULT_CAPACITY_INCREMENT];
            System.arraycopy(array, 0, newArray, 0, array.length);
            array = newArray;
        }
        array[currentSize] = element;
        return array;
    }

    // NOT IMPLEMENTED
    public static IEvent[] copyOfEvents(IEvent[] original, int newLength) {
        IEvent[] copy = new IEvent[newLength];
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        return copy;
    }

    // NOT IMPLEMENTED
    public static ISeason[] addSeason(ISeason[] array, ISeason element, int currentSize) {
        if (currentSize == array.length) {
            ISeason[] newArray = new ISeason[array.length + 2]; // Seasons don't grow much
            System.arraycopy(array, 0, newArray, 0, array.length);
            array = newArray;
        }
        array[currentSize] = element;
        return array;
    }

    // NOT IMPLEMENTED
    public static ISeason[] removeSeason(ISeason[] array, ISeason element, int currentSize) {
        int indexToRemove = -1;
        for (int i = 0; i < currentSize; i++) {
            if (array[i] != null && array[i].equals(element)) {
                indexToRemove = i;
                break;
            }
        }
        if (indexToRemove != -1) {
            for (int i = indexToRemove; i < currentSize - 1; i++) {
                array[i] = array[i + 1];
            }
            array[currentSize - 1] = null;
            // Note: The caller must decrement currentSize after this call.
        }
        return array;
    }

    // NOT IMPLEMENTED
    public static ISeason[] copyOfSeasons(ISeason[] original, int newLength) {
        ISeason[] copy = new ISeason[newLength];
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        return copy;
    }

    // NOT IMPLEMENTED
    public static IStanding[] addStanding(IStanding[] array, IStanding element, int currentSize) {
        if (currentSize == array.length) {
            IStanding[] newArray = new IStanding[array.length + DEFAULT_CAPACITY_INCREMENT];
            System.arraycopy(array, 0, newArray, 0, array.length);
            array = newArray;
        }
        array[currentSize] = element;
        return array;
    }

    /**
     * Creates a new array and copies elements from the original {@link IStanding} array.
     * Similar to {@link #copyOf(IPlayer[], int)}.
     *
     * @param original  The source array of {@link IStanding} objects.
     * @param newLength The number of elements to copy.
     * @return A new array with the copied elements.
     */
    public static IStanding[] copyOfStandings(IStanding[] original, int newLength) {
        IStanding[] copy = new IStanding[newLength];
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        return copy;
    }
}