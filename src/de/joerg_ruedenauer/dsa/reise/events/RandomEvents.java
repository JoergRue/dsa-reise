package de.joerg_ruedenauer.dsa.reise.events;

import de.joerg_ruedenauer.dsa.util.Dice;

public class RandomEvents {
	
	public enum EventCategories 
	{
		Stadt,
		Strasse,
		Dorf,
		Wildnis,
		Taverne
	}
	
	public static String getRandomEvent(EventCategories category)
	{
		if (category == EventCategories.Taverne)
		{
			return sTavernEvents[Dice.roll(20) - 1];
		}
		else
		{
			String event = sEvents[category.ordinal()][Dice.roll(20) - 1][Dice.roll(6) - 1];
			if (category == EventCategories.Wildnis)
			{
				event += "\n\nÜbernachtungsplatz: " + sOvernightInTheWild[Dice.roll(20) - 1];
			}
			return event;
		}
	}
	
	public static String[] getCategoryDescs()
	{
		return sCategories;
	}

	private static final String[] sCategories = 
	{
		"Stadt",
		"Landstraße",
		"Dorf",
		"Wildnis",
		"Taverne"
	};
	
	private static final String[][][] sEvents =
	{
		{
			{
				"Ein prachtvoll gewandeter Adliger samt Gefolge spaziert durch die Stadt und ist auf dem Weg zu (s)einer Hochzeit oder einem Ball, oder er parliert laut über den Ankauf von Häusern oder Straßenzügen.",
				"Zwei Adlige haben sich den nächsten Platz für ein öffentliches Ehrenduell ausgesucht.",
				"Ein junger Mann /eine junge Frau in kostbarer Kleidung ist auf dem Weg zu einem Rendezvous, gleitet im Straßendreck aus und landet in demselben.",
				"Ein vornehmer Adelssprössling will in einem rauen Teil der Stadt 'Abenteuer erleben'",
				"Rüpelhafte Adlige wollen Streit mit verfeindeten Patriziern des Stadtbürgertums provozieren.",
				"Ein Adliger möchte einem Konkurrenten einen Streich spielen und sucht Mithelfer."
			},
			{
				"Eine Praios-Geweihten-Prozession zieht durch die Stadt.",
				"Ein Rondra-Geweihter bietet sich Streitenden als Schiedsrichter bei Duellen an.",
				"Eine Boron-Geweihte holt eine Verstorbene ab.",
				"Ein Phex-Geweihter im reich geschmückten Ornat wird von einigen Tölpeln überfallen.",
				"Eine Ingerimm-Geweihte predigt vor Zunftleuten die Erhabenheit des Handwerks.",
				"Ein Rahja-Geweihter bittet die Helden um Hilfe im Kampf gegen eine Zuhälterbande."
			},
			{
				"Eine Weißmagierin belehrt die Helden über Gildengesetz und Zauberverbote.",
				"Ein Zauberer versucht sich durch Einsatz seiner Kräfte in der Öffentlichkeit Vorteile zu verschaffen (Einschüchtern von Passanten, Feilschen mit Händlern, schnellere Bedienung in der Taverne etc.)",
				"Zwei Zauberkundige tragen ein magisches Duell aus.",
				"Ein Zauberer (Hexe, Druide, Schelm, Magier) wird von Inquisition, Bannstrahlern, Stadtwache oder Pfeilen des Lichts gesucht oder abgeführt.",
				"Ein Zauberer sucht arkanen Nachwuchs und fragt die Helden nach geeigneten Kandidaten.",
				"Eine Scharlatanin führt magische Kunststücke vor."
			},
			{
				"Ein Mönch vom Bund des wahren Glaubens predigt gegen Götzenkult und religiöse Gleichgültigkeit.",
				"Eine Badilakanerin sammelt für die Armen und predigt gegen Prostitution und Bordellbesuch.",
				"Zwei schweigsame Golgariten suchen nach Spuren von Untoten, die nachts umgehen.",
				"Die hochnäsige Dienerin eines Ordens fordert Ehrenbezeugungen.", 
				"Ein Noionit und zwei Begleiter suchen einen entflohenen Irren.",
				"Eine gemäßigter Praios-Geweihte und ein fanatischer Bannstrahler tragen einen öffentlichen Disput aus."
			},
			{
				"Ein Mitglied der Patrizierfamilien führt in einer auffallend schlichten Taverne Geschäftsgespräche.",
				"Ein Handelszug mit vielen Wagen verstopft eine Straße.",
				"Für die Feier einer Patrizierfamilie sollen die Helden (je nach Bekanntheit) als zusätzliche Wächter oder als prominente Ehrengäste angeworben werden.",
				"Ein unzufriedener Kunde droht einer Kauffrau mit Schlägen, wenn sie ihm nicht den Kaufpreis zurückerstattet.",
				"Ein penetranter Hausierer versucht, den Helden seine Waren aufzuschwatzen.",
				"Eine Krämerin belästigt Passanten mit Klagen über hohe Abgaben und schlechte Umsätze."
			},
			{
				"Ein Meister kommandiert bei seiner Arbeit in der Werkstatt laut die Gesellinnen herum.",
				"Bei einer öffentlichen Zeremonie zur Aufnahme eines Lehrlings wird dieser nach altem Brauch von der Meisterin gedemütigt und erniedrigt.",
				"Ein Waffenschmied bietet Rabatt, wenn die Helden für seine Waffen Werbung machen.",
				"Eine Meisterin mit ein paar Gesellen transportiert kostbare Waren oder Zunftgelder.",
				"Ein Zunftfest wird feierlich begangen. Fast alle Meister und Meisterinnen der Zunft sind zugegen, gerade wird die Zunftlade von Werkstatt zu Werkstatt getragen.",
				"Einige Handwerksmeister und -gesellen führen Waffenübungen für das städtische Aufgebot durch."
			},
			{
				"Eine offizielle Ausruferin trägt die neusten Nachrichten und Bekanntmachungen vor.",
				"Die Begleiter eines Ausrufers oder Boten verschaffen ihm rüde einen freien Weg.",
				"Ein Kind hat eine Nachricht für einen Helden, verlangt aber vor der Übergabe eine Bezahlung.",
				"Eine Botin mit dem Wappen einer Adligen sitzt in der Schänke und lässt sich volllaufen, statt ihre Pflichten zu erfüllen.",
				"Ein Hund apportiert dem tierliebsten Helden eine frisch getötete Brieftaube - samt Nachricht.",
				"Ein verletzter Bote bittet die Helden um Weiterleitung seiner Botschaft."
			},
			{
				"Ein aufgeblasener Büttel will ein Exempel an den Helden statuieren und ein längst vergessenes Benimm-Gesetz durchsetzen.",
				"Eine Rechtsgelehrte will die Helden anwerben, um die Unschuld eines Mandanten zu beweisen.",
				"Eine städtische Amtsfrau fordert bei ihrer Inspektionen ungeniert Bestechungsgelder und könnte so das altbewährte System der Korruption gefährden.",
				"Ein Schreiber hastet mit zahllosen Schriftstücken über die Straße und verliert dabei einige Dokumente.",
				"Eine Bürokratin oder Rechtsgelehrte wird von Gaunern überfallen, die ihr Urkunden und Unterlagen stehlen sollen.",
				"Ein Rechtsgelehrter wird von einer ehemaligen Mandantin hart angegangen, er habe vor Gericht versagt und Unsummen Geld gekostet."
			},
			{
				"Ein stadtfremder Geselle erkundigt sich nach zünftigen Meistern, bei denen er arbeiten kann.",
				"Gesellen und Gesellinnen feiern die Freisprechung des jüngsten aus ihrer Gruppe mit viel Bier und Schnaps.",
				"Gesellen verfolgen und verprügeln eine (echte oder angebliche) Schwarzarbeiterin oder Pfuscherin.",
				"Ein Trupp Gesellen und Gesellinnen hängt zechend beieinander und schimpft auf die ausbeuterischen Meister.",
				"Gesellen paradieren (oder patrouillieren) in 'ihrer' Nachbarschaft und schikanieren Bettler und andere 'Unruhestifter'.",
				"Gesellinnen sind unterwegs zu einer anderen Werkstatt (oder dem Zunfthaus), um einer feierlichen Zeremonie beizuwohnen.",
			},
			{
				"Spießbürger des Bürgerregimentes stolzieren umher und drängen alle Geringeren in den Sickergraben.",
				"Der Werbetrupp einer Söldnereinheit hat in einer Taverne Quartier aufschlagen und wirbt Rekruten an.",
				"Ein städtisches Waffenaufgebot kehrt siegreich aus Fehde oder Krieg zurück und wird in einer Parade gefeiert.",
				"Die Stadtwache fordert einige Abenteurer auf, ihre übertriebene Bewaffnung abzulegen.",
				"Stadtgardisten bei einer lästigen Routinekontrolle - bis sich die nervöse Gruppe vor den Helden als Bande gesuchter Verbrecher entpuppt.",
				"Stadtwachen wollen nach Dienstende ihre schlechte Laune abreagieren."
			},
			{
				"Eine ärmlich gekleidete Gauklerin tritt auf. Die Vorstellung ist schlecht, weil die Ärmste vor Hunger kaum stehen kann.",
				"Ein vornehmer Sänger, begleitet vom eigenen Spielmann, trägt alte Weisen vor.",
				"Eine Bardin bittet die Helden um Erlebnisberichte, die sie für ihre Lieder verwenden will.",
				"Der vornehmste Held wird von einem Pantomimen nachgeäfft, sehr zum Vergnügen der meisten Umstehenden.",
				"Ein Barde wird von Geweihten aufgefordert, statt fröhlicher Tanzmusik nur noch fromme Lieder zu spielen.",
				"Zwischen einigen Barden und ein paar Handwerksgesellen kommt es zum regelrechten Sängerkrieg, als letztere mit ihren Zunftliedern alles niedergrölen wollen."
			},
			{
				"Eine Dirnenmeisterin mit Begleitern, schwer parfümiert und leicht gekleidet, inspiziert Zunfthäuser.",
				"Dirnen steigen laut kichernd in die wappengeschmückte Kutsche eines Adligen.",
				"Liebesdiener oder Kuppler bieten aufdringlich ihre Dienst an.",
				"Eine gut gekleidete Frau verhandelt mit verschiedenen Huren und wählt diejenige aus, die sie ihrem Mann zum Tsafest verehren will.",
				"Ein junger Lustknabe wird von seiner (nicht zünftigen) Zuhälterin auf offener Straße geschlagen und misshandelt.",
				"Aus einem Bordell wird ein Gast geworfen, der die geleisteten Dienste nicht bezahlen wollte."
			},
			{
				"Ein Waldmensch wird von einem Gauklertrupp wie ein Tier im Käfig vorgeführt. Die Gaukler haben den naiven Waldmenschen einst unter einem Vorwand in den Käfig gelockt; die 'Medizin gegen seinen Fluch' ist ein Kraut, das ihn gefügig hält.",
				"Eine betrunkene Thorwalerin führt in einer Taverne Kraftkunststücke vor und stemmt Bänke mitsamt den Sitzenden in die Höhe, ohne die Betreffenden vorher um Erlaubnis zu bitten.",
				"Als ein Tölpel den aufreizenden Tanz einer Sharisad als Angebot missverstand, hat sie ihr Messer gebraucht. Nun fordern die Hinterbliebenen den Tod der 'mordenden Schlampe'.",
				"Ein Nicht-Zwölfgötter-Gläubiger hat sich in ein Viertel verirrt, wo seine Reden aufwenig Gegenliebe stoßen. Eine falsche Bemerkung des Hitzkopfs könnte einen schweren Zwischenfall entfesseln.",
				"Ein Elf tritt schon seit Wochen beim einfachen Volk als Sendbote des Elfenkönigs auf und verführt die Frauen (und manche Männer) der Nachbarschaft. Einigen Burschen missfällt das gewaltig, und Blutvergießen liegt in der Luft.",
				"Ein zwergischer Kaufmann wird von einigen Schlägern verfolgt, die ihn verprügeln und berauben wollen."
			},
			{
				"Eine betrunkene Zecherin oder Rauschkrautgenießerin liegt am Straßenrand.",
				"Leibeigene Bauern haben sich in die große Stadt geflüchtet und suchen jemanden, der ihnen alles erklärt.",
				"Eine junge Frau bittet um Schutz vor Verfolgern.",
				"Kinder haben sich vom Elternhaus entfernt und finden nicht mehr zurück.",
				"Ein Reisender liegt in zerfetzter edler Kleidung blutend im Dreck.",
				"Schwer bepackte Flüchtlinge fragen die Helden, wer ihnen Almosen oder neues Land geben kann."
			},
			{
				"Straßenkinder umringen die Helden und betasten staunend deren Ausrüstung. Wenig später fehlen einige Geldbeutel und Ausrüstungsteile.",
				"Eine kleine Göre erkennt einen berühmten Helden (oder glaubt das zumindest).",
				"Ein Bettler bittet die Helden um Hilfe bei der Rache an dem, der ihn zum Krüppel machte",
				"Eine Bettlerin gibt sich als ehemalige Jugendfreundin oder Kampfgefährtin eines der Helden zu erkennen.",
				"Ein echter Invalide wird von einigen Unterweltlern bedrängt, die seinen Platz für einen Verkleideten aus ihren Reihen beanspruchen.",
				"Eine Bettlerin beschimpft oder verspottet die Helden."
			},
			{
				"Stadtbekannte Schläger wollen ihr Mütchen an den Helden kühlen.",
				"Söldner oder Beschützer ohne Heuer versuchen, einen blutigen Zwischenfall zwischen zwei städtischen Mächtegruppen anzuzetteln.",
				"Die Helden werden Zeuge, wie der Laden einer Kauffrau oder Handwerkerin kurz und klein geschlagen wird.",
				"Ein Raufbold hat sich in den Kopfgesetzt, ein Mitglied der Heldengruppe zu werden.",
				"Zwei Straßenbanden tragen eine Straßenschlacht aus, in die die Helden verwickelt werden.",
				"Zwei Raufbolde tragen auf der Straße einen Faustkampf aus. Unter den Zuschauern nimmt jemand Wetten auf den Gewinner der Auseinandersetzung an, während mehrere Taschendiebinnen die günstige Gelegenheit nutzen."
			},
			{
				"Die Helden finden eine Leiche.",
				"Die Helden ertappen eine Mörderin auf frischer Tat.",
				"Jemand versucht, die Helden für ein Verbrechen anzuheuern.",
				"Während er von seinen Gefährten getrennt ist, wird ein Held Ziel eines bewaffneten Überfalls.",
				"Im Gedränge steckt eine Taschendiebin irrtümlich einem Helden statt ihrer Komplizin die Beute zu.",
				"Einige Schlagetots kassieren gerade bei einem eingeschüchterten Wirt Schutzgeld."
			},
			{
				"Fundstück: ein Geldbeutel, Schmuckstück, Siegelring",
				"Fundstück: eine versiegelte oder verschlüsselte Botschaft",
				"Ein Tier läuft der Gruppe nach und weicht nicht von ihrer Seite.",
				"zufällige Entdeckung einer gefangen gehaltenen Person",
				"In einem Torweg liegen Kleidung, Waffen etc. eines Geweihten oder Adligen.",
				"In einem kleinen, verschrobenen Trödelladen kann man exotische Gegenstände erwerben. Bei späterer Suche ist es unmöglich, den Laden wiederzufinden.",
			},
			{
				"Ein Geräusch versetzt ein Reitpferd oder die Zugtiere einer Kutsche in Panik.",
				"Bissige Straßenköter oder Wolfsratten fallen einen Passanten an.",
				"In einem Holzhaus bricht Feuer aus, das auf andere Gebäude übergreifen könnte.",
				"Eine Gerbergesellin stolpert und schüttet den Inhalt eines Nachttopfs über einen Passanten.",
				"Die für einen namhaften Offizier oder Recken gearbeitete Waffe zerbirst der erfahrenen Schmiedin beim Abschrecken.",
				"Der eigentlich sehr fähige Wirt im Stammlokal der Helden serviert plötzlich nur noch völlig ungenießbare oder verdorbene Mahlzeiten."
			},
			{
				"Als ein vergessener Keller geöffnet wird, quellen Untote daraus hervor.",
				"Eine Kreatur aus der Wildnis wurde von einem Möchtegern-Helden verwundet. Nun ist sie zornig geworden und gefährdet die Menschen in der Stadt.",
				"Der Wasserspeier an einem alten Gebäude erwacht zu einem ebenso mordlustigen wie gerissenen und hinterlistigen Dasein.",
				"Ein Kobold ist in ein Haus eingezogen und macht den Bewohnern das Leben schwer.",
				"Ein Geist geht um und fordert erstaunlich materielle Opfer. Was steckt dahinter?",
				"Der Geist eines im Krieg Gefallenen sucht seine Familie oder sein Haus."
			}
		},
		
		{
			{
				"Eine Reisekutsche mit vier weißen Pferden davor und mehreren bewaffneten Begleitern beansprucht die gesamte Straßenbreite.",
				"Eine Adlige verprügelt einen Bauern, der ihr nach ihrer Ansicht nicht schnell genug aus dem Weg gegangen ist.",
				"Ein Adliger hat offensichtlich Vorurteile gegen einen der Helden (z.B. einen Elfen, Zwergen, Novadi und will ihn von seinem Land verscheuchen.",
				"Eine adlige Reisegruppe hat sich zur Rast niedergelassen und lädt die Helden ein, ihr Gesellschaft zu leisten.",
				"Eine Jagdgesellschaft kehrt mit reicher Beute nach Hause zurück.",
				"Eine Adlige erkennt einen der Helden und verlangt einen Beweis seiner Fähigkeiten."
			},
			{
				"Ein Wanderprediger will sich den Helden anschließen und sie dann in theologische Gespräche verwickeln.",
				"Eine freundliche Praios-Geweihte auf Quanionsqueste bittet die Helden um Geleitschutz durch gefährliches Gebiet.", 
				"Ein Aves-Geweihter lädt die Helden zu einem bescheidenen Mahl ein und fragt sie nach ihren Erlebnissen.",
				"Eine Nandus-Geweihte bittet einen Helden um Hilfe bei der Entschlüsselung einer Inschrift nicht weit vom Weg entfernt.",
				"Ein Boron-Geweihter führt einen Begräbniszug zum etwas abseits gelegenen Boronsanger.",
				"Eine Tsa-Geweihte lässt gutmütigen Spott uber eine Respektsperson unter den Helden regnen."
			},
			{
				"Eine Hexe bietet verletzten Helden Hilfe gegen geringes Entgelt.",
				"Ein Zauberer (Hexe, Druide, Schelm,  Magier) wird von Inquisition, Bannstrahlern oder Pfeilen des Lichts gesucht oder abtransportiert.",
				"Eine magiekundige Hochstaplerin gibt sich als in Not geratene und hilfsbedürftige Adlige aus.",
				"Ein Schwarzmagier versucht, einen Helden zu entführen, um ihn zum Objekt eines magischen Experiments zu machen.",
				"Eine Goblin-Schamanin bittet die Helden um einen Gefallen und bietet ihnen im Gegenzug eine wertvolle erbeutete Waffe, die für Goblins absolut unhandlich ist.",
				"Eine reisende Magierin bittet um Geleitschutz."
			},
			{
				"Ein Wanderprediger vom Bund des wahren Glaubens predigt bei einfachem Volk gegen Ungehorsam und mangelnde Götterfurcht.",
				"Eine Badilakanerin geleitet die Opfer eines Räuber-/Oger-/Trollüberfalls auf ihren Heimatort in die nächste Siedlung und bittet um Almosen.",
				"Zwei schweigsame Golgariten suchen nach Spuren von Untoten, die nachts umgehen.",
				"Die hochnäsige Dienerin eines Ordens fordert Ehrenbezeugungen.",
				"Ein Noionit und seine Begleiter suchen einen entflohenen Irren.",
				"Ein Trupp Amazonen fragt eine Heldin nach dem Weg."
			},
			{
				"Ein Kiepenkerl hat günstige Angebote, aber nichts Besonderes.",
				"Eine aufdringliche Krämerin mit Esels- oder Handkarren will unbedingt ins Geschäft kommen.",
				"Ein Norbarde (oder eine ganze Sippe) bietet alles an, was das Herz begehrt.",
				"Eine Quacksalberin will zweifelhafte Tinkturen verkaufen.",
				"Ein schwer beladener und gut bewachter Wagenzug kommt den Helden entgegen.",
				"Eine fahrende Händlerin bietet eine Schatzkarte / ein magisches Buch an."
			},
			{
				"Bauarbeiter reparieren Schäden an der Straße.",
				"Eine Brücke über einen Bach oder eine Felsspalte wird erneuert. Die Überquerung ist derzeit nur sehr vorsichtig möglich.",
				"An einer Wegkreuzung wird ein Schrein errichtet.",
				"Holzfällerinnen lassen von ihren Pferden schwere Baumstämme über die Straße ziehen.",
				"Um die Straße zu verbreitern, wird ein Stück aus einem Felsen herausgeschlagen.",
				"In der Nähe der Straße wird ein neuer Bauernhoferbaut."
			},
			{
				"Ein berittener Bote prescht vorbei und drängt dabei einen Helden (fast) vom Weg.",
				"Die Helden finden ein herrenloses Pferd mit dem Brandzeichen eines Botendienstes. In der Satteltasche finden sich mehrere versiegelte Schreiben.",
				"Eine Botin überbringt einer Heldin eine Botschaft aus ihrer Heimat.",
				"Das Pferd eines Boten lahmt. Er bittet die Helden, ihm eines ihrer Pferde bis zur nächsten Wechselstation zu leihen, wo sie es wieder abholen können, wenn sie das lahmende Tier abgeben.",
				"Die Dienstzeit eines dämonischen Botenvogels endet in der Nähe der Helden, sodass er eine gesiegelte Nachricht fallen lässt, als er sich auflöst.",
				"Die Helden finden die Reste einer von einem Raubvogel geschlagenen Brieftaube."
			},
			{
				"Ein Bauer bringt Gemüse oder Obst zum Markt.",
				"Einer Magd, die Vieh zum Markt treiben will, ist ein Tier abhanden gekommen (zum Beispiel durch eine rücksichtslose Reiterin). Sie bittet die Helden, es wieder einzufangen.",
				"Eine Schafsherde blockiert die Straße.",
				"Eine Gruppe mit Dreschflegeln und Sensen bewaffneter Bauern und Bäuerinnen suchen nach einem Schelm / einem Ehebrecher / einem Hühnerdieb.",
				"Ein Waldschrat warnt die Helden davor, sich an seinen Bäumen zu vergreifen.",
				"Ein Knecht und eine Magd opfern nicht weit vom Weg entfernt lautstark Rahja."
			},
			{
				"Ein Zwerg bietet für wenig Geld gute Waffenpflege an.",
				"Eine fahrende Handwerksgesellin hat sich verlaufen und bittet um Hilfe.",
				"Ein Wagner ist einem verunglückten Ochsenkarren zu Hilfe geeilt und hat das zerbrochene Rad repariert. Um es auf die Achse zu stecken, braucht er kräftige Helfer, die den Wagen anheben.",
				"Eine glück- und mittellose Handwerkerin versucht, etwas Essen aus den Taschen der Helden zu stehlen, weil sie seit einigen Tagen nichts zu beißen hatte.",
				"Einige Maurer sind auf dem Weg zu einem Baron, der sich eine neue Burg errichten will.",
				"Eine Schmiedin mit einer Wagenladung Roheisen hat Schwierigkeiten, eine Furt zu durchqueren."
			},
			{
				"Eine Ritterin mit ihrer Lanze (Knappin, Bannerträgerin, Gelehrte) fragt die Helden freundlich nach dem Woher und Wohin.",
				"Ein Trupp Ordenskrieger reitet an den Helden vorbei und wirft ihnen misstrauische Blicke zu.",
				"Eine zusammengewürfelte Abenteuergruppe rastet am Straßenrand und lädt die Helden ein, sich dazuzugesellen.",
				"Ein kleiner Trupp Söldnerinnen wandert zu einer neuen Dienstherrin.",
				"Eine Gruppe arbeitsloser und abgerissener Söldner wandert an den Helden entgegen. Wenn diese nicht sehr wehrhaft aussieht, 'bittet' der Anführer sie sehr eindringlich um ein angemessenes Almosen.",
				"Eine Räuberbande lauert den Helden auf."
			},
			{
				"Eine Bardin schließt sich den Helden an und bittet sie, ihr von ihren Heldentaten zu berichten.",
				"Ein Geschichtenerzähler / Haimamud fragt nach einer Mahlzeit und bietet im Gegenzug dafür eine Geschichte.",
				"Eine Gauklerin/ Scharlatanin versucht, einen gutaussehenden Helden mit ihrer Kunst zu beeindrucken.",
				"Ein Narr/ Schelm flüchtet vor erzürnten Einheimischen.",
				"Eine Theatergruppe zieht zur nächsten Ortschaft.",
				"Ein Tierbändiger, in dessen Wagen exotische Kreaturen ihr armseliges Dasein fristen, bittet die Helden, in der Umgebung nach einem exotischen Kraut zu suchen, das er für eine erkrankte Harpyie braucht."
			},
			{
				"Ein Richter ist unterwegs zu einem Dorfgericht.",
				"Eine Patrouille des örtlichen Adligen befragt die Helden, ob sie etwas zu einigen Viehdiebstählen sagen können.",
				"Eine Kopfgeldjägerin erkundigt sich nach einer flüchtigen Verbrecherin - und erkennt eventuell einen gesuchten Helden.",
				"Ein Ritter mit seinem Gefolge folgt der Spur einer Ork-, Goblin- oder Räuberbande und nimmt Hilfsangebote gerne an.",
				"Eine Henkerin mit ihren Gehilfinnen wandert zu einer Hinrichtung.",
				"Ein Inquisitor mit Begleitung mustert die Helden und befragt sie, wenn sie sich auffällig verhalten."
			},
			{
				"Ein in dieser Gegend nicht heimischer Exot (Waldmensch, Achaz, Halbork, Firnelf) rastet am Wegrand.",
			    "Eine Brückentrollin verlangt Zoll.",
				"Eine Goblinbande verlangt Wegzoll.",
				"Ein Elf überquert auf einer Regenbogenbrücke einen	Fluss trockenen Fußes.",
				"Dorfbewohner verjagen eine Halborkin mit Steinwürfen.",
				"Ein Biestinger mustert die Helden neugierig."
			},
			{
				"Am Wegrand steht ein grasendes, reiterloses Pferd.",
				"Den Helden kommt das Opfer eines Raubüberfalls entgegen.",
				"An der Kutsche eines Adligen ist ein Rad oder eine Achse gebrochen. Sie kann nur mit Hilfe kompetenter Helden repariert werden.",
				"Eine unbewaffnete Pilgergruppe bittet um Geleitschutz.",
				"Eine Bettlerin fragt nach Almosen.",
				"Die hungernden Kinder einer mittellosen Tagelöhner-Familie schauen den Helden beim Essen zu."
			},
			{
				"Ein niedlicher Wildschwein-Frischling läuft über die Straße. Die Bache ist bestimmt nicht weit.",
				"Ein aggressiver Stier sieht in den Helden potentielle Gegner und kommt schnaubend herangaloppiert.",
				"Ein Vogel mit verletztem Flügel hüpft über den Weg.",
				"Ein Raubvogel fühlt sich von der Anwesenheit der Helden gestört und fliegt Scheinangriffe.",
				"Eine erstaunlich große Katze oder Eule beobachtet die Helden von einem Baum herab.",
				"Ein Nachtwind greift einen magiebegabten Helden an."
			},
			{
				"Eine reisende Medica bietet ihre Dienste gegen entsprechendes Entgelt.",
				"Ein tulamidischer Gelehrter, der kein Garethi spricht, hat sich auf der Suche nach einem geschichtsträchtigen Ort völlig verlaufen.",
				"Eine Kartographin vermisst Landschaftmarken und trägt sie in ein großes Buch ein.",
				"Ein offensichtlich geistig verwirrter Gelehrter faselt irgendwas von echsischen Intrigen.",
				"Eine Anatomin findet Interesse am Körperbau eines Helden und möchte ihn in allen Einzelheiten vermessen.",
				"Ein dreckiger, ausgehungerter Mann in den zerlumpten Resten von Gelehrtenkleidung stolpert aus dem Wald und preist die Götter, endlich wieder Spuren der Zivilisation gefunden zu haben, nachdem ihm sein Führer abhanden gekommen ist."
			},
			{
				"An einem Galgen baumeln die Reste einer Verbrecherin.",
				"Ein Trupp Strafgefangener in Ketten bessert die Straße aus.",
				"Eine Gruppe Bewaffneter führt eine Gefangene mit sich.",
				"In einem schwer bewachten Käfigwagen sitzt ein gefangener Zauberer.",
				"Einige Straßenräuberinnen wollen das Geld der Helden.",
				"Die entkleidete Leiche eines Mordopfers liegt im Straßengraben und wird von einer Wolke aus Fliegen umsummt."
			},
			{
				"Seit dem letzten Weiler hat sich ein Hund einem Helden angeschlossen und will nicht von seiner Seite weichen.",
				"Bei einer Rast handelt sich ein Held Ungeziefer ein (Zecken, Flöhe, Wanzen)",
				"Rechts und links der Straße sind alle Pflanzen abgestorben.",
				"Die Ranken einer Pflanze kriechen auf die Helden zu.",
				"Eine blühende Wiese verströmt geradezu betäubend intensiven Duft.",
				"Nach einem kurzen Regenschauer leuchtet ein prächtiger Tsabogen am Himmel."
			},
			{
				"Ein langsamer Ochsenkarren lässt sich an einer Engstelle nicht überholen.",
				"Ein Pferd der Helden verliert ein Hufeisen.",
				"Weil der Fährmann schwer erkrankt ist, kann der Fluss hier derzeit nicht überquert werden.",
				"Einem Karren oder einer Kutsche bricht ein Rad.",
				"Ein großer umgestürzter Baum blockiert die Straße.",
				"Eine Rotte Wildschweine hat die Straße zerwühlt und sie unpassierbar gemacht."
			},
			{
				"Ein Kobold hockt am Wegesrand und bedenkt grimmig schauende Reisende mit seinen Scherzen.",
				"In der Ferne zieht ein Drache seine Kreise.",
				"Eine Taschendrachin besteht auf einem sofortigen philosophischen Gespräch mit einem gelehrten Helden.",
				"Ein Ikanaria-Schmetterling tanzt über den Weg.",
				"Ein hungriger Oger bricht aus dem Unterholz.",
				"Ein Irrlicht tanzt in der Ferne über einem Sumpfloch."
			}
		},
		
		{
			{
				"Das ganze Dorf hat sich zu einer Hochzeit versammelt, die Helden werden eingeladen.",
				"Die Dorfälteste (oder eine ähnliche Respektsperson) feiert Tsatag.",
				"Ein Kind wurde gerade geboren.",
				"Ein Festtag zu Ehren eines Regionalheiligen wird abgehalten.",
				"Eine neue Scheune ist fertig gestellt worden, alle feiern ein Richtfest.",
				"Eine besondere Persönlichkeit (ein Adliger, hoher Geweihter, bekannter Held) besucht das Dorf."
			},
			{
				"Ein geschätztes Gemeindemitglied ist verstorben.",
				"Einige Dorfbewohner sind durch Hunger, Krankheit, Fluch oder bei einem Überfall ums Leben gekommen.",
				"Eine Seuche hat viele Tiere dahin gerafft.",
				"Es werden mehrere Dorfbewohner vermisst.",
				"Es wurden schon lange keine Kinder mehr geboren.",
				"Ein Wahrsager hat dem Dorf eine schlimme Zukunft prophezeit."
			},
			{
				"Eine fahrende Händlerin bietet auf dem Dorfplatz ihre Waren feil.",
				"Ein fahrender Quacksalber oder Barbier bietet seine Waren und Dienste an.",
				"Eine Botenreiterin macht im Dorf Rast und erkundigt sich nach dem Weg.",
				"Eine Gruppe Abenteurer ist in der Gaststätte abgestiegen und stellt den Einheimischen merkwürdige Fragen.",
				"Ein Trupp Söldnerinnen oder Soldaten macht hier Halt und verlangt, versorgt zu werden.",
				"Eine Gauklertruppe oder ein Barde unterhält das Publikum."
			},
			{
				"Eine Dorfbewohnerin ist schwer erkrankt oder verletzt.",
				"Es herrscht Streit im Dorf, die Helden werden um Rat gefragt.",
				"Ein Haus oder eine Scheune brennt.",
				"Der Brunnen ist versiegt.",
				"Mehrere Tiere sind aus ihrem Stall ausgebrochen.",
				"Ein Sturm hat viele Häuser im Dorf beschädigt."
			},
			{
				"Eine Gruppe Pilger macht im Ort Rast und bittet um Gaben.",
				"Eine reisende Priesterin spricht freundlich mit den Einwohnern.",
				"Ein Schrein wird erbaut.",
				"Ein Schrein wurde von Unbekannten verwüstet.",
				"Ein Prediger hetzt gegen Unglauben, Adel, Heiden, Sünde.",
				"Es wird gerade ein Fest zu Ehren eines Gottes abgehalten."
			},
			{
				"Räuber oder marodierende Söldner fallen über die Bevölkerung her.",
				"Die Haustiere werden von wilden Tieren (zum Beispiel Wölfen) heimgesucht.",
				"Orks, Goblins oder Achaz (je nach Region) greifen an.",
				"Die Landwehr des Nachbaradligen greift an.",
				"Im Dorfselbst gibt es zwei Fraktionen, die gerade übereinander herfallen.",
				"Ein Geist/Dämon/Drache terrorisiert das Dorf."
			},
			{
				"Eine Hungersnot ist ausgebrochen.",
				"Der Bach ist über die Ufer getreten und hat Teile des Dorfs überflutet.",
				"Es herrscht Dürre.",
				"Kleinere Erdbeben erschüttern das Dorf.",
				"Zahllose Mäuse oder Ratten sind über die Vorräte des Dorfs hergefallen.",
				"Schädlinge drohen die Ernte zu vernichten."
			},
			{
				"Die Einwohner verehren eine regionale Gottheit voller Inbrunst.",
				"Die Einwohner hängen einer Religion an, die für die Region untypisch ist.",
				"Die Einwohner verehren den Namenlosen.",
				"Die Einwohner verehren Naturgötter (zum Beispiel Sumu oder Satuaria).",
				"Die Einwohner geißeln sich voller Eifer.",
				"Die Einwohner vermischen unterschiedliche Religionen."
			},
			{
				"Die Dorfbevölkerung lehnt sich gegen den Adligen auf.",
				"Ein Ortsfremder hat die Herrschaft an sich gerissen, möglicherweise ein Ork oder eine Goblin-Schamanin.",
				"Eine Magierin ist die höchste Autorität im Dorf.",
				"Im Dorf herrscht das Recht des Stärkeren.",
				"Die Dorfgemeinschaft trifft wichtige Entscheidungen gemeinsam.",
				"Das Dorf ist seinem Herrscher treu ergeben."
			},
			{
				"Ein Dorfbewohner schlafwandelt.",
				"Tiere geben nachts eigenartige Laute von sich (fauchende Katzen, dauerndes Hundegebell, bellende Igel, eine kalbende Kuh schreit unablässig)",
				"Mitten in der Nacht reitet jemand im vollen Galopp durch das Dorf.",
				"Betrunkene wanken nachts laut von der Schenke nach Hause.",
				"Ein Säugling schreit die ganze Nacht durch.",
				"Jemand versucht die schlafenden Helden zu bestehlen."
			},
			{
				"Eine bucklige Krüppelin brabbelt Eigenartiges vor sich hin.",
				"Ein Albino gilt als Unglücksbringer.",
				"Eine jugendliche Magiedilettantin hat ihre Kräfte überhaupt nicht unter Kontrolle.",
				"Kriegsveteranen erzählen von ihren tollen Leistungen.",
				"Eine Bewohnerin zeigt erstaunliche Ähnlichkeit mit einer berühmten Persönlichkeit oder einer Schwerverbrecherin.",
				"Niemand weiß etwas über die Vergangenheit des schweigsamen Mannes, der sich hier vor einigen Jahren angesiedelt hat."
			},
			{
				"Ein erstaunlich großer Tempel steht am Dorfplatz.",
				"Die Schmiedin fertigt außerordentlich gute Waffen - verwunderlich für ein so einsames Dorf.",
				"Es gibt ein Badehaus.",
				"Der Dorfälteste hütet eine eigene Bibliothek.",
				"Eine Statue auf dem Dorfplatz erinnert an eine Heldin aus diesem Dorf oder ein besonderes Ereignis.",
				"Die Ruine einer großen Festung thront über dem Dorf."
			},
			{
				 "Jemand aus dem Dorf will sich unbedingt den Helden anschließen.",
				 "Die Dorfbewohner sind Fremden gegenüber besonders misstrauisch.",
				 "Die Kinder spielen den Helden Streiche.",
				 "Die Kinder wollen unbedingt von den Großtaten der Helden hören.",
				 "Ein Dorfbewohner verliebt sich in einen der Helden.",
				 "Die Dorfbewohner erwarten von den Helden ein Opfer für ihren Regionalgott."
			},
			{
				 "Ein Hagelsturm zieht über das Land.",
				 "Bei einem Gewitter schlägt der Blitz in die Dorflinde oder ein Gebäude ein.",
				 "Hochwasser zerstört die Brücke / die Mühle.",
				 "Ein Wirbelsturm zerstört mehrere Gebäude.",
				 "Starker Regen verursacht einen Erdrutsch.",
				 "Eine (angebliche) Hexe wird für ein seltenes Wetterphänomen verantwortlich gemacht und soll gelyncht werden."
			},
			{
				"Mitten im Dorf kreuzen sich Kraftlinien.",
				"In der Nähe des Dorfes gibt es ein Feentor.",
				"Das Dorf zieht Mindergeister an.",
				"In der Nähe des Dorfes wohnt eine Hexe, ein Druide, ein Geode, ein Schamane ...",
				"Im Ort befindet sich ein Artefakt.",
				"An bestimmten Tagen ist das Wasser einer nahen Quelle heilkräftig."
			},
			{
				"Es finden sich Spuren eines Oger- oder Orkangriffs, aber die Bewohner sind verschwunden.",
				"Das Dorf ist schon seit Jahrzehnten unbewohnt.",
				"Eine Seuche hat fast alle Einwohner dahingerafft, die anderen sind davongezogen.",
				"Es sieht so aus, als hätten die Bewohner gerade erst alles stehen und liegen lassen.",
				"Die Bewohner sind Gefesselte Seelen und spuken nachts, wobei sie nicht wissen, dass sie tot sind.",
				"Alle Dorfbewohner sind in einem heiligen Wald in der Nähe um einen Götterdienst zu halten oder einen Feenpakt zu erneuern."
			},
			{
				"Alle Dorfbewohner scheinen stumm zu sein, nicht einmal die Säuglinge schreien.",
				"Die Bewohner sind allesamt wahnsinnig.",
				"Die Bewohner verehren eine finstere Gottheit und wollen ihr die Helden opfern.",
				"Ein Drache fordert ein Menschenopfer. Eigentlich soll es ein Jüngling aus dem Dorf sein, aber einer der Helden ist ein willkommener Ersatz.",
				"In der Nähe des Dorfes gibt es den Eingang zu einer großen unterirdischen Grabanlage.",
				"Im Dorf wohnt eine Familie von Exoten (Elfen, Achaz, Goblins ...)"
			},
			{
				"Eine Übeltäterin soll gerade gehängt oder verstümmelt werden.",
				"Eine Gruppe Holzfäller kommt aus dem Wald zurück.",
				"Die Fallenstellerin kehrt nach mehrtägiger Unternehmung zurück.",
				"Ein Bote kommt mit einer wichtigen Nachricht in das Dorf.",
				"Flüchtlinge erreichen das Dorf.",
				"Die Dorfbewohner packen ihre Sachen, um das Dorf zu verlassen"
			},
			{
				"Im Dorf wohnt eine Hexe.",
				"Das Dorf steht in respektvollem Kontakt mit einem Haindruiden.",
				"Am Rand des Dorfes steht der Turm einer eigenbrötlerischen Magierin.",
				"Im Dorf gibt es erstaunlich viele Magiedilettanten, die dadurch über erstaunliche Fähigkeiten verfügen, die für sie aber ganz normal sind.",
				"Da ein Bewohner des Dorfes ein Koboldfreund ist, hat sich das Dorf mit einer Koboldfamilie samt Schelmenkind arrangiert und wird von ihr auch tatkräftig unterstützt.",
				"Eine Dorfbewohnerin ist ein Feenkind."
			},
			{
				"Ein Praios-Geweihter hält Gericht.",
				"Eine Nandus-Geweihte predigt gegen Unterwürfigkeit und wird aus dem Dorf gejagt.",
				"Ein Peraine-Geweihter segnet die Felder.",
				"Eine Firun-Geweihte wettert gegen Wilderei.",
				"Ein Efferd-Geweihter segnet den Brunnen oder eine Quelle, was der Quellnymphe nicht behagt.",
				"Die Priesterin einer regionalen Gottheit versucht die Helden zu bekehren."
			}
		},
		
		{
			{
				"Eine Jagdgesellschaft bricht durchs Unterholz.",
				"Eine Gruppe Adliger mit Gefolge hat an einer Lichtung Zelte aufgebaut und genießt das Leben.",
				"Eine arrogante Ritterin befragt die Helden nach dem Woher und Wohin.",
				"Der Sprössling eines Adligen trifft sich heimlich mit einer Magd.",
				"Im verlassenen Lager eines fahrenden Ritters finden die Helden Spuren eines Kampfes.",
				"Eine junge ritterliche Adlige ist auf der Suche nach einem Fabelwesen, um das Herz ihres Angebeteten zu erobern."
			},
			{
				"Ein Firun-Geweihter begegnet den Helden, ist aber an keiner Unterhaltung interessiert.",
				"Eine Tsa-Geweihte versucht den Helden ihren abendlichen Braten schlecht zu reden.",
				"Ein Peraine-Geweihter ist auf der Suche nach seltenen Kräutern und bittet die Helden um Hilfe.",
				"Eine Hesinde-Geweihte bittet die Helden um Hilfe bei der Entschlüsselung eines Runensteins.",
				"Ein Hesinde-Geweihter ist auf der Suche nach bisher unbekannten Pflanzen oder Tieren.",
				"Ein Trupp Boronis geht Hinweisen auf Untote nach und fragt die Helden nach Auffälligkeiten."
			},
			{
				"Ein Druide will die Helden von seinem Gebiet verjagen.",
				"Die Helden finden einen verlassenen, aber auf magische Weise gesicherten Magierturm.",
				"Eine einsam lebende Hexe bietet den Helden eine Unterkunft für die Nacht an.",
				"Die Helden entdecken ein verlassenes Elfendorf.",
				"Die Helden geraten mitten in ein Hexenfest.",
				"Ein Geode möchte sich der Truppe für eine Weile anschließen, um etwas über Menschen zu lernen."
			},
			{
				"Einige Draconiterinnen suchen nach einem verschollenen Artefakt.",
				"Ein reisender Therbunit bietet seine Hilfe an.",
				"Eine einsame und weltfremde Ardaritin hütet einen verlassenen Rondra-Tempel am Ort einer längst vergangenen Schlacht.",
				"Ein gefallener Golgarit sucht als Einsiedler in Meditation den Weg zurück zu seinem Gott.",
				"Eine Ingerimm-Geweihte hat sich in der Nähe eines (erloschenen) Vulkans einen kleinen Schmiedetempel gebaut.",
				"Mitten in der Einsamkeit steht das Kloster eines völlig unbekannten und recht eigenartigen Ordens."
			},
			{
				"Ein wortkarger Fallensteller oder Jäger kann frische Jagdbeute verkaufen.",
				"Eine Kräutersammlerin bietet frische Heilkräuter an.",
				"Ein Händler wollte mit seinem Karren eine Abkürzung nehmen und benötigt nun Hilfe, um weiterzukommen.",
				"Eine Zibilja ist auf der Suche nach einem gestohlenen Familienerbstück und überredet die Helden, ihr etwas Essen zu überlassen. Im Gegenzug bekommen sie von ihr etwas vollkommen Überflüssiges.",
				"Eine Gruppe Grolme bietet den Helden etwas an, was diese wirklich benötigen. Sie verlangen aber einen sehr hohen Preis dafür.",
				"Eine Koboldin findet das Konzept der Kaufens und Verkaufens sehr spannend und will auch mal."
			},
			{
				"Ein Holzfällertrupp fällt einige sehr alte Eichen, ohne zu ahnen, dass er sich dem Revier eines Waldschrats nähert.",
				"Einige Arbeiterinnen roden etwas Wald, weil sie hier ein neues Dorfgründen oder den Bau einer Burg vorbereiten sollen.",
				"Auf einer Hügelkuppe wird eine Festung errichtet. Man sieht bisher nicht viel mehr als die Fundamente.",
				"In einem Steinbruch wird edles Baugestein gebrochen.",
				"Bauleute brechen Steine aus den Mauern einer Burgruine, um sie für den Bau eines Dorfes in der Nähe zu verwenden.",
				"Eine Prospektorin sucht nach Anzeichen für Bodenschätze."
			},
			{
				"Die Helden treffen einen Boten, der einer Einsiedlerin irgendwo in dieser Gegend eine Nachricht überbringen soll.",
				"Ein junger Knecht ist auf dem Weg zur Baronin, da sein Heimatdorf Hilfe braucht.",
				"An einem verlassenen Lagerplatz finden die Helden die leergeräumte Tasche eines Botendienstes und einige weitere wertlose Beutestücke einer Räuberbande.",
				"In die Rinde eines Baumes ist eine kryptische Botschaft eingeritzt.",
				"Die Dienstzeit eines dämonischen Botenvogels endet in der Nähe der Helden, sodass er eine gesiegelte Nachricht fallen lässt, als er sich auflöst.",
				"Die Helden finden die Reste einer von einem Raubvogel geschlagenen Brieftaube.",
			},
			{
				"Ein Dorfbüttel sucht nach einer entflohenen Leibeigenen.",
				"Ein paar bewaffnete Dorfbewohner folgen der Spur eines Räubers.",
				"Eine einheimische Ritterin mit seinem Knappen will in dieser Gegend für Ordnung sorgen.",
				"Eine Kopfgeldjägerin sucht nach einem Entflohenen.",
				"Ein Pfeil des Lichts forscht nach der Spur einer flüchtigen Zauberin.",
				"Ein Meckerdrache gibt sich als Herr dieses Waldes aus und will den Helden Vorschriften machen."
			},
			{
				"Eine Handwerkerin aus einem einsamen Dorf will auf den Markt in einer nahen Stadt.",
				"Ein Fallensteller überprüft gerade, ob er Beute gemacht hat.",
				"Eine Schreinerin sucht nach einem geeigneten Baum für einen großen Balken.",
				"Ein Steinmetz ist auf der Suche nach neuem Arbeitsmaterial.",
				"Die Helden treffen auf eine einsilbige, aber hilfsbereite Köhlerin.",
				"Ein Imker holt Honig aus einem Bienenstock.",
			},
			{
				"Dorfbewohner sind von ihrer Herrin zu einem Gefecht gerufen worden.",
				"Die Helden entdecken den Zugang zu einem Räuberlager.",
				"Die Helden treffen einen übellaunigen Grenzreiter, der sie mürrisch darauf hinweist, dass das Gebiet seiner Herrin nicht ohne deren Erlaubnis betreten werden darf.",
				"Einige Soldaten machen Jagd auf Orks oder Goblins.",
				"Einige Goblins betrachten die Helden als zu gefährlich für einen Überfall und versuchen es mit einem Tauschgeschäft.",
				"Ein Trupp Orks betrachtet die Helden als potentielle Jagdbeute."
			},
			{
				"Einigen Schaustellern ist eines ihrer “Haustiere” entflohen, nach dem sie nun suchen. Wenn die Helden Hilfe anbieten, nehmen sie gerne an.",
				"Eine Bardin hatte geglaubt, hier ein Dorf zu finden, in dem sie ihre Künste vorführen kann, sich dabei aber verirrt.",
				"Einige Gaukler wurden nach ihrem letzten Auftritt aus der Stadt gejagt und halten sich nun versteckt, bis niemand mehr nach ihnen sucht. Sie bitten die Helden, sie nicht zu verraten.",
				"Ein Barde oder Geschichtenerzähler sucht Inspiration in der Natur.",
				"Eine Scharlatanin übt einen für die Helden gefährlich wirkenden Illusionszauber (zum Beispiel das Bild eines Drachen oder umfallenden Baums).",
				"Eine Nymphe sitzt an ihrer Quelle und singt bezaubernd	schön."
			},
			{
				"Ein Held findet zufällig ein seltenes Heilkraut.",
				"Eine Heldin berührt unwissentlich eine Giftpfianze und bekommt juckenden oder blasenwerfenden Hautausschlag.",
				"Die Helden finden einen Baum mit reifen und leckeren Früchten.",
				"Ein Held läuft durch ein Gebüsch und ist danach mit Kletten bedeckt.",
				"Die Helden finden Pilze - essbar oder giftig.",
				"Die Helden finden die dämonisch pervertierte Form einer normalen Pflanze."
			},
			{
				"Die Helden begegnen einem Achaz (je nach Region eventuell in Kältestarre).",
				"Zwei goblinische Wildschweinreiter kreuzen den Weg der Helden.",
				"In einer einsamen Hütte lebt eine Frau mit ihrem halborkischen Kind.",
				"Die Helden treffen auf einen (entflohenen) Waldmenschen, der sich in der Wildnis durchschlägt.",
				"Die Helden begegnen einem verirrten Barbaren (Ferkina, Trollzacker, Gjalskerländer) fern seiner Heimat.",
				"Eine Firnelfe betrachtet die Helden misstrauisch, braucht aber ihre Hilfe, weil sie eine bestimmte Wegmarke nicht findet, von der ihre Vorfahren berichtet haben. Es ist fraglich, ob die Helden ihr helfen können."
			},
			{
				"Ein Kind ruft um Hilfe für einen Abgestürzten / Verletzten.",
				"Ein Aussätziger kämpft in der Abgeschiedenheit ums Überleben.",
				"Eine Holzfällerin ist unter einem Baum eingeklemmt.",
				"In einem Steinbruch gab es einen Felsrutsch, jemand ist verschüttet worden.",
				"Ein Wanderer wurde von einer Giftschlange gebissen und deliriert bereits.",
				"Eine Jägerin wurde von einem Eber angefallen und so schwer verletzt, dass sie es ohne Hilfe nicht zu ihrem Heimatdorf schafft."
			},
			{
				"Die Helden finden die Spur eines seltenen oder unbekannten Tiers.",
				"Die Helden werden von ausgehungerten Raubtieren angegriffen.",
				"Die Helden finden ein über mannsgroßes Spinnennetz.",
				"Ein Raubtier verhält sich ungewöhnlich zutraulich,	möglicherweise ist es krank.",
				"Ein riesiger Schwarm Fledermäuse verdunkelt den Himmel.",
				"Eine erstaunlich große Katze oder Eule beobachtet das Vorbeiziehen der Helden sehr aufmerksam von einem Baum herab."
			},
			{
				"Eine Forscherin sucht nach alten Ruinen.",
				"Ein verwirrter Gelehrter erzählt etwas von einem riesigen Drachenhort.",
				"Eine weltfremde Gelehrte hat sich auf der Suche nach Paraphernalia verlaufen.",
				"Ein Gelehrter liegt am hellichten Tag unter einem Baum und schläft. Es handelt sich um einen Sternkundler, der glaubt, von hier aus nachts besondere Sternenkonstellationen beobachten zu können.",
				"Eine Anatomin ist auf der Suche nach menschenähnlichen Studienobjekten.",
				"Ein gelehrter Grabräuber vermutet in der Gegend alte Grabanlagen."
			},
			{
				"Eine Wilddiebin will ihre frische Beute nach Hause bringen.",
				"Ein Schmuggler hat den Weg durch die Wildnis gewählt, weil er hier niemandem zu begegnen hoffte.",
				"In einem Gebüsch liegt eine Leiche.",
				"Eine Räuberbande überfällt gerade eine einsame Reisende.",
				"Ein geflohener Leibeigener, der sich mit kleinen Diebstählen über Wasser hält, hat sich hier eine provisorische Hütte gebaut.",
				"Anhänger eines verbotenen Glaubens haben sich im Verborgenen ein Dorf gebaut."
			},
			{
				"Mehrere Hügel bilden die Silhouette eines liegenden Riesen.",
				"Ein verdorrter Baum hat noch einen Ast, an dem satte, grüne Blätter sprießen.",
				"Die Helden finden Tierspuren, die plötzlich in Menschenspuren übergehen.",
				"Es ist vollkommen still, kein Vogel singt, keine Insekten summen, kein Windrauschen ist zu hören.",
				"Ein beschnitzter Baumstamm erinnert an die Tabuzeichen der Waldmenschen.",
				"Ein zutrauliches Tier stellt sich als Biestinger heraus."
			},
			{
				"Teile des Proviants sind verdorben oder von Maden befallen.",
				"Ein Held wird von Ungeziefer befallen: Flöhe, Wanzen oder dergleichen.",
				"Eine Heldin verknackst sich den Fuß.",
				"Ein Hochwasser führender Bach zwingt die Helden zu einem Umweg.",
				"Ein plötzlicher Windstoß facht das Lagerfeuer an, es entsteht ein kleiner Brand.",
				"Einem Helden fällt ein morscher Ast (fast) auf den Kopf."
			},
			{
				"Ein Einhorn beobachtet die Helden aus der Ferne.",
				"Ein Waldschrat verwehrt den Helden den Weg durch seinen Wald.",
				"Die Helden finden einen verborgenen Steinkreis oder einen Hexentanzplatz.",
				"In der Ferne zieht ein Drache seine Kreise.",
				"Die Helden finden den Kultplatz eines fremdartigen Glaubens.",
				"Die Helden finden eine sprechende Alraune."
			}
		}
	};
	
