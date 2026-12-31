import { ScrollView, Text } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { APACHE, MIT, NOTICES } from '@/data/licences';
import { makeStyles } from '@/theme';

export default function LicencesScreen() {
  const styles = useStyles();
  const insets = useSafeAreaInsets();
  return (
    <ScrollView contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 24 }]}>
      {NOTICES.map((notice) => (
        <Text key={notice} style={styles.notice}>
          {notice}
        </Text>
      ))}
      <Text accessibilityRole="header" style={styles.title}>
        MIT License
      </Text>
      <Text style={styles.legal}>{MIT}</Text>
      <Text accessibilityRole="header" style={styles.title}>
        Apache License 2.0
      </Text>
      <Text style={styles.legal}>{APACHE}</Text>
    </ScrollView>
  );
}

const useStyles = makeStyles((c) => ({
  content: { paddingHorizontal: 20, paddingTop: 8, gap: 12 },
  notice: { color: c.text, fontSize: 15, lineHeight: 22 },
  title: { color: c.text, fontSize: 18, fontWeight: '600', marginTop: 16 },
  legal: { color: c.textMuted, fontSize: 13, lineHeight: 19 },
}));
