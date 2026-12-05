import AsyncStorage from '@react-native-async-storage/async-storage';
import { StatusBar } from 'expo-status-bar';
import React, { useEffect, useMemo, useState } from 'react';
import {
  Alert,
  Pressable,
  ScrollView,
  StyleSheet,
  Switch,
  Text,
  TextInput,
  View,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import adhkar from './src/data/adhkar_data.json';

type Dhikr = { id: string; section: string; title: string; text: string; count: number; virtue: string };
type Screen = 'home' | 'mushaf' | 'sir' | 'notes' | 'settings' | 'tasbih' | 'reader';
type Settings = { dark: boolean; tashkeel: boolean; haptics: boolean; fontScale: number };

const sections = [
  ['morning', 'أوراد الصباح'], ['evening', 'أوراد المساء'], ['night', 'ورد السحر'],
  ['daily', 'الأوراد اليومية'], ['supplications', 'الأدعية'], ['openingMorning', 'افتتاح الصباح'],
  ['nightSupplications', 'أدعية قيام الليل'], ['sammaniWird', 'راتب السعادة'],
] as const;
const defaultSettings: Settings = { dark: true, tashkeel: true, haptics: true, fontScale: 1 };
const STORAGE = { progress: 'duljah.progress.v1', notes: 'duljah.notes.v1', settings: 'duljah.settings.v1' };

function stripTashkeel(value: string) {
  return value.replace(/[\u064B-\u065F\u0670\u06D6-\u06ED]/g, '');
}
function todayKey() { return new Date().toISOString().slice(0, 10); }
function arabicNumber(value: number) { return String(value).replace(/[0-9]/g, n => '٠١٢٣٤٥٦٧٨٩'[Number(n)]); }

export default function App() {
  const [screen, setScreen] = useState<Screen>('home');
  const [activeSection, setActiveSection] = useState<string>('morning');
  const [counts, setCounts] = useState<Record<string, number>>({});
  const [notes, setNotes] = useState<string[]>([]);
  const [settings, setSettings] = useState<Settings>(defaultSettings);
  const [noteDraft, setNoteDraft] = useState('');
  const [tasbih, setTasbih] = useState({ phrase: 'سبحان الله', count: 0, target: 33, rounds: 0 });

  useEffect(() => {
    (async () => {
      const [storedCounts, storedNotes, storedSettings] = await Promise.all([
        AsyncStorage.getItem(STORAGE.progress), AsyncStorage.getItem(STORAGE.notes), AsyncStorage.getItem(STORAGE.settings),
      ]);
      if (storedCounts) setCounts(JSON.parse(storedCounts).date === todayKey() ? JSON.parse(storedCounts).items : {});
      if (storedNotes) setNotes(JSON.parse(storedNotes));
      if (storedSettings) setSettings({ ...defaultSettings, ...JSON.parse(storedSettings) });
    })();
  }, []);

  const colors = settings.dark
    ? { bg: '#101614', surface: '#19231f', card: '#202d27', text: '#f4f0df', muted: '#a8b6ad', gold: '#d5ad58', line: '#34443b', success: '#82c99d' }
    : { bg: '#faf8f0', surface: '#ffffff', card: '#f1eee3', text: '#1c2923', muted: '#64736a', gold: '#9a6e1d', line: '#d8d2c1', success: '#287d4c' };
  const styles = makeStyles(colors);
  const allDhikr = adhkar as Dhikr[];
  const currentItems = useMemo(() => allDhikr.filter(item => item.section === activeSection), [activeSection]);
  const total = Object.values(counts).reduce((sum, value) => sum + value, 0);

  const persistCounts = (next: Record<string, number>) => {
    setCounts(next);
    AsyncStorage.setItem(STORAGE.progress, JSON.stringify({ date: todayKey(), items: next }));
  };
  const increment = (item: Dhikr) => persistCounts({ ...counts, [item.id]: (counts[item.id] || 0) + 1 });
  const openReader = (section: string) => { setActiveSection(section); setScreen('reader'); };
  const addNote = () => {
    const value = noteDraft.trim();
    if (!value) return;
    const next = [value, ...notes]; setNotes(next); setNoteDraft(''); AsyncStorage.setItem(STORAGE.notes, JSON.stringify(next));
  };
  const updateSettings = (patch: Partial<Settings>) => {
    const next = { ...settings, ...patch }; setSettings(next); AsyncStorage.setItem(STORAGE.settings, JSON.stringify(next));
  };
  const incrementTasbih = () => {
    const next = tasbih.count + 1;
    if (tasbih.target > 0 && next >= tasbih.target) setTasbih({ ...tasbih, count: 0, rounds: tasbih.rounds + 1 });
    else setTasbih({ ...tasbih, count: next });
  };

  const header = (title: string, back = false) => (
    <View style={styles.header}>
      {back && <Pressable onPress={() => setScreen('home')} style={styles.back}><Text style={styles.backText}>‹</Text></Pressable>}
      <Text style={styles.headerTitle}>{title}</Text>
      <Text style={styles.logo}>دلجة</Text>
    </View>
  );
  const card = (children: React.ReactNode, extra = {}) => <View style={[styles.card, extra]}>{children}</View>;

  const Home = () => <ScrollView contentContainerStyle={styles.content}>
    <Text style={styles.bismillah}>بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ</Text>
    <Text style={styles.motto}>وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ</Text>
    {card(<Pressable onPress={() => setScreen('mushaf')}><Text style={styles.cardTitle}>المصحف الشريف</Text><Text style={styles.muted}>متابعة التلاوة · سورة الفاتحة · صفحة ١</Text><Text style={styles.action}>فتح المصحف  ›</Text></Pressable>)}
    {card(<Pressable onPress={() => setScreen('tasbih')}><Text style={styles.cardTitle}>السبحة والتسبيح</Text><Text style={styles.muted}>{tasbih.phrase} · {arabicNumber(tasbih.count)} / {arabicNumber(tasbih.target)}</Text><Text style={styles.action}>فتح السبحة  ›</Text></Pressable>)}
    {card(<><View style={styles.rowBetween}><Text style={styles.sectionHeading}>أوراد اليوم والليلة</Text><Text style={styles.badge}>اليوم {arabicNumber(total)}</Text></View>{sections.slice(0, 4).map(([id, title]) => <Pressable key={id} onPress={() => openReader(id)} style={styles.listRow}><Text style={styles.rowArrow}>‹</Text><Text style={styles.rowText}>{title}</Text></Pressable>)}</>)}
    {card(<><Text style={styles.sectionHeading}>الأوراد الخاصة والأدعية</Text>{sections.slice(4).map(([id, title]) => <Pressable key={id} onPress={() => openReader(id)} style={styles.listRow}><Text style={styles.rowArrow}>‹</Text><Text style={styles.rowText}>{title}</Text></Pressable>)}</>)}
  </ScrollView>;

  const Reader = () => <ScrollView contentContainerStyle={styles.content}>
    {card(<><Text style={styles.cardTitle}>{sections.find(([id]) => id === activeSection)?.[1]}</Text><Text style={styles.muted}>{currentItems.length} أذكار · اضغط على الذكر لزيادة العداد</Text></>)}
    {currentItems.map(item => { const done = counts[item.id] || 0; const display = settings.tashkeel ? item.text : stripTashkeel(item.text); return card(<Pressable key={item.id} onPress={() => increment(item)}><View style={styles.rowBetween}><Text style={styles.dhikrTitle}>{item.title}</Text><Text style={[styles.counter, done >= item.count && { color: colors.success }]}>{arabicNumber(done)} / {arabicNumber(item.count)}</Text></View><Text style={[styles.dhikr, { fontSize: 20 * settings.fontScale }]}>{display}</Text>{item.virtue ? <Text style={styles.virtue}>{item.virtue}</Text> : null}{item.count > 1 && <View style={styles.progress}><View style={[styles.progressFill, { width: `${Math.min(100, done / item.count * 100)}%` }]} /></View>}</Pressable>); })}
  </ScrollView>;

  const Mushaf = () => <ScrollView contentContainerStyle={styles.content}>{card(<><Text style={styles.cardTitle}>المصحف الشريف</Text><Text style={styles.muted}>طبعة المدينة · ٦٠٤ صفحات</Text><Text style={styles.placeholder}>سيتم نقل عارض الصفحات والصور المحلية في المرحلة التالية من التحويل.</Text><Pressable style={styles.primary} onPress={() => Alert.alert('المصحف', 'النسخة النصية والصور محفوظة في المستودع الأصلي وجاهزة للنقل.') }><Text style={styles.primaryText}>متابعة من الصفحة ١</Text></Pressable></>)}{card(<><Text style={styles.sectionHeading}>السور</Text><Text style={styles.muted}>الفاتحة · البقرة · آل عمران · النساء · المائدة · ...</Text></>)}</ScrollView>;

  const Sir = () => <ScrollView contentContainerStyle={styles.content}>{card(<><Text style={styles.cardTitle}>سر الأسرار</Text><Text style={styles.muted}>كتاب من ١٤٣ صفحة</Text><Text style={styles.dhikr}>النص الكامل منقول إلى مشروع Expo. سيتم إضافة عارض PDF/الصفحات المصوّرة في المرحلة التالية.</Text><Pressable style={styles.primary} onPress={() => Alert.alert('سر الأسرار', 'موضع القراءة المحفوظ: الصفحة ١')}><Text style={styles.primaryText}>متابعة القراءة</Text></Pressable></>)}</ScrollView>;

  const Notes = () => <ScrollView contentContainerStyle={styles.content}>{card(<><Text style={styles.cardTitle}>ملاحظاتي</Text><TextInput value={noteDraft} onChangeText={setNoteDraft} placeholder="اكتب ملاحظة جديدة" placeholderTextColor={colors.muted} multiline style={styles.input} /><Pressable style={styles.primary} onPress={addNote}><Text style={styles.primaryText}>إضافة ملاحظة</Text></Pressable></>)}{notes.map((note, index) => card(<Pressable key={`${note}-${index}`} onPress={() => { const next = notes.filter((_, i) => i !== index); setNotes(next); AsyncStorage.setItem(STORAGE.notes, JSON.stringify(next)); }}><Text style={styles.dhikr}>{note}</Text><Text style={styles.muted}>اضغط للحذف</Text></Pressable>))}</ScrollView>;

  const Settings = () => <ScrollView contentContainerStyle={styles.content}>{card(<><Text style={styles.sectionHeading}>المظهر</Text><View style={styles.setting}><Text style={styles.rowText}>الوضع الليلي</Text><Switch value={settings.dark} onValueChange={dark => updateSettings({ dark })} /></View><View style={styles.setting}><Text style={styles.rowText}>إظهار التشكيل</Text><Switch value={settings.tashkeel} onValueChange={tashkeel => updateSettings({ tashkeel })} /></View><View style={styles.setting}><Text style={styles.rowText}>الاهتزاز</Text><Switch value={settings.haptics} onValueChange={haptics => updateSettings({ haptics })} /></View></>)}{card(<><Text style={styles.sectionHeading}>حجم الخط</Text><View style={styles.rowBetween}><Pressable onPress={() => updateSettings({ fontScale: Math.max(.85, settings.fontScale - .1) })}><Text style={styles.action}>تصغير</Text></Pressable><Text style={styles.dhikr}>{Math.round(settings.fontScale * 100)}%</Text><Pressable onPress={() => updateSettings({ fontScale: Math.min(1.45, settings.fontScale + .1) })}><Text style={styles.action}>تكبير</Text></Pressable></View></>)}</ScrollView>;

  const Tasbih = () => <View style={styles.tasbih}><Text style={styles.cardTitle}>{tasbih.phrase}</Text><Text style={styles.tasbihCount}>{arabicNumber(tasbih.count)}</Text><Text style={styles.muted}>الهدف {arabicNumber(tasbih.target)} · الدورات {arabicNumber(tasbih.rounds)}</Text><Pressable onPress={incrementTasbih} style={styles.tasbihButton}><Text style={styles.tasbihButtonText}>سبّح</Text></Pressable><Pressable onPress={() => setTasbih({ ...tasbih, count: Math.max(0, tasbih.count - 1) })}><Text style={styles.action}>تراجع</Text></Pressable></View>;

  const body = screen === 'home' ? <Home /> : screen === 'reader' ? <Reader /> : screen === 'mushaf' ? Mushaf() : screen === 'sir' ? Sir() : screen === 'notes' ? Notes() : screen === 'settings' ? Settings() : <Tasbih />;
  const title = screen === 'home' ? 'الرئيسية' : screen === 'mushaf' ? 'المصحف' : screen === 'sir' ? 'سر الأسرار' : screen === 'notes' ? 'الملاحظات' : screen === 'settings' ? 'الإعدادات' : screen === 'tasbih' ? 'السبحة' : 'الورد';
  return <SafeAreaView style={[styles.safe, { backgroundColor: colors.bg }]}><StatusBar style={settings.dark ? 'light' : 'dark'} />{header(title, screen !== 'home' && screen !== 'mushaf' && screen !== 'sir' && screen !== 'notes' && screen !== 'settings')}{body}<View style={styles.tabs}>{[['home', 'الرئيسية'], ['mushaf', 'المصحف'], ['sir', 'سر الأسرار'], ['notes', 'الملاحظات'], ['settings', 'الإعدادات']].map(([id, label]) => <Pressable key={id} onPress={() => setScreen(id as Screen)} style={styles.tab}><Text style={[styles.tabText, screen === id && { color: colors.gold }]}>{label}</Text></Pressable>)}</View></SafeAreaView>;
}

function makeStyles(c: any) { return StyleSheet.create({
  safe: { flex: 1 }, content: { padding: 16, paddingBottom: 90, gap: 14 }, header: { height: 58, paddingHorizontal: 18, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' }, logo: { color: c.gold, fontSize: 20, fontWeight: '800' }, headerTitle: { color: c.text, fontSize: 21, fontWeight: '700', textAlign: 'right', flex: 1, marginRight: 12 }, back: { width: 36 }, backText: { color: c.gold, fontSize: 36, lineHeight: 32 }, bismillah: { color: c.gold, fontSize: 25, textAlign: 'center', marginTop: 8 }, motto: { color: c.text, fontSize: 19, textAlign: 'center', marginBottom: 6 }, card: { backgroundColor: c.card, borderColor: c.line, borderWidth: 1, borderRadius: 18, padding: 16, gap: 10 }, cardTitle: { color: c.text, fontSize: 21, fontWeight: '800', textAlign: 'right' }, sectionHeading: { color: c.muted, fontSize: 17, fontWeight: '700', textAlign: 'right' }, muted: { color: c.muted, fontSize: 13, textAlign: 'right', lineHeight: 22 }, action: { color: c.gold, fontWeight: '700', fontSize: 15, textAlign: 'right' }, rowBetween: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }, listRow: { flexDirection: 'row', paddingVertical: 12, borderBottomColor: c.line, borderBottomWidth: 1, alignItems: 'center' }, rowText: { color: c.text, fontSize: 16, textAlign: 'right', flex: 1 }, rowArrow: { color: c.gold, fontSize: 28, marginRight: 8 }, badge: { color: c.success, fontSize: 13 }, dhikrTitle: { color: c.gold, fontSize: 16, fontWeight: '700', textAlign: 'right', flex: 1 }, counter: { color: c.text, fontWeight: '700' }, dhikr: { color: c.text, fontSize: 20, lineHeight: 37, textAlign: 'right' }, virtue: { color: c.muted, fontSize: 13, lineHeight: 21, textAlign: 'right' }, progress: { height: 6, backgroundColor: c.line, borderRadius: 3, overflow: 'hidden' }, progressFill: { height: 6, backgroundColor: c.gold }, primary: { backgroundColor: c.gold, padding: 13, borderRadius: 12, marginTop: 6 }, primaryText: { color: c.bg, textAlign: 'center', fontWeight: '800' }, placeholder: { color: c.muted, textAlign: 'right', lineHeight: 24, fontSize: 15 }, input: { minHeight: 90, borderColor: c.line, borderWidth: 1, borderRadius: 12, color: c.text, padding: 12, textAlign: 'right', textAlignVertical: 'top' }, setting: { flexDirection: 'row-reverse', justifyContent: 'space-between', alignItems: 'center', paddingVertical: 8 }, tabs: { position: 'absolute', bottom: 0, left: 0, right: 0, height: 68, backgroundColor: c.surface, borderTopColor: c.line, borderTopWidth: 1, flexDirection: 'row-reverse', justifyContent: 'space-around', alignItems: 'center' }, tab: { flex: 1, alignItems: 'center' }, tabText: { color: c.muted, fontSize: 11, textAlign: 'center' }, tasbih: { flex: 1, alignItems: 'center', justifyContent: 'center', gap: 18, paddingBottom: 80 }, tasbihCount: { color: c.gold, fontSize: 92, fontWeight: '200' }, tasbihButton: { width: 180, height: 180, borderRadius: 90, backgroundColor: c.gold, alignItems: 'center', justifyContent: 'center' }, tasbihButtonText: { color: c.bg, fontSize: 28, fontWeight: '800' },
}); }