	private static final String[] sOvernightInTheWild =
	{
		"kürzlich verlassener Bauernhof",
		"verwüstetes Gehöft (Spuren eines Räuber-, _Ork- oder Ogerüberfalls)",
		"Hausruine mit halbwegs intaktem Dach",
		"eine leerstehende Holzfällerhütte",
		"Jagdhütte mit Firun-Schrein",
		"alte Burgruine",
		"unbewohnte Höhle",
		"von Höhlenspinnen/Höhlenbären bewohnte Höhle",
		"Steinkreis (evtl. erhöhte AE-Regeneration)",
		"Ritualplatz einer längst vergangenen Kultur",
		"geschützte Lichtung mit Bach",
		"Hain eines Druiden",
		"große Trauerweide, deren Äste einen geschützten Raum bilden",
		"Nähe eines Feentors",
		"eine Unglücksstelle, an der ein Geist sein Unwesen treibt",
		"Jagdrevier eines gefährlichen Raubtiers",
		"geschützter Hain und Heimat eines Waldschrats",
		"in der Nähe einer Winselgrasfläche",
		"in der Nähe eines großen Vogelschwarms, der auch nachts keine Ruhe gibt",
		"ein vor kurzem benutzter Lagerplatz mit erkalteter Feuerstelle"
	};
	
