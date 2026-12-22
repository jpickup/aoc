package com.johnpickup.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.*;

public abstract class AStar<State> {

  protected abstract State initialState();
  protected abstract State targetState();

  protected abstract Collection<State> adjacentStates(State state);

  protected abstract long delta_g(State fromState, State toState);
  protected abstract long h(State state);

  public List<State> solve() {
    PriorityQueue<Node<State>> open = new PriorityQueue<>(Node::compareF);
    Map<State, Long> bestG = new HashMap<>();

    Node<State> initialNode = node(initialState());
    initialNode.g = 0;
    initialNode.h = h(initialNode.state);
    initialNode.f = initialNode.h;
    open.add(initialNode);
    bestG.put(initialNode.state, 0L);
    
    while (!open.isEmpty()) {
      Node<State> current = open.poll();
      
      // Skip stale entries: if we've seen this state with a better g-cost, skip
      if (bestG.containsKey(current.state) && bestG.get(current.state) < current.g) {
        continue;
      }
      
      if (current.state.equals(targetState())) {
        return constructPath(current);
      }

      Collection<State> adjacentStates = adjacentStates(current.state);
      
      for (State nextState : adjacentStates) {
          long tentativeG = current.g + delta_g(current.state, nextState);
          
          // Skip if we've already found a better path to this state
          if (bestG.containsKey(nextState) && bestG.get(nextState) <= tentativeG) {
            continue;
          }
          
          // Create new node with better path
          Node<State> neighbour = node(nextState, current);
          neighbour.g = tentativeG;
          neighbour.h = h(nextState);
          neighbour.f = tentativeG + neighbour.h;
          
          // Record this as the best g-score for this state
          bestG.put(nextState, tentativeG);
          
          open.add(neighbour);
      }
    }
    throw new RuntimeException("Failed to find solution");
  }

  private List<State> constructPath(Node<State> node) {
    List<State> result = new ArrayList<>();
    while (node != null) {
      result.addFirst(node.state);
      node = node.parent;
    }
    return result;
  }

  private Node<State> node(State state) {
    return new Node<>(state);
  }

  private Node<State> node(State state, Node<State> parent) {
    Node<State> node = new Node<>(state);
    node.parent = parent;
    return node;
  }

  @RequiredArgsConstructor
  @Getter
  @Setter
  @ToString
  static class Node<State> {
    final State state;
    Node<State> parent;
    long g = 0;
    long h = 0;
    long f = 0;

    public int compareF(Node<State> o) {
      return Long.compare(f, o.f);
    }

    public int compareG(Node<State> o) {
      return Long.compare(g, o.g);
    }

    @Override
    public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      Node<?> node = (Node<?>) o;
      return Objects.equals(state, node.state);
    }

    @Override
    public int hashCode() {
      return Objects.hashCode(state);
    }
  }
}

