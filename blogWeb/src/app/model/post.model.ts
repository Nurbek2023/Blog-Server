export type PostLanguage = 'KY' | 'RU' | 'EN';

export interface Post {
  id?: number;
  name: string;
  content: string;
  postedBy: string;
  img?: string;
  date?: Date | string;
  likeCount?: number;
  viewCount?: number;
  tags?: string[];
  language: PostLanguage;
}

export const DEFAULT_LANGUAGE: PostLanguage = 'EN';

export const POST_LANGUAGES: { code: PostLanguage; label: string }[] = [
  { code: 'KY', label: 'Kyrgyz (KY)' },
  { code: 'RU', label: 'Russian (RU)' },
  { code: 'EN', label: 'English (EN)' }
];
