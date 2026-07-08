package service;

import model.Persona;
import java.util.*;

public class GenealogiaService {
    private Map<Persona, List<Persona>> grafoDirecto;
    private Map<Persona, List<Persona>> grafoInverso;
    private Map<String, Persona> mapaPersonas;

    public GenealogiaService() {
        grafoDirecto = new HashMap<>();
        grafoInverso = new HashMap<>();
        mapaPersonas = new HashMap<>();
    }

    public boolean registrarPersona(String id, String nombre) {
        if (mapaPersonas.containsKey(id) || id.trim().isEmpty() || nombre.trim().isEmpty()) {
            return false;
        }
        Persona nueva = new Persona(id, nombre);
        mapaPersonas.put(id, nueva);
        grafoDirecto.put(nueva, new ArrayList<>());
        grafoInverso.put(nueva, new ArrayList<>());
        return true;
    }

    public Collection<Persona> getPersonas() {
        return mapaPersonas.values();
    }

    public Persona buscarPersona(String id) {
        return mapaPersonas.get(id);
    }

    public boolean esRelacionValida(Persona padre, Persona hijo) {
        if (padre.equals(hijo)) return false;
        if (grafoInverso.get(hijo).size() >= 2) return false;
        return !tieneCaminoDFS(hijo, padre, new HashSet<>());
    }

    private boolean tieneCaminoDFS(Persona actual, Persona destino, Set<Persona> visitados) {
        if (actual.equals(destino)) return true;
        visitados.add(actual);
        
        for (Persona vecino : grafoDirecto.get(actual)) {
            if (!visitados.contains(vecino)) {
                if (tieneCaminoDFS(vecino, destino, visitados)) return true;
            }
        }
        return false;
    }

    public boolean agregarRelacion(String idPadre, String idHijo) {
        Persona padre = mapaPersonas.get(idPadre);
        Persona hijo = mapaPersonas.get(idHijo);

        if (padre == null || hijo == null || !esRelacionValida(padre, hijo)) {
            return false;
        }

        grafoDirecto.get(padre).add(hijo);
        grafoInverso.get(hijo).add(padre); 
        return true;
    }

    private Map<Persona, Integer> obtenerAncestrosConDistancia(Persona p) {
        Map<Persona, Integer> ancestros = new HashMap<>();
        Queue<Persona> cola = new LinkedList<>();
        Queue<Integer> distancias = new LinkedList<>();
        
        cola.add(p);
        distancias.add(0);
        
        while (!cola.isEmpty()) {
            Persona actual = cola.poll();
            int dist = distancias.poll();
            
            if (!actual.equals(p)) {
                if (!ancestros.containsKey(actual) || dist < ancestros.get(actual)) {
                    ancestros.put(actual, dist);
                }
            }
            
            for (Persona progenitor : grafoInverso.get(actual)) {
                cola.add(progenitor);
                distancias.add(dist + 1);
            }
        }
        return ancestros;
    }

    public Persona obtenerAncestroComunMasCercano(String idA, String idB) {
        Persona a = mapaPersonas.get(idA);
        Persona b = mapaPersonas.get(idB);
        if (a == null || b == null) return null;

        Map<Persona, Integer> ancestrosA = obtenerAncestrosConDistancia(a);
        Map<Persona, Integer> ancestrosB = obtenerAncestrosConDistancia(b);

        Persona lca = null;
        int minSumaDistancia = Integer.MAX_VALUE;

        for (Persona ancestro : ancestrosA.keySet()) {
            if (ancestrosB.containsKey(ancestro)) {
                int sumaDist = ancestrosA.get(ancestro) + ancestrosB.get(ancestro);
                if (sumaDist < minSumaDistancia) {
                    minSumaDistancia = sumaDist;
                    lca = ancestro;
                }
            }
        }
        return lca;
    }

    public double calcularConsanguineidad(String idA, String idB) {
        Persona a = mapaPersonas.get(idA);
        Persona b = mapaPersonas.get(idB);
        if (a == null || b == null || a.equals(b)) return 0.0;

        Map<Persona, Integer> ancestrosA = obtenerAncestrosConDistancia(a);
        Map<Persona, Integer> ancestrosB = obtenerAncestrosConDistancia(b);

        double coeficiente = 0.0;

        for (Persona comun : ancestrosA.keySet()) {
            if (ancestrosB.containsKey(comun)) {
                int pA = ancestrosA.get(comun);
                int pB = ancestrosB.get(comun);
                coeficiente += Math.pow(0.5, pA + pB);
            }
        }
        return coeficiente;
    }
}