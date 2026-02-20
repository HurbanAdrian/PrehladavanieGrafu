import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Scanner;

public class DiGraf {
    private ArrayList<Vrchol> vrcholy;
    private ArrayList<OrHrana> orHrany;

    public static final int NEKONECNO = 9999; //Integer.max_VALUE / 2 by mohlo byt tiez
    private boolean maKoncit;

    public DiGraf() {
        this.vrcholy = new ArrayList<Vrchol>();
        this.orHrany = new ArrayList<OrHrana>();
        maKoncit = false;
    }

    public DiGraf(int pocetVrcholov) {
        this.vrcholy = new ArrayList<Vrchol>();
        this.orHrany = new ArrayList<OrHrana>();
        maKoncit = false;

        for (int i = 1; i <= pocetVrcholov; i++) {
            Vrchol x = new Vrchol(i);
            this.vrcholy.add(x);

        }
    }
    public ArrayList<Vrchol> getVrcholy() {
        return vrcholy;
    }

    public ArrayList<OrHrana> getHrany() {
        return orHrany;
    }

    public void printInfo() {
        System.out.println("Pocet vrcholov: " + vrcholy.size());
        System.out.println("Pocet hran: " + orHrany.size());
    }

    public Vrchol najdiVrchol(int v) {
        return vrcholy.get(v-1);
    }

    //ked z inym grafom robit vytvoris novy subor, ako napr. graf3 teraz
    public static DiGraf nacitajSubor(String nazovSuboru) throws FileNotFoundException {
        Scanner sc = new Scanner(new FileInputStream(nazovSuboru));
        int pocetVrcholov = 1;
        int pocetHran = 0;
        //najskor len preskenovat

        while (sc.hasNext()) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            int c = sc.nextInt();

            pocetHran++;
            //2 zapisy rozne ifov
            if (u > pocetVrcholov) {
                pocetVrcholov = u;
            }
            if (v > pocetVrcholov) pocetVrcholov = v;
        }
        sc.close();

        //a az potom zacat pridavat do grafu
        DiGraf g = new DiGraf(pocetVrcholov);

        sc = new Scanner(new FileInputStream(nazovSuboru));
        while (sc.hasNext()) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            int c = sc.nextInt();

            OrHrana h = new OrHrana(g.najdiVrchol(u), g.najdiVrchol(v), c);
            g.orHrany.add(h);

        }
        sc.close();
        for (Vrchol vrchol : g.getVrcholy()) {
            for (OrHrana hrana : g.getHrany()) {
                if (hrana.getZac().getCisloVrcholu() == vrchol.getCisloVrcholu()) {
                    vrchol.pridajHranu(hrana);
                    //System.out.println(vrchol.getCisloVrcholu() + " ma hranu " + hrana.getKon().getCisloVrcholu());
                }
            }
        }

        return g;
    }

    public void printVrcholy() {
        System.out.print("V = {");
        boolean prvy = true;
        for (Vrchol v : this.vrcholy) {
            if (prvy) prvy = false;
            else System.out.print(",");

            System.out.print("" + v.toString());
        }
        System.out.println("}");
    }

    public void printHrany() {
        System.out.print("H = {");
        boolean prvy = true;
        for (OrHrana h : this.orHrany) {
            if (prvy) prvy = false;
            else System.out.print(",");

            System.out.print("" + h);   //malo by to automaticky ked vie ze potrebuje String
        }
        System.out.println("}");

    }

    public void depthFirstSearch() {
        //inicializacia
        ArrayList<Vrchol> stromT = new ArrayList<>();
        this.vrcholy.get(0).setBolNavstiveny();
        stromT.add(this.vrcholy.get(0));
        Vrchol najmensii = new Vrchol(NEKONECNO);
        int poradie = 0;

        while (!maKoncit) {
            //kontrola ci T ma vsetky vrcholy
            if (stromT.size() == this.vrcholy.size()) {
                System.out.println("T obsahuje vsetky vrcholy");
                this.maKoncit = true;
            }

            //najdenie hranicnej hrany s min znackou
            for (OrHrana hrana : stromT.get(poradie).getHranyVychadzajuce()) {
                if (!hrana.getKon().getBolNavstiveny() && hrana.getKon().getCisloVrcholu() < najmensii.getCisloVrcholu()) {
                    najmensii = hrana.getKon();
                }

            }

            boolean mozesDalej = false;
            if (!najmensii.getBolNavstiveny()) {
                stromT.add(najmensii);
                if (stromT.get(poradie).getCisloVrcholu() == najmensii.getCisloVrcholu()) {
                    poradie++;
                } else {
                    for (int i = 0; i < stromT.size(); i++) {
                        if (najmensii.getCisloVrcholu() == stromT.get(i).getCisloVrcholu()) {
                            poradie = i;
                        }
                    }
                }
                najmensii.setBolNavstiveny();
                mozesDalej = true;

            } else {
                if (poradie - 1 >= 0) {
                    poradie--;
                }
            }


            if (mozesDalej) {
                najmensii = new Vrchol(NEKONECNO);
                najmensii.setBolNavstiveny();
            }

        }
        System.out.println("Struktura stromu je: ");
        for (Vrchol v : stromT) {
            System.out.print(v.getCisloVrcholu() + " ");
        }
    }
    public void breadthFirstSearch() {
        ArrayList<Vrchol> stromT = new ArrayList<>();
        this.vrcholy.get(0).setBolNavstiveny();
        stromT.add(this.vrcholy.get(0));
        int poradie = 0;


        while (stromT.size() != this.vrcholy.size()) {
            //najdenie hrany s min znackou
            Vrchol najmensii = new Vrchol(NEKONECNO);
            for (OrHrana hrana : stromT.get(poradie).getHranyVychadzajuce()) {
                if (!hrana.getKon().getBolNavstiveny() && hrana.getKon().getCisloVrcholu() < najmensii.getCisloVrcholu()) {
                    hrana.getKon().setBolNavstiveny();
                    najmensii = hrana.getKon();

                }
            }
            if (najmensii.getCisloVrcholu() != NEKONECNO) {
                stromT.add(najmensii);
            } else {
                poradie++;
            }

        }
        System.out.println("Struktura stromu je: ");
        for (Vrchol v : stromT) {
            System.out.print(v.getCisloVrcholu() + " ");
        }
    }


    public void printZnacky() {
        System.out.println("Znacky vrcholov:");
        for (Vrchol v : vrcholy) {
            System.out.println("vrchol " + v + " znacka t = " + v.getT() + " ,znacka x = " + v.getX());
        }
    }

}
