PadelMatch — Gestió i Filtratge de Partits (Activitat 07.2)

Aplicació Android desenvolupada en Kotlin per gestionar partits de pàdel. En aquesta pràctica hem implementat la modificació dinàmica dels llistats (RecyclerView), la pantalla per crear i editar partits, i el sistema de filtratge i cerca combinant diferents criteris.

Funcionalitats implementades

Creació i edició de partits (activity_crearpartit.kt): formulari per afegir partits nous o editar-ne d'existents des de la pestanya Mis Partidos. En mode edició es reben les dades mitjançant Intent i els camps es carreguen automàticament per modificar-los sense duplicar l'element.

Eliminació / Cancel·lació: des de Mis Partidos es pot cancel·lar un partit, eliminant-lo tant de la llista de l'adaptador com del magatzem local sincronitzat (PartitsLocalStore).

Filtratge multicriteri i cerca: els partits disponibles es poden filtrar per nivell, data i cerca en temps real per nom del club o ciutat.

Arquitectura i parts principals del codi

1. ViewModel i separació de responsabilitats (PartitsViewModel.kt)

Per evitar carregar tota la lògica de dades dins de l'Activity, fem servir PartitsViewModel juntament amb LiveData:

La llista completa de partits es manté encapsulada dins del ViewModel (llistaCompleta), mentre que la vista observa _partitsFiltrats (LiveData<List<Partit>>).

Quan l'usuari aplica un filtre o afegeix/elimina un partit, el ViewModel recalcula la llista resultant i notifica automàticament pantalla_partits.kt, que actualitza el RecyclerView.

2. Classes Adapter i ViewHolder

Hem treballat amb dos adaptadors principals segons la pantalla:

PartitAdapter i PartitViewHolder: s'encarreguen de pintar la llista general de partits disponibles (activity_item_partit.xml). El ViewHolder guarda les referències als TextView (club, data/hora, places, nivell, posició) i al botó d'unir-se per evitar crides repetides a findViewById. Incorpora actualitzarLlista() per refrescar les dades quan canvien els filtres.

MisPartidosAdapter i MisPartidosViewHolder: gestionen els partits de l'usuari (activity_item_mispartidos.xml). A més de mostrar la informació de cada targeta, gestionen dos esdeveniments per ítem:

Editar (btn_edit): recull la posició amb bindingAdapterPosition i obre activity_crearpartit passant-li les dades del partit (id, club, horario_millis, nivel, posicion, plazas, estado, ciudad).

Cancelar (btn_remove): esborra l'element de PartitsLocalStore i de la llista interna de l'adaptador, cridant notifyItemRemoved(pos) perquè l'animació i l'actualització siguin immediates.

3. Programació dels filtres

Hem combinat més d'un criteri de filtratge perquè l'usuari pugui trobar partits fàcilment:

Filtre per nivell i data: des del botó de filtre (layoutFiltro) es desplega un PopupMenu amb opcions de data (Avui, Demà) i de nivell (NVL 2.5, NVL 3.5, NVL 4.0, Tots). La selecció crida els mètodes filtrarPerData() i filtrarPerNivell() del PartitsViewModel.

Cerca per club o ciutat (SearchView): a la barra superior de pantalla_partits s'escolten els canvis de text amb OnQueryTextListener i s'aplica la funció d'extensió cercarClubCiutat(), que filtra ignorant majúscules i minúscules tant pel nom del club com per la ciutat.

Usabilitat i accessibilitat

Selectors nadius: per introduir la data i l'hora al formulari fem servir DatePickerDialog i TimePickerDialog, evitant errors de format d'escriptura manual.

Validació i feedback visual: tots els camps obligatoris del formulari es validen abans de desar, mostrant missatges d'error (setError) al camp corresponent i avisos Toast quan es crea, s'edita o es cancel·la un partit.

Control de nivell intuïtiu: s'utilitza un component Slider amb intervals definits per triar el nivell de joc de manera còmoda en pantalla tàctil.

Navegació clara: barra de navegació inferior (BottomNavigationView) per moure's ràpidament entre Partidos, Mis Partidos i Configuración.