	private static final String[] sTavernEvents =
	{
		"Der grummelige Wirt spuckt in einen Becher und beginnt ihn auszuwischen.",
		"Ein Knecht füllt die Ollampen in der Stube nach.",
		"Ein großer Hund liegt unter einem Tisch, sein nasses Fell strömt intensiven Geruch aus.",
		"Der Holzboden knarrt ohrenbetäubend.",
		"Es gibt einen Tisch, der an die Größe von Zwergen angepasst ist.",
		"Gerade findet eine zünftige Schlägerei statt, in die die Helden unwillkürlich verwickelt werden.",
		"Jemand gibt eine Lokalrunde aus, und es gilt als Beleidigung, nicht mitzutrinken.",
		"Die Helden sind nicht willkommen, und sie bekommen das von allen Seiten zu spüren.",
		"Hier wird gerade etwas gefeiert. Eventuell sollen die Helden dem Geburtstagskind / den Frischvermählten etwas schenken.",
		"Ein Barde spielt, allerdings fürchterlich schlecht (den Gästen gefällt es trotzdem).",
		"Ein Barde spielt sehr gut, trifft aber nicht den Geschmack	seines Publikums und soll aus der Taverne befördert werden.",
		"An einem Tisch wird gewürfelt, die Helden werden zum Mitspielen eingeladen.",
		"Die Tische sind am Boden festgenagelt und besonders robust.",
		"Die gesamte Einrichtung ist hohe Handwerkskunst.",
		"Das Essen ist kaum genießbar.",
		"Die Helden werden von allen Seiten mit Fragen nach ihrer Herkunft und ihren Abenteuern bedrängt.",
		"Die Katze des Hauses hat einen Narren en einem der	Helden gefressen und streicht unablässig um seine Beine	oder springt ihm auf den Schoß.",
		"Alle Schlafplätze sind belegt, der Wirt kann nur die Scheune anbieten.",
		"Im Schlafsaal hat sich eine Schar unerträglich laut schnarchender Zwerge eingemietet.",
		"Ein Elf kommt in die Gaststube, schnuppert kurz, wird blass und geht wieder."
	};
}
